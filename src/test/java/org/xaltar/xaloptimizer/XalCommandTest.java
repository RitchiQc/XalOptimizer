package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xaltar.xallib.config.XalConfig;
import org.xaltar.xallib.feature.Feature;
import org.xaltar.xallib.feature.FeatureRegistry;
import org.xaltar.xaloptimizer.command.XalCommand;

class XalCommandTest {
    private static final class ToggleFeature implements Feature {
        private final String key;
        private boolean enabled;

        ToggleFeature(String key) {
            this.key = key;
        }

        @Override
        public String key() {
            return key;
        }

        @Override
        public void enable() {
            enabled = true;
        }

        @Override
        public void disable() {
            enabled = false;
        }
    }

    private XalConfig config(Path dir) {
        return new XalConfig(dir.resolve("config.json"), 1)
                .defineBoolean("f3Cache", true, "")
                .defineBoolean("dynamicFps", false, "");
    }

    private FeatureRegistry registry() {
        FeatureRegistry registry = new FeatureRegistry();
        registry.register(new ToggleFeature("f3Cache"));
        registry.register(new ToggleFeature("dynamicFps"));
        registry.start(List.of("f3Cache"));
        return registry;
    }

    @Test
    void matchesOnlyTheXalCommand() {
        assertTrue(XalCommand.matches("xaloptimizer"));
        assertTrue(XalCommand.matches("xaloptimizer toggle f3Cache"));
        assertTrue(XalCommand.matches("  xaloptimizer  "));
        assertFalse(XalCommand.matches("xaloptimizerx"));
        assertFalse(XalCommand.matches("say xaloptimizer"));
        assertFalse(XalCommand.matches(null));
    }

    @Test
    void listsFeatureStates(@TempDir Path dir) {
        List<String> messages = new ArrayList<>();
        XalCommand.execute("xaloptimizer", config(dir), registry(), messages::add, null);
        assertEquals(List.of("XalOptimizer: f3Cache=ON, dynamicFps=OFF"), messages);
    }

    @Test
    void togglesFeatureLive(@TempDir Path dir) {
        XalConfig config = config(dir);
        FeatureRegistry registry = registry();
        List<String> messages = new ArrayList<>();
        XalCommand.execute("xaloptimizer toggle f3cache", config, registry, messages::add, null);
        assertFalse(config.getBoolean("f3Cache"));
        assertFalse(registry.isEnabled("f3Cache"));
        assertEquals(List.of("f3Cache -> OFF"), messages);

        messages.clear();
        XalCommand.execute("xaloptimizer on dynamicFps", config, registry, messages::add, null);
        assertTrue(config.getBoolean("dynamicFps"));
        assertTrue(registry.isEnabled("dynamicFps"));
        assertEquals(List.of("dynamicFps -> ON"), messages);

        messages.clear();
        XalCommand.execute("xaloptimizer off dynamicFps", config, registry, messages::add, null);
        assertTrue(registry.state("dynamicFps") != null);
        assertFalse(registry.isEnabled("dynamicFps"));
    }

    @Test
    void reportsAlreadySetAndUnknownFeatures(@TempDir Path dir) {
        List<String> messages = new ArrayList<>();
        XalCommand.execute("xaloptimizer on f3Cache", config(dir), registry(), messages::add, null);
        assertEquals(List.of("f3Cache is already ON"), messages);

        messages.clear();
        XalCommand.execute("xaloptimizer toggle ghost", config(dir), registry(), messages::add, null);
        assertEquals(List.of("Unknown feature: ghost"), messages);

        messages.clear();
        XalCommand.execute("xaloptimizer toggle", config(dir), registry(), messages::add, null);
        assertEquals(List.of("Usage: /xaloptimizer toggle <feature>"), messages);

        messages.clear();
        XalCommand.execute("xaloptimizer what", config(dir), registry(), messages::add, null);
        assertEquals(List.of("Usage: /xaloptimizer <list|open|toggle|on|off> [feature]"), messages);
    }

    @Test
    void opensScreen(@TempDir Path dir) {
        AtomicBoolean opened = new AtomicBoolean();
        XalCommand.execute("xaloptimizer open", config(dir), registry(), message -> {
        }, () -> opened.set(true));
        assertTrue(opened.get());
    }
}
