package org.xaltar.xaloptimizer.mixin;

//? if >=26.3 {
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
//?}
//? if >=26.2 && <26.3 {
/*import com.mojang.blaze3d.vulkan.VulkanDevice;
*///?}
//? if >=26.2 {
import org.lwjgl.vulkan.VkDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag;
import org.xaltar.xaloptimizer.latency.VulkanReflex;

/** Captures and releases the Vulkan device used for Anti-Lag and Reflex updates. */
@Mixin(VulkanDevice.class)
abstract class VulkanDeviceAntiLagMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void xaloptimizer$captureDevice(CallbackInfo info) {
        VkDevice device = ((VulkanDevice) (Object) this).vkDevice();
        VulkanAntiLag.onDeviceCreated(device);
        VulkanReflex.onDeviceCreated(device);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void xaloptimizer$releaseDevice(CallbackInfo info) {
        VulkanReflex.onDeviceClosed();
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
