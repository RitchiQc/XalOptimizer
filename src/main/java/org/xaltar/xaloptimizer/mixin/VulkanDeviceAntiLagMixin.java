package org.xaltar.xaloptimizer.mixin;

//? if >=26.3 {
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
//?}
//? if >=26.2 && <26.3 {
/*import com.mojang.blaze3d.vulkan.VulkanDevice;
*///?}
//? if >=26.2 {
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag;

/** Captures and releases the Vulkan device used for Anti-Lag updates. */
@Mixin(VulkanDevice.class)
abstract class VulkanDeviceAntiLagMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void xaloptimizer$captureDevice(CallbackInfo info) {
        VulkanAntiLag.onDeviceCreated(((VulkanDevice) (Object) this).vkDevice());
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void xaloptimizer$releaseDevice(CallbackInfo info) {
        VulkanAntiLag.onDeviceClosed();
    }
}
//?}
//? if <26.2 {
/*class VulkanDeviceAntiLagMixin {
    private VulkanDeviceAntiLagMixin() {
    }
}
*///?}
