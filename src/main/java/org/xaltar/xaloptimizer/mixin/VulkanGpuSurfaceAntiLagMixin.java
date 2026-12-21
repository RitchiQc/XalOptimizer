package org.xaltar.xaloptimizer.mixin;

//? if >=26.2 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag;
//?}

//? if >=26.3 {
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanGpuSurface")
//?}
//? if >=26.2 && <26.3 {
/*@Mixin(targets = "com.mojang.blaze3d.vulkan.VulkanGpuSurface")
*///?}
//? if >=26.2 {
abstract class VulkanGpuSurfaceAntiLagMixin {
    @Inject(method = "present", at = @At("HEAD"))
    private void xaloptimizer$antiLag(CallbackInfo info) {
        VulkanAntiLag.onPresent();
    }
}
//?}
//? if <26.2 {
/*class VulkanGpuSurfaceAntiLagMixin {
    private VulkanGpuSurfaceAntiLagMixin() {
    }
}
*///?}
