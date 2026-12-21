package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.DynamicFpsPolicy;

class DynamicFpsPolicyTest {
    private static final long SECOND = 1_000_000_000L;

    @Test
    void focusedWindowUsesUserLimit() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 30), 0);
        assertEquals(120, policy.desiredLimit(true, 120, false, 5 * SECOND));
    }

    @Test
    void batteryCapsFocusedFramerate() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 30), 0);
        assertEquals(30, policy.desiredLimit(true, 120, true, 5 * SECOND));
        assertEquals(20, policy.desiredLimit(true, 20, true, 6 * SECOND));
        DynamicFpsPolicy unlimited = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 0), 0);
        assertEquals(120, unlimited.desiredLimit(true, 120, true, 5 * SECOND));
    }

    @Test
    void unfocusedWindowUsesUnfocusedLimit() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 30), 0);
        assertEquals(30, policy.desiredLimit(false, 120, false, 10 * SECOND));
        assertEquals(30, policy.desiredLimit(false, 120, true, 10 * SECOND));
    }

    @Test
    void idleTimeoutUsesIdleLimit() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 30), 0);
        assertEquals(30, policy.desiredLimit(false, 120, false, 299 * SECOND));
        assertEquals(15, policy.desiredLimit(false, 120, false, 300 * SECOND));
    }

    @Test
    void zeroIdleSecondsDisablesIdleLimit() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 0, 30), 0);
        assertEquals(30, policy.desiredLimit(false, 120, false, 10_000 * SECOND));
    }

    @Test
    void focusResetsIdleTimer() {
        DynamicFpsPolicy policy = new DynamicFpsPolicy(new DynamicFpsPolicy.Settings(30, 15, 300, 30), 0);
        assertEquals(15, policy.desiredLimit(false, 120, false, 301 * SECOND));
        assertEquals(120, policy.desiredLimit(true, 120, false, 302 * SECOND));
        assertEquals(30, policy.desiredLimit(false, 120, false, 400 * SECOND));
    }

    @Test
    void settingsValidateBounds() {
        assertThrows(IllegalArgumentException.class, () -> new DynamicFpsPolicy.Settings(0, 15, 300, 30));
        assertThrows(IllegalArgumentException.class, () -> new DynamicFpsPolicy.Settings(30, 0, 300, 30));
        assertThrows(IllegalArgumentException.class, () -> new DynamicFpsPolicy.Settings(30, 15, -1, 30));
        assertThrows(IllegalArgumentException.class, () -> new DynamicFpsPolicy.Settings(30, 15, 300, -1));
    }
}
