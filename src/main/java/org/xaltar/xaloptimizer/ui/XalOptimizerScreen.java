package org.xaltar.xaloptimizer.ui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.FeatureRegistry;
import org.xaltar.xaloptimizer.XalOptimizer;

/** Minimal vanilla screen toggling XalOptimizer features. */
public final class XalOptimizerScreen extends Screen {
    private final Screen parent;

    public XalOptimizerScreen() {
        this(null);
    }

    public XalOptimizerScreen(Screen parent) {
        super(Component.literal("XalOptimizer"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        if (parent != null) {
            //? if >=26.2 {
            this.minecraft.gui.setScreen(parent);
            //?} else {
            /*this.minecraft.setScreen(parent);
            *///?}
            return;
        }
        super.onClose();
    }

    public static Screen currentScreen(Minecraft client) {
        //? if >=26.2 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    public static void open(Minecraft client) {
        XalOptimizerScreen screen = new XalOptimizerScreen();
        //? if >=26.2 {
        client.gui.setScreen(screen);
        //?} else {
        /*client.setScreen(screen);
        *///?}
    }

    @Override
    protected void init() {
        FeatureRegistry registry = XalOptimizer.features();
        XalConfig config = XalOptimizer.config();
        if (registry == null || config == null) {
            return;
        }
        List<String> keys = registry.keys();
        int buttonWidth = 220;
        int buttonHeight = 20;
        int spacing = 24;
        int total = keys.size() + 1;
        int startX = (this.width - buttonWidth) / 2;
        int y = Math.max(30, (this.height - total * spacing) / 2);
        for (String key : keys) {
            if (!config.keys().contains(key)) {
                continue;
            }
            Button button = Button.builder(label(key, config.getBoolean(key)), pressed -> {
                boolean next = !config.getBoolean(key);
                config.set(key, next);
                XalOptimizer.saveConfigNow();
                if (next) {
                    registry.enable(key);
                } else {
                    registry.disable(key);
                }
                pressed.setMessage(label(key, next));
            }).bounds(startX, y, buttonWidth, buttonHeight).build();
            addRenderableWidget(button);
            y += spacing;
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), pressed -> this.onClose())
                .bounds(startX, y, buttonWidth, buttonHeight)
                .build());
    }

    private static Component label(String key, boolean enabled) {
        return Component.literal(key + ": " + (enabled ? "ON" : "OFF"));
    }
}
