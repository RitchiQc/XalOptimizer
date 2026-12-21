package org.xaltar.xaloptimizer.latency;

//? if >=26.4 {
import java.nio.ByteBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.AMDAntiLag;
import org.lwjgl.vulkan.VK11;
import org.lwjgl.vulkan.VkAntiLagDataAMD;
import org.lwjgl.vulkan.VkAntiLagPresentationInfoAMD;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceAntiLagFeaturesAMD;
import org.lwjgl.vulkan.VkPhysicalDeviceFeatures2;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.AntiLagFeature;

/** AMD Anti-Lag 2 support for the Minecraft 26.4 Vulkan renderer. */
public final class VulkanAntiLag264 {
    private static final Logger LOGGER = LoggerFactory.getLogger("XalOptimizer");
    private static volatile VkDevice device;
    private static volatile boolean firstPresentLogged;
    private static long frameIndex;
    private static PointerBuffer extensionArray;
    private static ByteBuffer extensionName;
    private static VkPhysicalDeviceAntiLagFeaturesAMD antiLagFeature;

    private VulkanAntiLag264() {
    }

    /**
     * Checks device support, then adds the Anti-Lag extension and feature to the device creation
     * info. Native allocations stay alive until {@link #release()} because the {@code VkDevice}
     * constructor reads the extension list and feature chain after this method returns.
     */
    public static boolean patch(VkPhysicalDevice physicalDevice, VkDeviceCreateInfo createInfo) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPhysicalDeviceFeatures2 features = VkPhysicalDeviceFeatures2.calloc(stack).sType$Default();
            VkPhysicalDeviceAntiLagFeaturesAMD supported =
                    VkPhysicalDeviceAntiLagFeaturesAMD.calloc(stack).sType$Default();
            features.pNext(supported.address());
            VK11.vkGetPhysicalDeviceFeatures2(physicalDevice, features);
            if (!supported.antiLag()) {
                return false;
            }
        }
        release();
        antiLagFeature = VkPhysicalDeviceAntiLagFeaturesAMD.calloc().sType$Default().antiLag(true);
        antiLagFeature.pNext(createInfo.pNext());
        createInfo.pNext(antiLagFeature.address());
        PointerBuffer current = createInfo.ppEnabledExtensionNames();
        int count = current == null ? 0 : current.remaining();
        int base = current == null ? 0 : current.position();
        extensionName = MemoryUtil.memUTF8(AMDAntiLag.VK_AMD_ANTI_LAG_EXTENSION_NAME);
        extensionArray = MemoryUtil.memAllocPointer(count + 1);
        for (int index = 0; index < count; index++) {
            extensionArray.put(index, current.get(base + index));
        }
        extensionArray.put(count, MemoryUtil.memAddress(extensionName));
        createInfo.ppEnabledExtensionNames(extensionArray);
        LOGGER.info("AMD Anti-Lag 2: enabling {} at device creation", AMDAntiLag.VK_AMD_ANTI_LAG_EXTENSION_NAME);
        return true;
    }

    /** Frees the native memory allocated by {@link #patch(VkPhysicalDevice, VkDeviceCreateInfo)}. */
    public static void release() {
        if (extensionArray != null) {
            extensionArray.free();
            extensionArray = null;
        }
        if (extensionName != null) {
            MemoryUtil.memFree(extensionName);
            extensionName = null;
        }
        if (antiLagFeature != null) {
            antiLagFeature.free();
            antiLagFeature = null;
        }
    }

    public static void onDeviceCreated(VkDevice vkDevice) {
        device = vkDevice;
        frameIndex = 0L;
        firstPresentLogged = false;
    }

    public static void onDeviceClosed() {
        VkDevice current = device;
        if (current != null) {
            send(current, AMDAntiLag.VK_ANTI_LAG_MODE_OFF_AMD, frameIndex);
        }
        device = null;
        release();
    }

    /** Called before each present: reports the presentation stage of the current frame. */
    public static void onPresent() {
        VkDevice current = device;
        if (current == null) {
            return;
        }
        AntiLagFeature feature = XalOptimizer.antiLag();
        if (feature == null || !feature.active()) {
            return;
        }
        long frame = frameIndex++;
        send(current, AMDAntiLag.VK_ANTI_LAG_MODE_ON_AMD, frame);
        feature.recordCall();
        if (!firstPresentLogged) {
            firstPresentLogged = true;
            LOGGER.info("AMD Anti-Lag 2: active (presentation markers enabled)");
        }
    }

    public static void disable() {
        VkDevice current = device;
        if (current != null) {
            send(current, AMDAntiLag.VK_ANTI_LAG_MODE_OFF_AMD, frameIndex);
        }
    }

    private static void send(VkDevice vkDevice, int mode, long frame) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkAntiLagPresentationInfoAMD presentation =
                    VkAntiLagPresentationInfoAMD.calloc(stack).sType$Default();
            presentation.stage(AMDAntiLag.VK_ANTI_LAG_STAGE_PRESENT_AMD);
            presentation.frameIndex(frame);
            VkAntiLagDataAMD data = VkAntiLagDataAMD.calloc(stack).sType$Default();
            data.mode(mode);
            data.maxFPS(0);
            data.pPresentationInfo(presentation);
            AMDAntiLag.vkAntiLagUpdateAMD(vkDevice, data);
        }
    }
}
//?} else {
/*public final class VulkanAntiLag264 {
    private VulkanAntiLag264() {
    }

    public static void disable() {
    }
}
*///?}
