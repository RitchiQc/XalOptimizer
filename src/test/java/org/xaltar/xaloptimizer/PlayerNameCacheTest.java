package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.PlayerNameCache;

class PlayerNameCacheTest {
    @Test
    void hitsOnlyForSameEntityAndProfileName() {
        PlayerNameCache cache = new PlayerNameCache(64);
        Object component = new Object();
        cache.put(7, "Steve", component);
        assertEquals(component, cache.get(7, "Steve"));
        assertEquals(component, cache.get(7, new String("Steve")));
        assertNull(cache.get(7, "Alex"));
        assertNull(cache.get(8, "Steve"));
    }

    @Test
    void ignoresNullsAndClears() {
        PlayerNameCache cache = new PlayerNameCache(16);
        cache.put(1, null, new Object());
        cache.put(1, "Steve", null);
        assertNull(cache.get(1, "Steve"));
        cache.put(1, "Steve", new Object());
        cache.clear();
        assertNull(cache.get(1, "Steve"));
    }
}
