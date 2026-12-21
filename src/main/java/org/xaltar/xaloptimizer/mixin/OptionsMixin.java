package org.xaltar.xaloptimizer.mixin;

import java.util.Arrays;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.ui.UiKeybind;

/** Registers the XalOptimizer key binding in the vanilla options so it loads and saves. */
@Mixin(Options.class)
abstract class OptionsMixin {
    @Shadow
    @Final
    @Mutable
    private KeyMapping[] keyMappings;

    @Unique
    private boolean xaloptimizer$keyAdded;

    @Inject(method = "processOptions", at = @At("HEAD"))
    private void xaloptimizer$addKeyMapping(CallbackInfo info) {
        if (xaloptimizer$keyAdded) {
            return;
        }
        xaloptimizer$keyAdded = true;
        for (KeyMapping mapping : keyMappings) {
            if (mapping == UiKeybind.MENU) {
                return;
            }
        }
        KeyMapping[] extended = Arrays.copyOf(keyMappings, keyMappings.length + 1);
        extended[keyMappings.length] = UiKeybind.MENU;
        keyMappings = extended;
    }
}
