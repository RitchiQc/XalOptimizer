package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.ChartBarMerger;

class ChartBarMergerTest {
    @Test
    void mergesAdjacentColumnsWithSameHeightAndColor() {
        ChartBarMerger merger = new ChartBarMerger();
        assertFalse(merger.extend(10, 5, 7));
        merger.start(10, 5, 7);
        assertTrue(merger.extend(11, 5, 7));
        assertTrue(merger.extend(12, 5, 7));
        assertEquals(10, merger.startX());
        assertEquals(12, merger.endX());
    }

    @Test
    void breaksRunOnHeightColorOrGapChange() {
        ChartBarMerger merger = new ChartBarMerger();
        merger.start(10, 5, 7);
        assertFalse(merger.extend(11, 6, 7));
        assertFalse(merger.extend(11, 5, 8));
        assertFalse(merger.extend(12, 5, 7));
        merger.reset();
        assertFalse(merger.pending());
        assertFalse(merger.extend(10, 5, 7));
    }
}
