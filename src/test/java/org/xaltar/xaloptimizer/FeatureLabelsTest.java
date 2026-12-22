package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.ui.FeatureLabels;

class FeatureLabelsTest {
    @Test
    void labelsAreReadableForKnownKeys() {
        assertEquals("Cache de l'écran F3", FeatureLabels.label("f3Cache"));
        assertEquals("AMD Anti-Lag 2", FeatureLabels.label("antilag2"));
        assertEquals("inconnu", FeatureLabels.label("inconnu"));
    }

    @Test
    void numericValuesAreFormatted() {
        assertEquals("30 FPS", FeatureLabels.valueLabel("unfocusedFps", 30));
        assertEquals("Désactivé", FeatureLabels.valueLabel("batteryFps", 0));
        assertEquals("60 FPS", FeatureLabels.valueLabel("batteryFps", 60));
        assertEquals("Désactivé", FeatureLabels.valueLabel("idleSeconds", 0));
        assertEquals("5 min", FeatureLabels.valueLabel("idleSeconds", 300));
        assertEquals("45 s", FeatureLabels.valueLabel("idleSeconds", 45));
        assertEquals("250 ms", FeatureLabels.valueLabel("f3CacheMs", 250));
        assertEquals("42", FeatureLabels.valueLabel("autre", 42));
    }

    @Test
    void closestPicksNearestLevel() {
        Integer[] values = {5, 10, 15, 20, 30, 45, 60, 90, 120};
        assertEquals(30, FeatureLabels.closest(values, 30));
        assertEquals(30, FeatureLabels.closest(values, 28));
        assertEquals(5, FeatureLabels.closest(values, 1));
        assertEquals(120, FeatureLabels.closest(values, 1000));
    }

    @Test
    void statusLineCountsActiveFeatures() {
        assertEquals("4 / 6 fonctionnalités actives", FeatureLabels.statusLine(4, 6));
    }
}
