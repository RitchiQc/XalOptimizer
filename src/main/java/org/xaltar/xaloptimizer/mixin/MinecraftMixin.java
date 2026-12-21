package org.xaltar.xaloptimizer.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;

/** Forwards the end of every client tick to XalOptimizer. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void xaloptimizer$onClientTick(CallbackInfo info) {
        XalOptimizer.onClientTick((Minecraft) (Object) this);
    }
}
