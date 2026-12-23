package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.compat.XalVulkanBridge;

class XalVulkanBridgeTest {
    @Test
    void disabled_shaders_ignore_the_selected_pack() {
        assertEquals(
                "",
                XalVulkanBridge.activeShaderPack(List.of(
                        "shaderpack=ComplementaryReimagined_r5.10_PhotonSky.zip",
                        "enableShaders=false")));
    }

    @Test
    void enabled_shaders_with_a_pack_are_active() {
        assertEquals(
                "ComplementaryReimagined_r5.10_PhotonSky.zip",
                XalVulkanBridge.activeShaderPack(List.of(
                        "shaderpack=ComplementaryReimagined_r5.10_PhotonSky.zip",
                        "enableShaders=true")));
    }

    @Test
    void off_or_empty_pack_is_never_active() {
        assertEquals("", XalVulkanBridge.activeShaderPack(List.of("shaderpack=(off)", "enableShaders=true")));
        assertEquals("", XalVulkanBridge.activeShaderPack(List.of("shaderpack=off", "enableShaders=true")));
        assertEquals("", XalVulkanBridge.activeShaderPack(List.of("shaderpack=", "enableShaders=true")));
        assertEquals("", XalVulkanBridge.activeShaderPack(List.of("enableShaders=true")));
    }

    @Test
    void missing_enable_key_keeps_the_historical_behaviour() {
        assertEquals("BSL_v10.zip", XalVulkanBridge.activeShaderPack(List.of("shaderpack=BSL_v10.zip")));
        assertEquals("", XalVulkanBridge.activeShaderPack(List.of("shaderpack=(off)")));
    }

    @Test
    void compose_auto_flag_detection() {
        assertTrue(XalVulkanBridge.composeAuto("auto"));
        assertTrue(XalVulkanBridge.composeAuto(" AUTO "));
        assertFalse(XalVulkanBridge.composeAuto("true"));
        assertFalse(XalVulkanBridge.composeAuto(null));
    }

    @Test
    void keys_are_case_insensitive() {
        assertEquals(
                "BSL_v10.zip",
                XalVulkanBridge.activeShaderPack(List.of("ShaderPack=BSL_v10.zip", "enableshaders=TRUE")));
    }
}
