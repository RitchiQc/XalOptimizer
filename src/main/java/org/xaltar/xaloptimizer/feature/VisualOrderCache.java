package org.xaltar.xaloptimizer.feature;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cache borné des séquences d'ordre visuel ({@code String} → {@code FormattedCharSequence}).
 * Évite de recréer une séquence (et de repasser par le réordonnancement bidi) pour
 * chaque chaîne dessinée à chaque frame.
 */
public final class VisualOrderCache {
    private final int capacity;
    private final Map<String, Object> entries;

    public VisualOrderCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
        this.entries = new LinkedHashMap<>(Math.min(capacity, 1024), 0.75f);
    }

    public synchronized Object get(String text) {
        if (text == null) {
            return null;
        }
        return entries.get(text);
    }

    public synchronized void put(String text, Object sequence) {
        if (text == null || sequence == null) {
            return;
        }
        if (!entries.containsKey(text) && entries.size() >= capacity) {
            Iterator<String> iterator = entries.keySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        entries.put(text, sequence);
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized void clear() {
        entries.clear();
    }
}
