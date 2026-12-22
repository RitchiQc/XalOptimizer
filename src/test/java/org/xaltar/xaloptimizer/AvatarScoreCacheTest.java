package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.AvatarScoreCache;

class AvatarScoreCacheTest {
    @Test
    void hitsOnlyWhenObjectiveScoreFormatAndNameMatch() {
        AvatarScoreCache cache = new AvatarScoreCache(64);
        Object objective = new Object();
        Object format = new Object();
        Object displayName = new Object();
        Object component = new Object();
        cache.put(12, objective, 5, format, displayName, component);
        assertEquals(component, cache.get(12, objective, 5, format, displayName));
        assertNull(cache.get(12, objective, 6, format, displayName));
        assertNull(cache.get(12, new Object(), 5, format, displayName));
        assertNull(cache.get(12, objective, 5, new Object(), displayName));
        assertNull(cache.get(12, objective, 5, format, new Object()));
        assertNull(cache.get(13, objective, 5, format, displayName));
    }

    @Test
    void ignoresNullsAndClears() {
        AvatarScoreCache cache = new AvatarScoreCache(16);
        Object objective = new Object();
        Object format = new Object();
        Object displayName = new Object();
        cache.put(1, objective, 3, format, displayName, null);
        assertNull(cache.get(1, objective, 3, format, displayName));
        cache.put(1, objective, 3, format, displayName, new Object());
        cache.clear();
        assertNull(cache.get(1, objective, 3, format, displayName));
    }
}
