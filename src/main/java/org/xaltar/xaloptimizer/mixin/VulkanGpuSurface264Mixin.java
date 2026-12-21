package org.xaltar.xaloptimizer.mixin;

//? if >=26.4 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag264;

/** Submits AMD Anti-Lag 2 presentation markers before each Vulkan present. */
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanGpuSurface")
abstract class VulkanGpuSurface264Mixin {
    @Inject(method = "present", at = @At("HEAD"))
    private void xaloptimizer$antiLag(CallbackInfo info) {
        VulkanAntiLag264.onPresent();
    }
}
//?} else {
/*class VulkanGpuSurface264Mixin {
    private VulkanGpuSurface264Mixin() {
    }
}
*///?}
