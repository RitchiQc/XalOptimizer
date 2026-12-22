package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.AirSweep;

class AirSweepTest {
    @Test
    void boundsFollowMovementDirection() {
        // AABB [0.2, 0.8] sans déplacement : un seul bloc.
        assertEquals(0, AirSweep.minBound(0.2, 0.0));
        assertEquals(0, AirSweep.maxBound(0.8, 0.0));
        // Déplacement négatif : la borne min recule, la max ne bouge pas.
        assertEquals(-1, AirSweep.minBound(0.2, -0.5));
        assertEquals(0, AirSweep.maxBound(0.8, -0.5));
        // Déplacement positif : la borne max avance.
        assertEquals(0, AirSweep.minBound(0.2, 0.5));
        assertEquals(1, AirSweep.maxBound(0.8, 0.5));
        // Valeurs négatives (arrondi vers le bas).
        assertEquals(-2, AirSweep.minBound(-1.2, 0.0));
        assertEquals(-1, AirSweep.maxBound(-0.2, 0.0));
    }

    @Test
    void volumeCountsInclusiveBlocks() {
        assertEquals(1, AirSweep.volume(0, 0, 0, 0, 0, 0));
        assertEquals(8, AirSweep.volume(0, 0, 0, 1, 1, 1));
        assertEquals(27, AirSweep.volume(-1, -1, -1, 1, 1, 1));
        assertEquals(0, AirSweep.volume(1, 0, 0, 0, 0, 0));
    }
}
