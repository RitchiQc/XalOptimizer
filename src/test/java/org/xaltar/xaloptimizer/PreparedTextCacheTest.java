package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.PreparedTextCache;

class PreparedTextCacheTest {
    @Test
    void hitsOnlyForSameOwnerKeyPositionAndFlags() {
        PreparedTextCache<Object> cache = new PreparedTextCache<>(64, false);
        Object owner = new Object();
        Object value = new Object();
        cache.put(owner, "hello", 1L, 2L, 0, value);
        assertEquals(value, cache.get(owner, "hello", 1L, 2L, 0));
        assertNull(cache.get(owner, "hello", 9L, 2L, 0));
        assertNull(cache.get(owner, "hello", 1L, 9L, 0));
        assertNull(cache.get(owner, "hello", 1L, 2L, 1));
        assertNull(cache.get(new Object(), "hello", 1L, 2L, 0));
        assertNull(cache.get(owner, "other", 1L, 2L, 0));
    }

    @Test
    void identityKeysRequireSameInstance() {
        PreparedTextCache<Object> cache = new PreparedTextCache<>(64, true);
        Object owner = new Object();
        Object key = new Object();
        Object value = new Object();
        cache.put(owner, key, 0L, 0L, 0, value);
        assertEquals(value, cache.get(owner, key, 0L, 0L, 0));
        assertNull(cache.get(owner, new Object(), 0L, 0L, 0));
    }

    @Test
    void tracksSizeAndClears() {
        PreparedTextCache<Object> cache = new PreparedTextCache<>(64, false);
        Object owner = new Object();
        Object[] values = new Object[4];
        for (int i = 0; i < values.length; i++) {
            values[i] = new Object();
            cache.put(owner, "k" + i, i, 0L, 0, values[i]);
        }
        int stored = 0;
        for (int i = 0; i < values.length; i++) {
            if (cache.get(owner, "k" + i, i, 0L, 0) == values[i]) {
                stored++;
            }
        }
        assertTrue(stored > 0);
        assertEquals(stored, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
        assertNull(cache.get(owner, "k0", 0L, 0L, 0));
    }
}
