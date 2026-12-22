package org.xaltar.xaloptimizer.mixin;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.ui.XalOptimizerScreen;

/**
 * Ajoute un bouton « XalOptimizer » en tête de l'écran Options Vidéo (ouvre
 * l'écran de réglage des optimisations).
 */
@Mixin(VideoSettingsScreen.class)
abstract class VideoSettingsScreenMixin {
    @Inject(method = "addOptions", at = @At("HEAD"))
    private void xaloptimizer$addButton(CallbackInfo info) {
        Minecraft minecraft = Minecraft.getInstance();
        Screen parent = (Screen) (Object) this;
        Options options = minecraft.options;
        Button button = Button.builder(Component.literal("XalOptimizer (optimisations)"),
                        pressed -> open(minecraft, parent, options))
                .bounds(0, 0, 150, 20).build();
        OptionsSubScreenAccessor accessor = (OptionsSubScreenAccessor) (Object) this;
        //? if >=26.2 {
        accessor.xaloptimizer$getList().addBig(button);
        //?} else {
        /*button.setWidth(310);
        accessor.xaloptimizer$getList().addSmall(List.of(button));
        *///?}
    }

    private static void open(Minecraft minecraft, Screen parent, Options options) {
        XalOptimizerScreen screen = new XalOptimizerScreen(parent, options);
        //? if >=26.2 {
        minecraft.gui.setScreen(screen);
        //?} else {
        /*minecraft.setScreen(screen);
        *///?}
    }
}
