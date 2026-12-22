package org.xaltar.xaloptimizer.ui;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.Component;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.FeatureRegistry;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * Écran de réglage XalOptimizer, dans le style des options vanilla
 * ({@link OptionsSubScreen} : titre, sections, liste défilante, bouton Done,
 * retour à l'écran précédent). Chaque changement est appliqué à chaud
 * ({@link FeatureRegistry}) et enregistré dans {@code config/xaloptimizer.json}.
 */
public final class XalOptimizerScreen extends OptionsSubScreen {
    private static final Integer[] FPS_LEVELS = {5, 10, 15, 20, 30, 45, 60, 90, 120};
    private static final Integer[] IDLE_FPS_LEVELS = {5, 10, 15, 20, 30, 60};
    private static final Integer[] IDLE_SECONDS = {0, 60, 120, 300, 600, 1200};
    private static final Integer[] BATTERY_FPS = {0, 15, 30, 45, 60, 120};

    public XalOptimizerScreen(Screen lastScreen, Options options) {
        super(lastScreen, options, Component.literal("XalOptimizer"));
    }

    public static Screen currentScreen(Minecraft client) {
        //? if >=26.2 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    /** Ouvre l'écran de réglage (écran courant comme parent). */
    public static void open(Minecraft client) {
        XalOptimizerScreen screen = new XalOptimizerScreen(currentScreen(client), client.options);
        //? if >=26.2 {
        client.gui.setScreen(screen);
        //?} else {
        /*client.setScreen(screen);
        *///?}
    }

    /** Crochet de test : ouvre Options Vidéo (le bouton XalOptimizer est en tête de liste). */
    public static void openVideo(Minecraft client) {
        Screen video = new net.minecraft.client.gui.screens.options.VideoSettingsScreen(
                currentScreen(client), client, client.options);
        //? if >=26.2 {
        client.gui.setScreen(video);
        //?} else {
        /*client.setScreen(video);
        *///?}
    }

    @Override
    protected void addOptions() {
        XalConfig config = XalOptimizer.config();
        FeatureRegistry registry = XalOptimizer.features();
        if (config == null || registry == null) {
            return;
        }

        this.list.addHeader(Component.literal("Optimisation"));
        addWidget(booleanOption(config, "enabled", value -> setMaster(config, registry, value)));
        addFeature(config, registry, "dynamicFps");
        addFeature(config, registry, "f3Cache");
        addFeature(config, registry, "textWidthCache");
        addFeature(config, registry, "quickPackLoad");

        this.list.addHeader(Component.literal("Limitation de FPS (dynamicFps)"));
        addWidget(intOption(config, "unfocusedFps", FPS_LEVELS));
        addWidget(intOption(config, "idleFps", IDLE_FPS_LEVELS));
        addWidget(intOption(config, "idleSeconds", IDLE_SECONDS));
        addWidget(intOption(config, "batteryFps", BATTERY_FPS));

        //? if >=26.2 {
        this.list.addHeader(Component.literal("Latence (Vulkan)"));
        addFeature(config, registry, "antilag2");
        addFeature(config, registry, "reflex");
        //?}

        this.list.addHeader(Component.literal("Diagnostic"));
        addWidget(new StringWidget(0, 0, 150, 20, statusLine(registry), this.font));
        addWidget(Button.builder(Component.literal("Réinitialiser"), button -> {
            reset(config, registry);
            this.rebuildWidgets();
        }).bounds(0, 0, 150, 20).build());
    }

    private void addFeature(XalConfig config, FeatureRegistry registry, String key) {
        if (!config.keys().contains(key)) {
            return;
        }
        addWidget(booleanOption(config, key, value -> setFeature(config, registry, key, value)));
    }

    /**
     * Ajoute un widget en pleine largeur. {@code OptionsList.addBig(AbstractWidget)}
     * n'existe qu'à partir de 26.2 ; sur 1.21.11 et 26.1 on passe par
     * {@code addSmall} avec un widget de la largeur d'une rangée vanilla (310).
     */
    private void addWidget(AbstractWidget widget) {
        //? if >=26.2 {
        this.list.addBig(widget);
        //?} else {
        /*widget.setWidth(310);
        this.list.addSmall(List.of(widget));
        *///?}
    }

    private CycleButton<Boolean> booleanOption(XalConfig config, String key, Consumer<Boolean> setter) {
        return CycleButton.onOffBuilder(config.getBoolean(key))
                .create(0, 0, 150, 20, Component.literal(FeatureLabels.label(key)),
                        (button, value) -> setter.accept(value));
    }

    private CycleButton<Integer> intOption(XalConfig config, String key, Integer[] values) {
        int current = FeatureLabels.closest(values, config.getInt(key));
        return CycleButton.builder(
                        (Integer value) -> Component.literal(FeatureLabels.valueLabel(key, value)), current)
                .withValues(values)
                .create(0, 0, 150, 20, Component.literal(FeatureLabels.label(key)),
                        (button, value) -> {
                            XalConfig cfg = XalOptimizer.config();
                            if (cfg != null) {
                                cfg.set(key, value);
                                XalOptimizer.saveConfigNow();
                            }
                        });
    }

    private static Component statusLine(FeatureRegistry registry) {
        StringBuilder text = new StringBuilder(FeatureLabels.statusLine(
                registry.enabledKeys().size(), registry.keys().size()));
        Map<String, String> failures = registry.failures();
        if (!failures.isEmpty()) {
            text.append(" — échec : ").append(String.join(", ", failures.keySet()));
        }
        return Component.literal(text.toString());
    }

    private static void setFeature(XalConfig config, FeatureRegistry registry, String key, boolean value) {
        config.set(key, value);
        XalOptimizer.saveConfigNow();
        if (value && config.getBoolean("enabled")) {
            registry.enable(key);
        } else {
            registry.disable(key);
        }
    }

    private static void setMaster(XalConfig config, FeatureRegistry registry, boolean value) {
        config.set("enabled", value);
        XalOptimizer.saveConfigNow();
        for (String key : registry.keys()) {
            if (value && config.getBoolean(key)) {
                registry.enable(key);
            } else {
                registry.disable(key);
            }
        }
    }

    private static void reset(XalConfig config, FeatureRegistry registry) {
        config.resetAll();
        XalOptimizer.saveConfigNow();
        boolean master = config.getBoolean("enabled");
        for (String key : registry.keys()) {
            if (master && config.getBoolean(key)) {
                registry.enable(key);
            } else {
                registry.disable(key);
            }
        }
    }
}
