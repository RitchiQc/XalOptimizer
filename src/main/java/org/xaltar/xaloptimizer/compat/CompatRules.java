package org.xaltar.xaloptimizer.compat;

import java.util.ArrayList;
import java.util.List;
import org.xaltar.xallib.compat.ConflictRule;
import org.xaltar.xallib.compat.ModClass;
import org.xaltar.xallib.compat.ModCompat;
import org.xaltar.xaloptimizer.feature.DynamicFpsFeature;

/** Compatibility rules used to classify installed mods and detect conflicts. */
public final class CompatRules {
    private CompatRules() {
    }

    public static List<ModCompat> modRules() {
        return List.of(
                ModCompat.anyVersion(
                        "xalvulkan", "XalVulkan", ModClass.VULKAN_READY, "OpenGL frame composed onto Vulkan"),
                ModCompat.fromVersion("sodium", "0.9", "Sodium", ModClass.VULKAN_READY, "Native Vulkan support"),
                ModCompat.anyVersion(
                        "sodium", "Sodium", ModClass.NEEDS_PATCH, "OpenGL build (compatible with XalVulkan)"),
                ModCompat.fromVersion("iris", "1.12", "Iris Shaders", ModClass.VULKAN_READY, "Vulkan rewrite"),
                ModCompat.anyVersion(
                        "iris",
                        "Iris Shaders",
                        ModClass.NEEDS_PATCH,
                        "OpenGL build (kept on XalVulkan's OpenGL path)"),
                ModCompat.anyVersion("voxy", "Voxy", ModClass.GL_ONLY, "OpenGL only"),
                ModCompat.anyVersion("distanthorizons", "Distant Horizons", ModClass.VULKAN_READY, "Vulkan compatible"));
    }

    public static List<ConflictRule> conflictRules() {
        List<ConflictRule> rules = new ArrayList<>();
        rules.add(ConflictRule.disableFeature(
                "dynamic_fps",
                "Dynamic FPS is already installed: XalOptimizer's dynamicFps is disabled",
                DynamicFpsFeature.KEY));
        rules.add(ConflictRule.disableFeature(
                "quick-pack",
                "quick-pack already optimises pack ZIP loading: XalOptimizer's quickPackLoad is disabled",
                "quickPackLoad"));
        if (XalVulkanBridge.loaded()) {
            // XalVulkan garde le rendu OpenGL en interne : Voxy reste utilisable.
            rules.add(ConflictRule.warn(
                    "voxy", "Voxy stays on XalVulkan's internal OpenGL path: no native Vulkan terrain"));
        } else {
            rules.add(ConflictRule.forceOpenGl("voxy", "Voxy requires OpenGL: Vulkan features are unavailable"));
        }
        rules.add(ConflictRule.warn(
                "polydium",
                "Polydium provides overlapping optimisations and its own Vulkan backend"));
        rules.add(ConflictRule.disableFeature(
                "polyreflex",
                "PolyReflex already provides Reflex / Anti-Lag 2",
                "antilag2",
                "reflex"));
        return List.copyOf(rules);
    }
}
