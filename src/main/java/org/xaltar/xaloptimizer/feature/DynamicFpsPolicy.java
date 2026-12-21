package org.xaltar.xaloptimizer.feature;

/** Pure decision logic for the dynamic framerate feature, without any Minecraft types. */
public final class DynamicFpsPolicy {
    /** User settings for the feature. */
    public record Settings(int unfocusedFps, int idleFps, int idleSeconds) {
        public Settings {
            if (unfocusedFps < 1) {
                throw new IllegalArgumentException("unfocusedFps must be at least 1");
            }
            if (idleFps < 1) {
                throw new IllegalArgumentException("idleFps must be at least 1");
            }
            if (idleSeconds < 0) {
                throw new IllegalArgumentException("idleSeconds must not be negative");
            }
        }
    }

    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private final Settings settings;
    private long lastFocusedNanos;

    public DynamicFpsPolicy(Settings settings, long startNanos) {
        if (settings == null) {
            throw new IllegalArgumentException("settings must not be null");
        }
        this.settings = settings;
        this.lastFocusedNanos = startNanos;
    }

    /**
     * Returns the framerate limit to apply for the current state.
     *
     * <p>While focused the user limit is kept and the idle timer resets. While unfocused, the
     * unfocused limit applies until the idle timeout elapses, then the idle limit applies.</p>
     */
    public int desiredLimit(boolean windowFocused, int userLimit, long nowNanos) {
        if (windowFocused) {
            lastFocusedNanos = nowNanos;
            return userLimit;
        }
        if (settings.idleSeconds() > 0
                && nowNanos - lastFocusedNanos >= settings.idleSeconds() * NANOS_PER_SECOND) {
            return settings.idleFps();
        }
        return settings.unfocusedFps();
    }

    public Settings settings() {
        return settings;
    }
}
