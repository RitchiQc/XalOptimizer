package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.IdentityIntCache;

class IdentityIntCacheTest {
    @Test
    void hitsOnlyForSameOwnerAndInstance() {
        IdentityIntCache cache = new IdentityIntCache(64);
        Object owner = new Object();
        Object key = new Object();
        assertEquals(-1, cache.get(owner, key));
        cache.put(owner, key, 42);
        assertEquals(42, cache.get(owner, key));
        assertEquals(-1, cache.get(owner, new Object()));
        assertEquals(-1, cache.get(new Object(), key));
    }

    @Test
    void ignoresNegativeValuesAndClears() {
        IdentityIntCache cache = new IdentityIntCache(16);
        Object owner = new Object();
        Object key = new Object();
        cache.put(owner, key, -3);
        assertEquals(0, cache.size());
        cache.put(owner, key, 7);
        assertEquals(7, cache.get(owner, key));
        assertEquals(1, cache.size());
        cache.clear();
        assertEquals(0, cache.size());
        assertEquals(-1, cache.get(owner, key));
    }
}
