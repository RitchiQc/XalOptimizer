package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.mixin.MixinGatePolicy;

class MixinGatePolicyTest {
    @Test
    void derivesTheFamilyFromTheMixinPackage() {
        assertEquals(
                "particleLight",
                MixinGatePolicy.familyOf(
                        "org.xaltar.xaloptimizer.mixin.particleLight.ParticleLightMixin"));
        assertNull(MixinGatePolicy.familyOf("org.xaltar.xaloptimizer.mixin.FontMixin"));
        assertNull(MixinGatePolicy.familyOf("com.example.OtherMixin"));
        assertNull(MixinGatePolicy.familyOf(null));
    }

    @Test
    void appliesUnlessMasterOrFamilyIsDisabled() {
        assertTrue(MixinGatePolicy.allows("particleLight", Map.of()));
        assertTrue(MixinGatePolicy.allows("particleLight", Map.of("enabled", true, "particleLight", true)));
        assertFalse(MixinGatePolicy.allows("particleLight", Map.of("particleLight", false)));
        assertFalse(MixinGatePolicy.allows("particleLight", Map.of("enabled", false, "particleLight", true)));
        // Une autre famille désactivée ne touche pas celle-ci.
        assertTrue(MixinGatePolicy.allows("particleLight", Map.of("guiItems", false)));
    }

    @Test
    void allowsEverythingWithoutFamilyOrConfig() {
        assertTrue(MixinGatePolicy.allows(null, Map.of()));
        assertTrue(MixinGatePolicy.allows(null, Map.of("f3Cache", false)));
        assertFalse(MixinGatePolicy.allows(null, Map.of("enabled", false)));
        assertTrue(MixinGatePolicy.allows("particleLight", null));
    }
}
