package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.metrics.MetricsRegistry;
import org.xaltar.xaloptimizer.feature.AntiLagFeature;

class AntiLagFeatureTest {
    @Test
    void togglesAndRecordsCalls(@TempDir Path dir) {
        XalConfig config = new XalConfig(dir.resolve("config.json"), 1)
                .defineBoolean("antilag2", true, "");
        MetricsRegistry metrics = new MetricsRegistry();
        AntiLagFeature feature = new AntiLagFeature(config, metrics);
        assertEquals("antilag2", feature.key());
        assertFalse(feature.active());
        feature.enable();
        assertTrue(feature.active());
        feature.recordCall();
        feature.recordCall();
        assertEquals(2, metrics.feature("antilag2").calls());
        feature.disable();
        assertFalse(feature.active());
    }
}
