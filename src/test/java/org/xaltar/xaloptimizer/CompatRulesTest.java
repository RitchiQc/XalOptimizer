package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.xaltar.xallib.compat.CompatDecision;
import org.xaltar.xallib.compat.CompatResolver;
import org.xaltar.xallib.compat.GraphicsMode;
import org.xaltar.xallib.compat.InstalledMod;
import org.xaltar.xallib.compat.ModClass;
import org.xaltar.xaloptimizer.compat.CompatRules;

class CompatRulesTest {
    private CompatResolver resolver() {
        return new CompatResolver(CompatRules.modRules(), CompatRules.conflictRules());
    }

    @Test
    void classifiesVulkanReadyMods() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO,
                "26.4.1",
                false,
                List.of(new InstalledMod("sodium", "0.9.4"), new InstalledMod("iris", "1.12.3")));
        assertTrue(decision.isVulkan());
        assertTrue(decision.classifiedMods().stream()
                .allMatch(mod -> mod.modClass() == ModClass.VULKAN_READY));
    }

    @Test
    void disablesDynamicFpsWhenDynamicFpsModIsInstalled() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO, "26.4.1", false, List.of(new InstalledMod("dynamic_fps", "3.0.0")));
        assertTrue(decision.disabledFeatures().contains("dynamicFps"));
        assertTrue(decision.warnings().stream().anyMatch(warning -> warning.contains("Dynamic FPS")));
    }

    @Test
    void disablesQuickPackLoadWhenQuickPackModIsInstalled() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO, "26.4.1", false, List.of(new InstalledMod("quick-pack", "1.0.0")));
        assertTrue(decision.disabledFeatures().contains("quickPackLoad"));
    }

    @Test
    void voxyForcesOpenGl() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO, "26.4.1", false, List.of(new InstalledMod("voxy", "0.2.20")));
        assertTrue(decision.isOpenGl());
        assertTrue(decision.reasons().stream().anyMatch(reason -> reason.contains("Voxy")));
    }

    @Test
    void xalVulkanKeepsVulkanWithSodiumAndIris() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO,
                "1.21.11",
                true,
                List.of(
                        new InstalledMod("xalvulkan", "0.11.1+1.21.11"),
                        new InstalledMod("sodium", "0.8.15+mc1.21.11"),
                        new InstalledMod("iris", "1.10.8+mc1.21.11")));
        assertTrue(decision.isVulkan());
        assertTrue(decision.classifiedMods().stream()
                .anyMatch(mod -> mod.modClass() == ModClass.VULKAN_READY
                        && mod.displayName().equals("XalVulkan")));
    }

    @Test
    void warnsAboutCompetingOptimisationMods() {
        CompatDecision decision = resolver().resolve(
                GraphicsMode.AUTO,
                "26.4.1",
                false,
                List.of(new InstalledMod("polydium", "1.4.48"), new InstalledMod("polyreflex", "0.2.4")));
        assertTrue(decision.warnings().stream().anyMatch(warning -> warning.contains("Polydium")));
        assertTrue(decision.warnings().stream().anyMatch(warning -> warning.contains("PolyReflex")));
        assertTrue(decision.disabledFeatures().contains("antilag2"));
        assertTrue(decision.disabledFeatures().contains("reflex"));
    }
}
