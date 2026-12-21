package org.xaltar.xaloptimizer.feature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Sorted index of the entries of a ZIP pack, allowing prefix lookups in O(log n + matches)
 * instead of scanning every entry on each listing call.
 */
public final class QuickPackIndex {
    private static final Map<ZipFile, QuickPackIndex> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private final ZipEntry[] entries;
    private final String[] names;

    private QuickPackIndex(ZipFile zip) {
        List<ZipEntry> list = new ArrayList<>();
        Enumeration<? extends ZipEntry> enumeration = zip.entries();
        while (enumeration.hasMoreElements()) {
            list.add(enumeration.nextElement());
        }
        list.sort(Comparator.comparing(ZipEntry::getName));
        entries = list.toArray(new ZipEntry[0]);
        names = new String[entries.length];
        for (int index = 0; index < entries.length; index++) {
            names[index] = entries[index].getName();
        }
    }

    public static QuickPackIndex forZip(ZipFile zip) {
        synchronized (CACHE) {
            QuickPackIndex index = CACHE.get(zip);
            if (index == null) {
                index = new QuickPackIndex(zip);
                CACHE.put(zip, index);
            }
            return index;
        }
    }

    public int size() {
        return entries.length;
    }

    /** Returns every entry whose name starts with {@code prefix}, in name order. */
    public List<ZipEntry> entriesWithPrefix(String prefix) {
        List<ZipEntry> result = new ArrayList<>();
        for (int index = lowerBound(prefix); index < entries.length; index++) {
            if (!names[index].startsWith(prefix)) {
                break;
            }
            result.add(entries[index]);
        }
        return result;
    }

    private int lowerBound(String target) {
        int low = 0;
        int high = names.length;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (names[middle].compareTo(target) < 0) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }
}
