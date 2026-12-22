package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.CountStrings;

class CountStringsTest {
    @Test
    void matchesStringValueOf() {
        assertEquals(String.valueOf(0), CountStrings.of(0));
        assertEquals(String.valueOf(1), CountStrings.of(1));
        assertEquals(String.valueOf(64), CountStrings.of(64));
        assertEquals(String.valueOf(256), CountStrings.of(256));
    }

    @Test
    void fallsBackOutsideTheCache() {
        assertEquals(String.valueOf(-5), CountStrings.of(-5));
        assertEquals(String.valueOf(9999), CountStrings.of(9999));
    }

    @Test
    void reusesTheCachedInstance() {
        assertSame(CountStrings.of(17), CountStrings.of(17));
    }
}
