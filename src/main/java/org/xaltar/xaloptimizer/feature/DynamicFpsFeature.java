package org.xaltar.xaloptimizer.feature;

import net.minecraft.client.Minecraft;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.metrics.MetricsRegistry;

/**
 * Lowers the framerate limit while the game window is unfocused, then again after an idle timeout.
 * The user's original limit is restored when the game is focused again or when the feature is
 * disabled.
 */
public final class DynamicFpsFeature implements Feature {
    public static final String KEY = "dynamicFps";

    private final XalConfig config;
    private final MetricsRegistry metrics;
    private DynamicFpsPolicy policy;
    private boolean active;
    private int userLimit = -1;
    private int appliedLimit = -1;

    public DynamicFpsFeature(XalConfig config, MetricsRegistry metrics) {
        this.config = config;
        this.metrics = metrics;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Lower the framerate limit while the window is unfocused";
    }

    @Override
    public void enable() {
        active = true;
        resetState();
    }

    @Override
    public void disable() {
        active = false;
        restore();
        resetState();
    }

    /** Called at the end of every client tick. */
    public void onClientTick(Minecraft client) {
        if (!active || client == null) {
            return;
        }
        long now = System.nanoTime();
        if (policy == null) {
            userLimit = client.options.framerateLimit().get();
            appliedLimit = userLimit;
            policy = new DynamicFpsPolicy(
                    new DynamicFpsPolicy.Settings(
                            config.getInt("unfocusedFps"),
                            config.getInt("idleFps"),
                            config.getInt("idleSeconds")),
                    now);
            metrics.recordCall(KEY);
        }
        int desired = policy.desiredLimit(client.isWindowActive(), userLimit, now);
        if (desired != appliedLimit) {
            client.getFramerateLimitTracker().setFramerateLimit(desired);
            appliedLimit = desired;
            metrics.recordCall(KEY);
        }
    }

    private void restore() {
        if (appliedLimit == -1 || userLimit == -1 || appliedLimit == userLimit) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client != null) {
            client.getFramerateLimitTracker().setFramerateLimit(userLimit);
            metrics.recordCall(KEY);
        }
    }

    private void resetState() {
        policy = null;
        userLimit = -1;
        appliedLimit = -1;
    }
}
