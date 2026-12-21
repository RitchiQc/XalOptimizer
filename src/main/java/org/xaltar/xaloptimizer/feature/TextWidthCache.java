package org.xaltar.xaloptimizer.feature;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Bounded least-recently-used cache of text width measurements. */
public final class TextWidthCache {
    private final int capacity;
    private final Map<String, Integer> entries;

    public TextWidthCache(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.capacity = capacity;
        this.entries = new LinkedHashMap<>(Math.min(capacity, 1024), 0.75f, true);
    }

    public synchronized Integer get(String text) {
        if (text == null) {
            return null;
        }
        return entries.get(text);
    }

    public synchronized void put(String text, int width) {
        if (text == null) {
            return;
        }
        if (!entries.containsKey(text) && entries.size() >= capacity) {
            Iterator<String> iterator = entries.keySet().iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        entries.put(text, width);
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized void invalidate() {
        entries.clear();
    }
}
