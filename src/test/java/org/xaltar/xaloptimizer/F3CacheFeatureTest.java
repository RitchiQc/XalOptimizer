package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.feature.F3CacheFeature;

class F3CacheFeatureTest {
    private XalConfig config(Path dir) {
        return new XalConfig(dir.resolve("config.json"), 1)
                .defineBoolean("f3Cache", true, "Cache the F3 debug screen")
                .defineInt("f3CacheMs", 250, 50, 2000, "F3 refresh interval");
    }

    @Test
    void togglesActiveState(@TempDir Path dir) {
        F3CacheFeature feature = new F3CacheFeature(config(dir), new MetricsRegistry());
        assertFalse(feature.active());
        feature.enable();
        assertTrue(feature.active());
        feature.disable();
        assertFalse(feature.active());
        assertEquals("f3Cache", feature.key());
    }

    @Test
    void readsRefreshInterval(@TempDir Path dir) {
        XalConfig config = config(dir);
        F3CacheFeature feature = new F3CacheFeature(config, new MetricsRegistry());
        assertEquals(250_000_000L, feature.intervalNanos());
        config.set("f3CacheMs", 500);
        assertEquals(500_000_000L, feature.intervalNanos());
    }

    @Test
    void recordsCacheHits(@TempDir Path dir) {
        MetricsRegistry metrics = new MetricsRegistry();
        F3CacheFeature feature = new F3CacheFeature(config(dir), metrics);
        feature.recordCacheHit();
        feature.recordCacheHit();
        assertEquals(2, metrics.feature("f3Cache").calls());
    }
}
