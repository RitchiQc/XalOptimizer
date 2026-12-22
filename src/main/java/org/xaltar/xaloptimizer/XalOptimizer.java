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
import org.xaltar.xaloptimizer.compat.XalVulkanBridge;
import org.xaltar.xaloptimizer.feature.AntiLagFeature;
import org.xaltar.xaloptimizer.feature.AvatarScoreFeature;
import org.xaltar.xaloptimizer.feature.BidiFastPathFeature;
import org.xaltar.xaloptimizer.feature.BlockEntitiesFeature;
import org.xaltar.xaloptimizer.feature.BlockLightFeature;
import org.xaltar.xaloptimizer.feature.ChunksFeature;
import org.xaltar.xaloptimizer.feature.DebugChartFeature;
import org.xaltar.xaloptimizer.feature.DynamicFpsFeature;
import org.xaltar.xaloptimizer.feature.EntityCullFeature;
import org.xaltar.xaloptimizer.feature.EntityLightFeature;
import org.xaltar.xaloptimizer.feature.F3CacheFeature;
import org.xaltar.xaloptimizer.feature.GuiItemsFeature;
import org.xaltar.xaloptimizer.feature.IrisGuardFeature;
import org.xaltar.xaloptimizer.feature.MapColorFeature;
import org.xaltar.xaloptimizer.feature.ModelsFeature;
import org.xaltar.xaloptimizer.feature.ParticleExtractFeature;
import org.xaltar.xaloptimizer.feature.ParticleLightCache;
import org.xaltar.xaloptimizer.feature.ParticleCollisionFeature;
import org.xaltar.xaloptimizer.feature.ParticleLightFeature;
import org.xaltar.xaloptimizer.feature.ParticleRotationFeature;
import org.xaltar.xaloptimizer.feature.PlayerNameFeature;
import org.xaltar.xaloptimizer.feature.PreparedTextFeature;
import org.xaltar.xaloptimizer.feature.QuickPackFeature;
import org.xaltar.xaloptimizer.feature.ReflexFeature;
import org.xaltar.xaloptimizer.feature.StartupFeature;
import org.xaltar.xaloptimizer.feature.TextSplitterFeature;
import org.xaltar.xaloptimizer.feature.YieldSkipFeature;
import org.xaltar.xaloptimizer.feature.TextWidthFeature;
import org.xaltar.xaloptimizer.feature.TranslationTemplateFeature;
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
    private GuiItemsFeature guiItems;
    private TextWidthFeature textWidth;
    private AntiLagFeature antiLag;
    private ReflexFeature reflex;
    private QuickPackFeature quickPack;
    private IrisGuardFeature irisGuard;
    private ParticleLightFeature particleLight;
    private ParticleExtractFeature particleExtract;
    private TextSplitterFeature textSplitter;
    private PreparedTextFeature preparedText;
    private BidiFastPathFeature bidiFastPath;
    private MapColorFeature mapColor;
    private AvatarScoreFeature avatarScore;
    private DebugChartFeature debugChart;
    private TranslationTemplateFeature translationTemplate;
    private BlockEntitiesFeature blockEntities;
    private ParticleRotationFeature particleRotation;
    private PlayerNameFeature playerName;
    private ParticleCollisionFeature particleCollision;
    private ModelsFeature models;
    private ChunksFeature chunks;
    private StartupFeature startup;
    private YieldSkipFeature yieldSkip;
    private EntityLightFeature entityLight;
    private EntityCullFeature entityCull;
    private BlockLightFeature blockLight;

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

    /** Cache de lumière des particules actif, ou {@code null} quand la feature est éteinte. */
    public static ParticleLightCache particleLightCache() {
        XalOptimizer current = instance;
        if (current == null || current.particleLight == null) {
            return null;
        }
        return current.particleLight.cache();
    }

    /** Cache de lumière des entités actif, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.LightValueCache entityLightCache() {
        XalOptimizer current = instance;
        if (current == null || current.entityLight == null) {
            return null;
        }
        return current.entityLight.cache();
    }

    /** Cache des cooldowns actif, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.FloatFrameCache guiCooldownCache() {
        XalOptimizer current = instance;
        if (current == null || current.guiItems == null) {
            return null;
        }
        return current.guiItems.cooldownCache();
    }

    /** Cache de culling d'entités actif, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.FrameBooleanCache entityCullCache() {
        XalOptimizer current = instance;
        if (current == null || current.entityCull == null) {
            return null;
        }
        return current.entityCull.cache();
    }

    /** Cache de luminosité par bloc actif, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.LightValueCache blockLightCache() {
        XalOptimizer current = instance;
        if (current == null || current.blockLight == null) {
            return null;
        }
        return current.blockLight.cache();
    }

    /** Feature de texte préparé, ou {@code null} quand indisponible. */
    public static PreparedTextFeature preparedText() {
        XalOptimizer current = instance;
        return current == null ? null : current.preparedText;
    }

    /** Feature de chemin rapide bidi LTR, ou {@code null} quand indisponible. */
    public static BidiFastPathFeature bidiFastPath() {
        XalOptimizer current = instance;
        return current == null ? null : current.bidiFastPath;
    }

    /** Table des couleurs de carte active, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.PackedColorTable mapColorTable() {
        XalOptimizer current = instance;
        if (current == null || current.mapColor == null) {
            return null;
        }
        return current.mapColor.table();
    }

    /** Cache des textes de score sous le pseudo, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.AvatarScoreCache avatarScoreCache() {
        XalOptimizer current = instance;
        if (current == null || current.avatarScore == null) {
            return null;
        }
        return current.avatarScore.cache();
    }

    /** Décomposition mémorisée d'un modèle de traduction sans argument, ou {@code null}. */
    public static Object translationTemplateLookup(String key, String fallback) {
        XalOptimizer current = instance;
        if (current == null || current.translationTemplate == null) {
            return null;
        }
        org.xaltar.xaloptimizer.feature.TranslationTemplateCache cache = current.translationTemplate.cache();
        return cache == null
                ? null
                : cache.get(net.minecraft.locale.Language.getInstance(), key, fallback);
    }

    /** Enregistre la décomposition d'un modèle de traduction sans argument. */
    public static void translationTemplateStore(String key, String fallback, Object parts) {
        XalOptimizer current = instance;
        if (current == null || current.translationTemplate == null || parts == null) {
            return;
        }
        org.xaltar.xaloptimizer.feature.TranslationTemplateCache cache = current.translationTemplate.cache();
        if (cache != null) {
            cache.put(net.minecraft.locale.Language.getInstance(), key, fallback, parts);
        }
    }

    /** Démarrage / rechargement : {@code true} quand la lecture des langues est accélérée. */
    public static boolean startupActive() {
        XalOptimizer current = instance;
        return current != null && current.startup != null && current.startup.active();
    }

    /** Modèles : {@code true} quand le quaternion des parties est réutilisé. */
    public static boolean modelsActive() {
        XalOptimizer current = instance;
        return current != null && current.models != null && current.models.active();
    }

    /** Chunks : {@code true} quand les tampons du graphe de visibilité sont réutilisés. */
    public static boolean chunksActive() {
        XalOptimizer current = instance;
        return current != null && current.chunks != null && current.chunks.active();
    }

    /** Collisions des particules : {@code true} quand le saut en air est actif. */
    public static boolean particleCollisionActive() {
        XalOptimizer current = instance;
        return current != null && current.particleCollision != null && current.particleCollision.active();
    }

    /** Cache des composants de nom des joueurs, ou {@code null} quand la feature est éteinte. */
    public static org.xaltar.xaloptimizer.feature.PlayerNameCache playerNameCache() {
        XalOptimizer current = instance;
        if (current == null || current.playerName == null) {
            return null;
        }
        return current.playerName.cache();
    }

    /** Rotation des particules : {@code true} quand le quaternion est réutilisé. */
    public static boolean particleRotationActive() {
        XalOptimizer current = instance;
        return current != null && current.particleRotation != null && current.particleRotation.active();
    }

    /** Block entities : {@code true} quand le test de portée sans allocation est actif. */
    public static boolean blockEntitiesActive() {
        XalOptimizer current = instance;
        return current != null && current.blockEntities != null && current.blockEntities.active();
    }

    /** Vide le cache des modèles de traduction (rechargement de ressources). */
    public static void invalidateTranslationTemplateCache() {
        XalOptimizer current = instance;
        if (current != null && current.translationTemplate != null) {
            current.translationTemplate.invalidate();
        }
    }

    /** Graphes F3 : {@code true} quand la fusion des colonnes est active. */
    public static boolean debugChartActive() {
        XalOptimizer current = instance;
        return current != null && current.debugChart != null && current.debugChart.active();
    }

    /** Clears cached text widths after a resource reload or font option change. */
    public static void invalidateTextWidthCache() {
        XalOptimizer current = instance;
        if (current != null && current.textWidth != null) {
            current.textWidth.invalidate();
        }
    }

    /** Clears prepared text and visual-order caches after a font/language reload. */
    public static void invalidatePreparedTextCache() {
        XalOptimizer current = instance;
        if (current != null && current.preparedText != null) {
            current.preparedText.invalidate();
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
        if (current.particleLight != null) {
            current.particleLight.onClientTick();
        }
        if (current.entityLight != null) {
            current.entityLight.onClientTick();
        }
        if (current.blockLight != null) {
            current.blockLight.onClientTick();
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
        guiItems = new GuiItemsFeature();
        features.register(guiItems);
        textWidth = new TextWidthFeature(config, metrics);
        features.register(textWidth);
        quickPack = new QuickPackFeature(config, metrics);
        features.register(quickPack);
        irisGuard = new IrisGuardFeature(metrics);
        features.register(irisGuard);
        particleLight = new ParticleLightFeature(metrics);
        features.register(particleLight);
        particleExtract = new ParticleExtractFeature();
        features.register(particleExtract);
        textSplitter = new TextSplitterFeature();
        features.register(textSplitter);
        preparedText = new PreparedTextFeature();
        features.register(preparedText);
        bidiFastPath = new BidiFastPathFeature();
        features.register(bidiFastPath);
        mapColor = new MapColorFeature();
        features.register(mapColor);
        avatarScore = new AvatarScoreFeature();
        features.register(avatarScore);
        debugChart = new DebugChartFeature();
        features.register(debugChart);
        translationTemplate = new TranslationTemplateFeature();
        features.register(translationTemplate);
        blockEntities = new BlockEntitiesFeature();
        features.register(blockEntities);
        particleRotation = new ParticleRotationFeature();
        features.register(particleRotation);
        playerName = new PlayerNameFeature();
        features.register(playerName);
        particleCollision = new ParticleCollisionFeature();
        features.register(particleCollision);
        models = new ModelsFeature();
        features.register(models);
        chunks = new ChunksFeature();
        features.register(chunks);
        startup = new StartupFeature();
        features.register(startup);
        yieldSkip = new YieldSkipFeature();
        features.register(yieldSkip);
        entityLight = new EntityLightFeature(metrics);
        features.register(entityLight);
        entityCull = new EntityCullFeature();
        features.register(entityCull);
        blockLight = new BlockLightFeature(metrics);
        features.register(blockLight);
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
        CompatDecision decision = resolver.resolve(
                GraphicsMode.AUTO, minecraftVersion, XalVulkanBridge.loaded(), installedMods);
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
            if (modLoaded("sodium-extra")) {
                // Sodium Extra (« steady debug hud ») redirige les mêmes appels du HUD F3 :
                // on lui laisse la main, sinon son injecteur requis échoue (InjectionError).
                LOG.info("Compat: f3Cache laissé à sodium-extra (steady debug hud)");
            } else {
                requested.add(F3CacheFeature.KEY);
            }
        }
        if (config.getBoolean("enabled") && config.getBoolean("guiItems")) {
            requested.add(GuiItemsFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("textWidthCache")) {
            requested.add(TextWidthFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("quickPackLoad")) {
            requested.add(QuickPackFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("irisGuard")) {
            requested.add(IrisGuardFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("particleLight")) {
            requested.add(ParticleLightFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("particles")) {
            requested.add(ParticleExtractFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("textSplitter")) {
            requested.add(TextSplitterFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("preparedText")) {
            requested.add(PreparedTextFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("bidiFastPath")) {
            requested.add(BidiFastPathFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("mapColor")) {
            requested.add(MapColorFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("avatarScore")) {
            requested.add(AvatarScoreFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("debugChart")) {
            requested.add(DebugChartFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("translationTemplate")) {
            requested.add(TranslationTemplateFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("blockEntities")) {
            requested.add(BlockEntitiesFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("particleRotation")) {
            requested.add(ParticleRotationFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("playerName")) {
            requested.add(PlayerNameFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("particleCollision")) {
            requested.add(ParticleCollisionFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("models")) {
            requested.add(ModelsFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("chunks")) {
            requested.add(ChunksFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("startup")) {
            requested.add(StartupFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("yieldSkip")) {
            requested.add(YieldSkipFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("entityLight")) {
            requested.add(EntityLightFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("entityCull")) {
            requested.add(EntityCullFeature.KEY);
        }
        if (config.getBoolean("enabled") && config.getBoolean("blockLight")) {
            requested.add(BlockLightFeature.KEY);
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
                .defineBoolean("guiItems", true, "Reuse cached item count strings instead of formatting them every frame")
                .defineInt("f3CacheMs", 250, 50, 2000, "F3 cache refresh interval in milliseconds")
                .defineBoolean("textWidthCache", true, "Cache text width measurements")
                .defineInt("textWidthCacheSize", 4096, 256, 65536, "Maximum cached text width entries")
                .defineBoolean("quickPackLoad", true, "Index pack ZIP entries for faster listings")
                .defineBoolean("irisGuard", true, "Warn when Iris shader packs run through XalVulkan's OpenGL path")
                .defineBoolean("particleLight", true, "Cache the light colour looked up by every particle each tick")
                .defineBoolean("particles", true, "Skip particle extraction and ticking when nothing has to be processed")
                .defineBoolean("textSplitter", true, "Measure formatted text width without per-call allocations")
                .defineBoolean("preparedText", true, "Reuse prepared text between frames instead of rebuilding glyphs")
                .defineBoolean("bidiFastPath", true, "Skip ICU bidi reordering for left-to-right text")
                .defineBoolean("mapColor", true, "Tabulate packed map colours instead of recomputing ARGB per pixel")
                .defineBoolean("avatarScore", true, "Reuse the score text shown below player name tags")
                .defineBoolean("debugChart", true, "Merge adjacent F3 chart bars into a single rectangle")
                .defineBoolean("translationTemplate", true, "Reuse decomposed argument-less translation templates")
                .defineBoolean("blockEntities", true, "Block entity view-distance check without allocating a Vec3")
                .defineBoolean("particleRotation", true, "Reuse the camera-facing rotation quaternion of quad particles")
                .defineBoolean("playerName", true, "Reuse the literal name component of players")
                .defineBoolean("particleCollision", true, "Skip particle block collision when the swept volume is only air")
                .defineBoolean("models", true, "Reuse the model part rotation quaternion instead of allocating one")
                .defineBoolean("chunks", true, "Reuse visibility graph scratch set and queue")
                .defineBoolean("startup", true, "Skip format regex on translation values without placeholders")
                .defineBoolean("yieldSkip", true, "Drop the useless Thread.yield before the 100us task park")
                .defineBoolean("entityLight", true, "Cache the packed light of entities for one client tick")
                .defineBoolean("entityCull", true, "Memoise entity culling per frame")
                .defineBoolean("blockLight", true, "Cache per-block brightness lookups for one client tick")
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

    private static boolean modLoaded(String id) {
        try {
            return FabricLoader.getInstance().isModLoaded(id);
        } catch (Throwable unavailable) {
            return false;
        }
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
