package org.xaltar.xaloptimizer.mixin;

//? if >=26.2 {
import java.nio.LongBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRSwapchain;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkSwapchainCreateInfoKHR;
import org.lwjgl.vulkan.VkSwapchainLatencyCreateInfoNV;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag;
import org.xaltar.xaloptimizer.latency.VulkanReflex;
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
        VulkanReflex.onPresentStart();
    }

    @Inject(method = "present", at = @At("RETURN"))
    private void xaloptimizer$reflexPresentEnd(CallbackInfo info) {
        VulkanReflex.onPresentEnd();
    }

    @Inject(method = "acquireNextTexture", at = @At("HEAD"))
    private void xaloptimizer$reflexFrameStart(CallbackInfo info) {
        VulkanReflex.onFrameStart();
    }

    @Redirect(
            method = "configure",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/vulkan/KHRSwapchain;vkCreateSwapchainKHR(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkSwapchainCreateInfoKHR;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"))
    private static int xaloptimizer$createSwapchain(
            VkDevice device,
            VkSwapchainCreateInfoKHR createInfo,
            VkAllocationCallbacks allocator,
            LongBuffer swapchains) {
        long originalPNext = createInfo.pNext();
        boolean patched = false;
        int result;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            if (VulkanReflex.wantsLatencySwapchain()) {
                VkSwapchainLatencyCreateInfoNV latency =
                        VkSwapchainLatencyCreateInfoNV.calloc(stack).sType$Default();
                latency.pNext(originalPNext);
                latency.latencyModeEnable(true);
                createInfo.pNext(latency.address());
                patched = true;
            }
            result = KHRSwapchain.vkCreateSwapchainKHR(device, createInfo, allocator, swapchains);
            if (result != 0 && patched) {
                createInfo.pNext(originalPNext);
                patched = false;
                result = KHRSwapchain.vkCreateSwapchainKHR(device, createInfo, allocator, swapchains);
            }
        }
        if (result == 0 && patched && swapchains != null && swapchains.remaining() > 0) {
            VulkanReflex.onSwapchainCreated(swapchains.get(swapchains.position()));
        }
        return result;
    }
}
//?}
//? if <26.2 {
/*class VulkanGpuSurfaceAntiLagMixin {
    private VulkanGpuSurfaceAntiLagMixin() {
    }
}
*///?}
