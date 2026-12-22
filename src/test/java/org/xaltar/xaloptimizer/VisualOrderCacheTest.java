package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.VisualOrderCache;

class VisualOrderCacheTest {
    @Test
    void storesAndReturnsSequencesByContent() {
        VisualOrderCache cache = new VisualOrderCache(4);
        Object sequence = new Object();
        cache.put("hello", sequence);
        assertEquals(sequence, cache.get(new String("hello")));
        assertNull(cache.get("missing"));
        assertNull(cache.get(null));
    }

    @Test
    void evictsOldestEntryWhenFull() {
        VisualOrderCache cache = new VisualOrderCache(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        assertEquals(2, cache.size());
        assertNull(cache.get("a"));
        assertEquals(2, cache.get("b"));
        assertEquals(3, cache.get("c"));
    }

    @Test
    void clearEmptiesCache() {
        VisualOrderCache cache = new VisualOrderCache(4);
        cache.put("a", 1);
        cache.clear();
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));
    }
}
