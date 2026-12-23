package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.log.XalLog;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.compat.XalVulkanBridge;

/**
 * Avertit quand des shaderpacks Iris sont rendus via le chemin OpenGL interne de
 * XalVulkan : la frame est ensuite composée vers Vulkan, ce qui coûte un readback
 * par image. Contrairement à Polydium, Iris n'est jamais désactivé.
 */
public final class IrisGuardFeature implements Feature {
    public static final String KEY = "irisGuard";
    private static final XalLog LOG = XalLog.forTag("IrisGuard");

    private final MetricsRegistry metrics;
    private volatile boolean active;

    public IrisGuardFeature(MetricsRegistry metrics) {
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Warn when Iris shader packs run through XalVulkan's OpenGL path";
    }

    @Override
    public void enable() {
        active = true;
        metrics.recordCall(KEY);
        if (!XalVulkanBridge.loaded()) {
            LOG.debug("XalVulkan absent : aucun avertissement de shaders");
            return;
        }
        if (!XalVulkanBridge.irisLoaded()) {
            LOG.info("XalVulkan actif : rendu OpenGL composé vers Vulkan, Sodium 0.8 compatible");
            return;
        }
        String pack = XalVulkanBridge.activeShaderPack();
        if (pack.isEmpty()) {
            LOG.info("XalVulkan + Iris : aucun shaderpack actif, "
                    + (XalVulkanBridge.composeAuto()
                    ? "flip OpenGL natif (mode auto, aucune composition)"
                    : "rendu OpenGL composé vers Vulkan"));
            return;
        }
        LOG.warn("XalVulkan + Iris : shaderpack '" + pack + "' rendu sur le chemin OpenGL interne, puis composé "
                + "vers Vulkan (coût de readback par image). Choisissez OpenGL dans le launcher pour un rendu direct.");
    }

    @Override
    public void disable() {
        active = false;
    }

    public boolean active() {
        return active;
    }
}
