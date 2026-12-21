package org.xaltar.xaloptimizer.latency;

//? if >=26.2 {
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.NVLowLatency2;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkExtensionProperties;
import org.lwjgl.vulkan.VkLatencySleepModeInfoNV;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkSetLatencyMarkerInfoNV;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.ReflexFeature;

/**
 * NVIDIA Reflex support for the Minecraft 26.2+ Vulkan renderer, built on {@code VK_NV_low_latency2}.
 * Everything is skipped on devices that do not expose the extension (AMD, Intel, ...).
 */
public final class VulkanReflex {
    private static final Logger LOGGER = LoggerFactory.getLogger("XalOptimizer");
    private static volatile VkDevice device;
    private static volatile long swapchain;
    private static volatile boolean extensionPatched;
    private static volatile boolean deviceSupportsLatency;
    private static volatile boolean firstMarkerLogged;
    private static long frameId;
    private static PointerBuffer extensionArray;
    private static ByteBuffer extensionName;

    private VulkanReflex() {
    }

    /** Returns true when the physical device exposes {@code VK_NV_low_latency2}. */
    public static boolean supports(VkPhysicalDevice physicalDevice) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer count = stack.callocInt(1);
            VK10.vkEnumerateDeviceExtensionProperties(physicalDevice, (CharSequence) null, count, null);
            int available = count.get(0);
            if (available <= 0) {
                return false;
            }
            VkExtensionProperties.Buffer properties = VkExtensionProperties.calloc(available, stack);
            VK10.vkEnumerateDeviceExtensionProperties(physicalDevice, (CharSequence) null, count, properties);
            int limit = Math.min(available, count.get(0));
            for (int index = 0; index < limit; index++) {
                if (NVLowLatency2.VK_NV_LOW_LATENCY_2_EXTENSION_NAME.equals(
                        properties.get(index).extensionNameString())) {
                    return true;
                }
            }
            return false;
        }
    }

    /** Adds {@code VK_NV_low_latency2} to the device extensions when supported. */
    public static boolean patch(VkPhysicalDevice physicalDevice, VkDeviceCreateInfo createInfo) {
        if (!supports(physicalDevice)) {
            LOGGER.info("NVIDIA Reflex: VK_NV_low_latency2 not supported on this device, skipping");
            return false;
        }
        release();
        extensionName = MemoryUtil.memUTF8(NVLowLatency2.VK_NV_LOW_LATENCY_2_EXTENSION_NAME);
        PointerBuffer current = createInfo.ppEnabledExtensionNames();
        int count = current == null ? 0 : current.remaining();
        int base = current == null ? 0 : current.position();
        extensionArray = MemoryUtil.memAllocPointer(count + 1);
        for (int index = 0; index < count; index++) {
            extensionArray.put(index, current.get(base + index));
        }
        extensionArray.put(count, MemoryUtil.memAddress(extensionName));
        createInfo.ppEnabledExtensionNames(extensionArray);
        extensionPatched = true;
        LOGGER.info("NVIDIA Reflex: enabling {} at device creation", NVLowLatency2.VK_NV_LOW_LATENCY_2_EXTENSION_NAME);
        return true;
    }

    /** Frees the native memory allocated by {@link #patch(VkPhysicalDevice, VkDeviceCreateInfo)}. */
    public static void release() {
        extensionPatched = false;
        if (extensionArray != null) {
            extensionArray.free();
            extensionArray = null;
        }
        if (extensionName != null) {
            MemoryUtil.memFree(extensionName);
            extensionName = null;
        }
    }

    public static void onDeviceCreated(VkDevice vkDevice) {
        device = vkDevice;
        deviceSupportsLatency = extensionPatched;
        extensionPatched = false;
        swapchain = 0L;
        frameId = 0L;
        firstMarkerLogged = false;
    }

    public static void onDeviceClosed() {
        device = null;
        swapchain = 0L;
        deviceSupportsLatency = false;
        release();
    }

    /** Returns true when the next swapchain should be created with latency mode enabled. */
    public static boolean wantsLatencySwapchain() {
        return deviceSupportsLatency && featureActive();
    }

    public static void onSwapchainCreated(long handle) {
        VkDevice current = device;
        if (current == null) {
            return;
        }
        swapchain = handle;
        frameId = 0L;
        firstMarkerLogged = false;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkLatencySleepModeInfoNV mode = VkLatencySleepModeInfoNV.calloc(stack).sType$Default();
            mode.lowLatencyMode(true);
            mode.lowLatencyBoost(true);
            mode.minimumIntervalUs(0);
            int result = NVLowLatency2.vkSetLatencySleepModeNV(current, handle, mode);
            LOGGER.info("NVIDIA Reflex: latency sleep mode {} (result {})", result == 0 ? "enabled" : "failed", result);
        }
    }

    /** Called before acquiring the next swapchain image: starts a new frame. */
    public static void onFrameStart() {
        if (!active()) {
            return;
        }
        frameId++;
        marker(NVLowLatency2.VK_LATENCY_MARKER_SIMULATION_START_NV);
    }

    /** Called before presenting the frame. */
    public static void onPresentStart() {
        if (!active()) {
            return;
        }
        marker(NVLowLatency2.VK_LATENCY_MARKER_SIMULATION_END_NV);
        marker(NVLowLatency2.VK_LATENCY_MARKER_RENDERSUBMIT_START_NV);
        marker(NVLowLatency2.VK_LATENCY_MARKER_RENDERSUBMIT_END_NV);
        marker(NVLowLatency2.VK_LATENCY_MARKER_PRESENT_START_NV);
    }

    /** Called after presenting the frame. */
    public static void onPresentEnd() {
        if (!active()) {
            return;
        }
        marker(NVLowLatency2.VK_LATENCY_MARKER_PRESENT_END_NV);
    }

    /** Turns the latency sleep mode off when the feature is disabled at runtime. */
    public static void disable() {
        VkDevice current = device;
        long chain = swapchain;
        if (current == null || chain == 0L) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkLatencySleepModeInfoNV mode = VkLatencySleepModeInfoNV.calloc(stack).sType$Default();
            mode.lowLatencyMode(false);
            mode.lowLatencyBoost(false);
            mode.minimumIntervalUs(0);
            NVLowLatency2.vkSetLatencySleepModeNV(current, chain, mode);
        }
    }

    private static boolean active() {
        return deviceSupportsLatency && device != null && swapchain != 0L && featureActive();
    }

    private static boolean featureActive() {
        ReflexFeature feature = XalOptimizer.reflex();
        return feature != null && feature.active();
    }

    private static void marker(int marker) {
        VkDevice current = device;
        long chain = swapchain;
        if (current == null || chain == 0L) {
            return;
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkSetLatencyMarkerInfoNV info = VkSetLatencyMarkerInfoNV.calloc(stack).sType$Default();
            info.presentID(frameId);
            info.marker(marker);
            NVLowLatency2.vkSetLatencyMarkerNV(current, chain, info);
        }
        if (!firstMarkerLogged) {
            firstMarkerLogged = true;
            LOGGER.info("NVIDIA Reflex: active (latency markers enabled)");
        }
    }
}
//?} else {
/*public final class VulkanReflex {
    private VulkanReflex() {
    }

    public static void disable() {
    }
}
*///?}
