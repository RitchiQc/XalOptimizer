package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.F3EntryCache;

class F3EntryCacheTest {
    private static final long MILLI = 1_000_000L;
    private static final Object A = new Object();
    private static final Object B = new Object();

    @Test
    void firstCycleIsStaleAndRecordsEntries() {
        F3EntryCache<String> cache = new F3EntryCache<>();
        assertFalse(cache.isFreshCycle(0, 250 * MILLI, 1));
        cache.put(A, "a");
        assertTrue(cache.isFreshCycle(10 * MILLI, 250 * MILLI, 1));
        assertEquals("a", cache.get(A));
    }

    @Test
    void entriesAreKeyedByIdentity() {
        F3EntryCache<String> cache = new F3EntryCache<>();
        cache.isFreshCycle(0, 250 * MILLI, 1);
        cache.put(A, "a");
        cache.put(B, "b");
        assertEquals("a", cache.get(A));
        assertEquals("b", cache.get(B));
        assertEquals(2, cache.size());
        assertNull(cache.get(new Object()));
    }

    @Test
    void staleIntervalStartsNewCycle() {
        F3EntryCache<String> cache = new F3EntryCache<>();
        cache.isFreshCycle(0, 250 * MILLI, 1);
        cache.put(A, "a");
        assertTrue(cache.isFreshCycle(100 * MILLI, 250 * MILLI, 1));
        assertFalse(cache.isFreshCycle(300 * MILLI, 250 * MILLI, 1));
        assertNull(cache.get(A));
        assertEquals(0, cache.size());
    }

    @Test
    void versionChangeStartsNewCycle() {
        F3EntryCache<String> cache = new F3EntryCache<>();
        cache.isFreshCycle(0, 250 * MILLI, 1);
        cache.put(A, "a");
        assertFalse(cache.isFreshCycle(10 * MILLI, 250 * MILLI, 2));
        assertNull(cache.get(A));
    }

    @Test
    void invalidateClearsState() {
        F3EntryCache<String> cache = new F3EntryCache<>();
        cache.isFreshCycle(0, 250 * MILLI, 1);
        cache.put(A, "a");
        cache.invalidate();
        assertNull(cache.get(A));
        assertEquals(0, cache.size());
        assertFalse(cache.isFreshCycle(10 * MILLI, 250 * MILLI, 1));
    }
}
