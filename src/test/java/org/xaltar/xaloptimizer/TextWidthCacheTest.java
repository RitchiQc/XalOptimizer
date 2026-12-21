package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.TextWidthCache;

class TextWidthCacheTest {
    @Test
    void storesAndReturnsWidths() {
        TextWidthCache cache = new TextWidthCache(4);
        assertNull(cache.get("hello"));
        cache.put("hello", 25);
        assertEquals(25, cache.get("hello"));
        assertEquals(1, cache.size());
    }

    @Test
    void evictsLeastRecentlyUsedEntry() {
        TextWidthCache cache = new TextWidthCache(2);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(1, cache.get("a"));
        cache.put("c", 3);
        assertNull(cache.get("b"));
        assertEquals(1, cache.get("a"));
        assertEquals(3, cache.get("c"));
        assertEquals(2, cache.size());
    }

    @Test
    void updatesExistingEntriesWithoutEviction() {
        TextWidthCache cache = new TextWidthCache(1);
        cache.put("a", 1);
        cache.put("a", 2);
        assertEquals(2, cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    void invalidateClearsEntriesAndRejectsInvalidCapacity() {
        TextWidthCache cache = new TextWidthCache(4);
        cache.put("a", 10);
        cache.put(null, 5);
        assertNull(cache.get(null));
        assertEquals(1, cache.size());
        cache.invalidate();
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());
        assertThrows(IllegalArgumentException.class, () -> new TextWidthCache(0));
    }
}
