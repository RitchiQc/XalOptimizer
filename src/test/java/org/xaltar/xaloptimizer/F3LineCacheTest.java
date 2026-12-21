package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.F3LineCache;

class F3LineCacheTest {
    private static final long MILLI = 1_000_000L;

    @Test
    void requiresBothSidesBeforeBecomingValid() {
        F3LineCache cache = new F3LineCache();
        cache.beginRefresh(100 * MILLI, 7);
        cache.capture(F3LineCache.Side.PRIMARY, List.of("left"));
        assertFalse(cache.isValid(110 * MILLI, 250 * MILLI, 7));
        cache.capture(F3LineCache.Side.SECONDARY, List.of("right"));
        assertTrue(cache.isValid(110 * MILLI, 250 * MILLI, 7));
    }

    @Test
    void expiresAfterInterval() {
        F3LineCache cache = new F3LineCache();
        cache.beginRefresh(100 * MILLI, 1);
        cache.capture(F3LineCache.Side.PRIMARY, List.of("left"));
        cache.capture(F3LineCache.Side.SECONDARY, List.of("right"));
        assertTrue(cache.isValid(100 * MILLI, 250 * MILLI, 1));
        assertTrue(cache.isValid(349 * MILLI, 250 * MILLI, 1));
        assertFalse(cache.isValid(350 * MILLI, 250 * MILLI, 1));
    }

    @Test
    void invalidatesOnVersionChange() {
        F3LineCache cache = new F3LineCache();
        cache.beginRefresh(0, 3);
        cache.capture(F3LineCache.Side.PRIMARY, List.of("left"));
        cache.capture(F3LineCache.Side.SECONDARY, List.of("right"));
        assertTrue(cache.isValid(10, 250 * MILLI, 3));
        assertFalse(cache.isValid(10, 250 * MILLI, 4));
    }

    @Test
    void capturesImmutableCopies() {
        F3LineCache cache = new F3LineCache();
        java.util.ArrayList<String> lines = new java.util.ArrayList<>(List.of("a"));
        cache.beginRefresh(0, 1);
        cache.capture(F3LineCache.Side.PRIMARY, lines);
        lines.add("b");
        cache.capture(F3LineCache.Side.SECONDARY, List.of());
        assertTrue(cache.get(F3LineCache.Side.PRIMARY).equals(List.of("a")));
        assertTrue(cache.get(F3LineCache.Side.SECONDARY).isEmpty());
    }

    @Test
    void beginRefreshAndInvalidateDropOldLines() {
        F3LineCache cache = new F3LineCache();
        cache.beginRefresh(0, 1);
        cache.capture(F3LineCache.Side.PRIMARY, List.of("left"));
        cache.capture(F3LineCache.Side.SECONDARY, List.of("right"));
        cache.beginRefresh(1, 1);
        assertTrue(cache.get(F3LineCache.Side.PRIMARY).isEmpty());
        assertFalse(cache.isValid(2, 250 * MILLI, 1));
        cache.capture(F3LineCache.Side.PRIMARY, List.of("left"));
        cache.capture(F3LineCache.Side.SECONDARY, List.of("right"));
        cache.invalidate();
        assertFalse(cache.isValid(3, 250 * MILLI, 1));
        assertTrue(cache.get(F3LineCache.Side.PRIMARY).isEmpty());
    }
}
