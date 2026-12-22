package org.xaltar.xaloptimizer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.xaltar.xaloptimizer.feature.PackedColorTable;

class PackedColorTableTest {
    @Test
    void returnsZeroUntilFilled() {
        PackedColorTable table = new PackedColorTable();
        assertEquals(0, table.get(7));
        table.put(7, 0xFF00FF00);
        assertEquals(0xFF00FF00, table.get(7));
        assertEquals(1, table.size());
    }

    @Test
    void ignoresSentinelAndMasksIndex() {
        PackedColorTable table = new PackedColorTable();
        table.put(1, 0);
        assertEquals(0, table.size());
        table.put(0x100 | 5, 0xFF112233);
        assertEquals(0xFF112233, table.get(5));
        assertEquals(0xFF112233, table.get(0x105));
    }

    @Test
    void clearEmptiesTable() {
        PackedColorTable table = new PackedColorTable();
        table.put(3, 0xFF000001);
        table.clear();
        assertEquals(0, table.size());
        assertEquals(0, table.get(3));
    }
}
