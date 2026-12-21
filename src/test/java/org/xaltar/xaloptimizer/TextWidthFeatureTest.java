package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.feature.TextWidthFeature;

class TextWidthFeatureTest {
    private XalConfig config(Path dir, int capacity) {
        XalConfig config = new XalConfig(dir.resolve("config.json"), 1)
                .defineBoolean("textWidthCache", true, "")
                .defineInt("textWidthCacheSize", 4096, 256, 65536, "");
        config.set("textWidthCacheSize", capacity);
        return config;
    }

    @Test
    void enableCreatesCacheAndDisableClears(@TempDir Path dir) {
        TextWidthFeature feature = new TextWidthFeature(config(dir, 1024), new MetricsRegistry());
        assertFalse(feature.active());
        assertNull(feature.cache());
        feature.enable();
        assertTrue(feature.active());
        assertNotNull(feature.cache());
        feature.cache().put("hello", 25);
        feature.invalidate();
        assertNull(feature.cache().get("hello"));
        feature.disable();
        assertFalse(feature.active());
        assertNull(feature.cache());
    }

    @Test
    void recordsHits(@TempDir Path dir) {
        MetricsRegistry metrics = new MetricsRegistry();
        TextWidthFeature feature = new TextWidthFeature(config(dir, 1024), metrics);
        feature.enable();
        feature.recordHit();
        feature.recordHit();
        feature.recordHit();
        assertEquals(3, metrics.feature("textWidthCache").calls());
    }
}
