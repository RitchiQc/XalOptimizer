package org.xaltar.xaloptimizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xaltar.xallib.compat.CompatDecision;
import org.xaltar.xallib.compat.CompatResolver;
import org.xaltar.xallib.compat.GraphicsMode;
import org.xaltar.xallib.compat.InstalledMod;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.FeatureRegistry;
import org.xaltar.xallib.log.LogLevel;
import org.xaltar.xallib.log.LogRecord;
import org.xaltar.xallib.log.XalLog;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xallib.safety.SafetyGuard;
import org.xaltar.xallib.safety.SafetyResult;
import org.xaltar.xaloptimizer.compat.CompatRules;
import org.xaltar.xaloptimizer.feature.AntiLagFeature;
import org.xaltar.xaloptimizer.feature.DynamicFpsFeature;
import org.xaltar.xaloptimizer.feature.F3CacheFeature;
import org.xaltar.xaloptimizer.feature.QuickPackFeature;
import org.xaltar.xaloptimizer.feature.ReflexFeature;
import org.xaltar.xaloptimizer.feature.TextWidthFeature;
import org.xaltar.xaloptimizer.ui.UiKeybind;
import org.xaltar.xaloptimizer.ui.XalOptimizerScreen;

/** Client entrypoint: configuration, safety guard, metrics and features. */
public final class XalOptimizer implements ClientModInitializer {
    public static final String MOD_ID = "xaloptimizer";
    private static final Logger SLF4J = LoggerFactory.getLogger("XalOptimizer");
    private static final XalLog LOG = XalLog.forTag("XalOptimizer");

    private static volatile XalOptimizer instance;
    private static volatile boolean autoScreenOpened;

    private XalConfig config;
    private FeatureRegistry features;
    private MetricsRegistry metrics;
    private SafetyGuard safety;
    private DynamicFpsFeature dynamicFps;
    private F3CacheFeature f3Cache;
    private TextWidthFeature textWidth;
    private AntiLagFeature antiLag;
    private ReflexFeature reflex;
    private QuickPackFeature quickPack;

    public static XalOptimizer get() {
        return instance;
    }

    public static XalConfig config() {
        XalOptimizer current = instance;
        return current == null ? null : current.config;
    }

    /** Persists the configuration file immediately. */
    public static void saveConfigNow() {
        XalOptimizer current = instance;
        if (current != null && current.config != null) {
            current.saveConfig();
        }
    }

    public static FeatureRegistry features() {
        XalOptimizer current = instance;
        return current == null ? null : current.features;
    }

    public static MetricsRegistry metrics() {
        XalOptimizer current = instance;
        return current == null ? null : current.metrics;
    }

    /** F3 debug cache feature, or {@code null} when unavailable. */
    public static F3CacheFeature f3Cache() {
        XalOptimizer current = instance;
        return current == null ? null : current.f3Cache;
    }

    /** Text width cache feature, or {@code null} when unavailable. */
    public static TextWidthFeature textWidth() {
        XalOptimizer current = instance;
        return current == null ? null : current.textWidth;
    }

    /** AMD Anti-Lag 2 feature, or {@code null} when unavailable. */
    public static AntiLagFeature antiLag() {
        XalOptimizer current = instance;
        return current == null ? null : current.antiLag;
    }

    /** NVIDIA Reflex feature, or {@code null} when unavailable. */
    public static ReflexFeature reflex() {
        XalOptimizer current = instance;
        return current == null ? null : current.reflex;
    }

    /** Quick pack loading feature, or {@code null} when unavailable. */
    public static QuickPackFeature quickPack() {
        XalOptimizer current = instance;
        return current == null ? null : current.quickPack;
    }

    /** Clears cached text widths after a resource reload or font option change. */
    public static void invalidateTextWidthCache() {
        XalOptimizer current = instance;
        if (current != null && current.textWidth != null) {
            current.textWidth.invalidate();
        }
    }

    /** Called at the end of every client tick by the mixin. */
    public static void onClientTick(Minecraft client) {
        XalOptimizer current = instance;
        if (current == null) {
            return;
        }
        if (current.dynamicFps != null) {
            current.dynamicFps.onClientTick(client);
        }
        if (client != null
                && UiKeybind.MENU.consumeClick()
                && XalOptimizerScreen.currentScreen(client) == null) {
            XalOptimizerScreen.open(client);
        }
        if (client != null && !autoScreenOpened) {
            String openMode = System.getProperty("xaloptimizer.openScreen",
                    System.getenv("XALOPTIMIZER_OPEN_SCREEN"));
            if (openMode != null && !openMode.isBlank() && !"false".equalsIgnoreCase(openMode)
                    && XalOptimizerScreen.currentScreen(client) instanceof TitleScreen) {
                autoScreenOpened = true;
                if ("video".equalsIgnoreCase(openMode)) {
                    XalOptimizerScreen.openVideo(client);
                    LOG.info("Options Vidéo ouvertes automatiquement (XALOPTIMIZER_OPEN_SCREEN=video)");
                } else {
                    XalOptimizerScreen.open(client);
                    LOG.info("Écran de réglage ouvert automatiquement (XALOPTIMIZER_OPEN_SCREEN)");
                }
            }
        }
    }

