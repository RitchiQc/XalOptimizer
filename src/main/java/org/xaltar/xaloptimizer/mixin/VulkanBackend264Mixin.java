package org.xaltar.xaloptimizer.mixin;

//? if >=26.4 {
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VK12;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.AntiLagFeature;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag264;

/** Enables the AMD Anti-Lag 2 extension when Minecraft creates its Vulkan device. */
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanBackend")
abstract class VulkanBackend264Mixin {
    @Redirect(
            method = "createDevice(Lcom/mojang/renderpearl/backend/vulkan/init/FeatureSet;Lcom/mojang/renderpearl/backend/vulkan/VulkanPhysicalDevice;)Lorg/lwjgl/vulkan/VkDevice;",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/vulkan/VK12;vkCreateDevice(Lorg/lwjgl/vulkan/VkPhysicalDevice;Lorg/lwjgl/vulkan/VkDeviceCreateInfo;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Lorg/lwjgl/PointerBuffer;)I"))
    private static int xaloptimizer$createDevice(
            VkPhysicalDevice physicalDevice,
            VkDeviceCreateInfo createInfo,
            VkAllocationCallbacks allocator,
            PointerBuffer pDevice) {
        long originalPNext = createInfo.pNext();
        PointerBuffer originalExtensions = createInfo.ppEnabledExtensionNames();
        AntiLagFeature feature = XalOptimizer.antiLag();
        boolean patched = feature != null
                && feature.active()
                && VulkanAntiLag264.patch(physicalDevice, createInfo);
        int result = VK12.vkCreateDevice(physicalDevice, createInfo, allocator, pDevice);
        if (result != 0 && patched) {
            createInfo.pNext(originalPNext);
            createInfo.ppEnabledExtensionNames(originalExtensions);
            VulkanAntiLag264.release();
            result = VK12.vkCreateDevice(physicalDevice, createInfo, allocator, pDevice);
        }
        return result;
    }
}
//?} else {
/*class VulkanBackend264Mixin {
    private VulkanBackend264Mixin() {
    }
}
*///?}
