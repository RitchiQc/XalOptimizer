package org.xaltar.xaloptimizer.mixin;

//? if >=26.2 {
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
import org.xaltar.xaloptimizer.feature.ReflexFeature;
import org.xaltar.xaloptimizer.latency.VulkanAntiLag;
import org.xaltar.xaloptimizer.latency.VulkanReflex;
//?}

//? if >=26.3 {
@Mixin(targets = "com.mojang.renderpearl.backend.vulkan.VulkanBackend")
//?}
//? if >=26.2 && <26.3 {
/*@Mixin(targets = "com.mojang.blaze3d.vulkan.VulkanBackend")
*///?}
//? if >=26.2 {
abstract class VulkanBackendAntiLagMixin {
    @Redirect(
//? if >=26.3 {
            method = "createDevice(Lcom/mojang/renderpearl/backend/vulkan/init/FeatureSet;Lcom/mojang/renderpearl/backend/vulkan/VulkanPhysicalDevice;)Lorg/lwjgl/vulkan/VkDevice;",
//?}
//? if >=26.2 && <26.3 {
            /*method = "createDevice(Ljava/util/Collection;Lcom/mojang/blaze3d/vulkan/VulkanPhysicalDevice;Ljava/util/Set;)Lorg/lwjgl/vulkan/VkDevice;",
*///?}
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
        AntiLagFeature antiLagFeature = XalOptimizer.antiLag();
        boolean antiLagPatched = antiLagFeature != null
                && antiLagFeature.active()
                && VulkanAntiLag.patch(physicalDevice, createInfo);
        ReflexFeature reflexFeature = XalOptimizer.reflex();
        boolean reflexPatched = reflexFeature != null
                && reflexFeature.active()
                && VulkanReflex.patch(physicalDevice, createInfo);
        int result = VK12.vkCreateDevice(physicalDevice, createInfo, allocator, pDevice);
        if (result != 0 && (antiLagPatched || reflexPatched)) {
            createInfo.pNext(originalPNext);
            createInfo.ppEnabledExtensionNames(originalExtensions);
            if (antiLagPatched) {
                VulkanAntiLag.release();
            }
            if (reflexPatched) {
                VulkanReflex.release();
            }
            result = VK12.vkCreateDevice(physicalDevice, createInfo, allocator, pDevice);
        }
        return result;
    }
}
//?}
//? if <26.2 {
/*class VulkanBackendAntiLagMixin {
    private VulkanBackendAntiLagMixin() {
    }
}
*///?}