    @Override
    public void onInitializeClient() {
        instance = this;
        XalLog.setMinLevel(LogLevel.INFO);
        XalLog.addSink(XalOptimizer::forwardLog);

        Path configDir = FabricLoader.getInstance().getConfigDir();
        config = createConfig(configDir.resolve(MOD_ID + ".json"));
        for (String warning : config.load()) {
            LOG.warn("Config: " + warning);
        }
        if (Files.notExists(config.file())) {
            saveConfig();
        }

        metrics = new MetricsRegistry();
        features = new FeatureRegistry();
        safety = new SafetyGuard(configDir.resolve("xal-safety.json"));
        dynamicFps = new DynamicFpsFeature(config, metrics);
        features.register(dynamicFps);
        f3Cache = new F3CacheFeature(config, metrics);
        features.register(f3Cache);
        textWidth = new TextWidthFeature(config, metrics);
        features.register(textWidth);
        quickPack = new QuickPackFeature(config, metrics);
        features.register(quickPack);
        //? if >=26.2 {
        antiLag = new AntiLagFeature(config, metrics);
        features.register(antiLag);
        reflex = new ReflexFeature(config, metrics);
        features.register(reflex);
        //?}

        CompatResolver resolver = new CompatResolver(CompatRules.modRules(), CompatRules.conflictRules());
        List<InstalledMod> installedMods = new ArrayList<>();
        FabricLoader.getInstance().getAllMods().forEach(container -> installedMods.add(
                new InstalledMod(container.getMetadata().getId(), container.getMetadata().getVersion().getFriendlyString())));
        String minecraftVersion = FabricLoader.getInstance().getModContainer("minecraft")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("");
        CompatDecision decision = resolver.resolve(GraphicsMode.AUTO, minecraftVersion, false, installedMods);
        for (String reason : decision.reasons()) {
            LOG.info("Compat: " + reason);
        }
        for (String warning : decision.warnings()) {
            LOG.warn("Compat: " + warning);
        }

        List<String> requested = new ArrayList<>();
        if (config.getBoolean("enabled") && config.getBoolean("dynamicFps")) {
            requested.add(DynamicFpsFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("f3Cache")) {
            requested.add(F3CacheFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("textWidthCache")) {
            requested.add(TextWidthFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("quickPackLoad")) {
            requested.add(QuickPackFeature.KEY);
        }
        //? if >=26.2 {
        if (config.getBoolean("enabled") && config.getBoolean("antilag2")) {
            requested.add(AntiLagFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("reflex")) {
            requested.add(ReflexFeature.KEY);
        }
        //?}
        if (requested.removeAll(decision.disabledFeatures())) {
            LOG.info("Compat disabled features: " + decision.disabledFeatures());
        }

        SafetyResult result = safety.beginSession(requested);
        if (result.previousCrash()) {
            String culprit = result.autoDisabledFeature();
            LOG.warn("Previous session ended unexpectedly"
                    + (culprit == null ? "" : "; auto-disabled feature '" + culprit + "'"));
            if (culprit != null) {
                requested.remove(culprit);
                if (config.keys().contains(culprit)) {
                    config.set(culprit, false);
                    saveConfig();
                }
            }
        }
        if (result.safeMode()) {
            LOG.warn("Safe mode is enabled: every feature is disabled");
            requested.clear();
        }
        for (String warning : features.start(requested)) {
            LOG.warn(warning);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(this::onShutdown, "XalOptimizer-shutdown"));
        LOG.info("XalOptimizer " + version() + " ready, enabled features: " + features.enabledKeys());
    }

    private XalConfig createConfig(Path file) {
        return new XalConfig(file, 1)
                .defineBoolean("enabled", true, "Master switch for every XalOptimizer feature")
                .defineBoolean("dynamicFps", true, "Lower the framerate limit while the window is unfocused")
                .defineBoolean("f3Cache", true, "Cache the F3 debug screen lines between refreshes")
                .defineInt("f3CacheMs", 250, 50, 2000, "F3 cache refresh interval in milliseconds")
                .defineBoolean("textWidthCache", true, "Cache text width measurements")
                .defineInt("textWidthCacheSize", 4096, 256, 65536, "Maximum cached text width entries")
                .defineBoolean("quickPackLoad", true, "Index pack ZIP entries for faster listings")
                .defineBoolean("antilag2", true, "AMD Anti-Lag 2 on Vulkan (Minecraft 26.2+)")
                .defineBoolean("reflex", true, "NVIDIA Reflex on Vulkan (Minecraft 26.2+)")
                .defineInt("unfocusedFps", 30, 1, 260, "Framerate limit while the window is unfocused")
                .defineInt("idleFps", 15, 1, 260, "Framerate limit after the idle timeout while unfocused")
                .defineInt("idleSeconds", 300, 0, 7200, "Seconds before idle throttling (0 disables it)")
                .defineInt("batteryFps", 30, 0, 260, "Framerate cap on battery power (0 disables it)")
                .defineProfile("performance", Map.of("unfocusedFps", 15, "idleFps", 10, "idleSeconds", 120))
                .defineProfile("battery", Map.of("unfocusedFps", 15, "idleFps", 10, "idleSeconds", 60));
    }

    private void onShutdown() {
        try {
            if (features != null) {
                features.stopAll();
            }
        } finally {
            if (safety != null) {
                safety.endSessionClean();
            }
        }
    }

    private void saveConfig() {
        try {
            config.save();
        } catch (IOException error) {
            LOG.warn("Unable to save config: " + error.getMessage(), error);
        }
    }

    private static String version() {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("dev");
    }

    private static void forwardLog(LogRecord record) {
        switch (record.level()) {
            case ERROR -> {
                if (record.error() == null) {
                    SLF4J.error(record.format());
                } else {
                    SLF4J.error(record.format(), record.error());
                }
            }
            case WARN -> {
                if (record.error() == null) {
                    SLF4J.warn(record.format());
                } else {
                    SLF4J.warn(record.format(), record.error());
                }
            }
            case INFO -> SLF4J.info(record.format());
            default -> SLF4J.debug(record.format());
        }
    }
}
