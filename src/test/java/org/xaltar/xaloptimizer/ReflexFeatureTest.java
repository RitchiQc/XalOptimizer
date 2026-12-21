package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.feature.ReflexFeature;

class ReflexFeatureTest {
    @Test
    void togglesAndRecordsCalls(@TempDir Path dir) {
        XalConfig config = new XalConfig(dir.resolve("config.json"), 1)
                .defineBoolean("reflex", true, "");
        MetricsRegistry metrics = new MetricsRegistry();
        ReflexFeature feature = new ReflexFeature(config, metrics);
        assertEquals("reflex", feature.key());
        assertFalse(feature.active());
        feature.enable();
        assertTrue(feature.active());
        feature.recordCall();
        assertEquals(1, metrics.feature("reflex").calls());
        feature.disable();
        assertFalse(feature.active());
    }
}
