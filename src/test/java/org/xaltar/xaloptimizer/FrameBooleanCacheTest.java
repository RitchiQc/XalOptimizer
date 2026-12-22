package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.FrameBooleanCache;

class FrameBooleanCacheTest {
    @Test
    void returnsUnknownForMissingOrStaleEntries() {
        FrameBooleanCache cache = new FrameBooleanCache(64);
        assertEquals(-1, cache.get(7L, 100L));
        cache.put(7L, 100L, true);
        assertEquals(1, cache.get(7L, 100L));
        // Nouvelle frame : l'entrée précédente est ignorée.
        assertEquals(-1, cache.get(7L, 101L));
    }

    @Test
    void storesBothBooleanValues() {
        FrameBooleanCache cache = new FrameBooleanCache(64);
        cache.put(1L, 5L, false);
        cache.put(2L, 5L, true);
        assertEquals(0, cache.get(1L, 5L));
        assertEquals(1, cache.get(2L, 5L));
    }
}
