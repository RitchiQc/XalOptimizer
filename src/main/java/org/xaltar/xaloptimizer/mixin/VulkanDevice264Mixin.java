package org.xaltar.xaloptimizer.mixin;

//? if >=26.4 {
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag264;

/** Captures and releases the Vulkan device used for Anti-Lag updates. */
@Mixin(VulkanDevice.class)
abstract class VulkanDevice264Mixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void xaloptimizer$captureDevice(CallbackInfo info) {
        VulkanAntiLag264.onDeviceCreated(((VulkanDevice) (Object) this).vkDevice());
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void xaloptimizer$releaseDevice(CallbackInfo info) {
        VulkanAntiLag264.onDeviceClosed();
    }
}
//?} else {
/*class VulkanDevice264Mixin {
    private VulkanDevice264Mixin() {
    }
}
*///?}
