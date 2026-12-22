package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.DistanceCull;

class DistanceCullTest {
    @Test
    void matchesBlockCentreDistance() {
        // Bloc en (0,0,0) : centre (0.5, 0.5, 0.5) ; caméra à l'origine, portée 64.
        assertTrue(DistanceCull.closerThan(0.5, 0.5, 0.5, 0.0, 0.0, 0.0, 64.0));
        assertTrue(DistanceCull.closerThan(0.5, 0.5, 0.5, 0.0, 0.0, 0.0, 1.0));
        assertFalse(DistanceCull.closerThan(0.5, 0.5, 0.5, 10.0, 0.0, 0.0, 1.0));
        // Limite stricte : distance au carré == portée² => faux.
        assertFalse(DistanceCull.closerThan(0.5, 0.5, 0.5, 0.0, 0.0, 0.0, Math.sqrt(0.75)));
    }
}
