package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped des décompositions de {@code TranslatableContents} sans argument
 * (clé de traduction, texte de repli) validées par l'identité de la {@code Language}
 * courante : un rechargement de langue invalide donc automatiquement les entrées.
 */
public final class TranslationTemplateCache {
    private final Object[] languages;
    private final String[] keys;
    private final String[] fallbacks;
    private final Object[] parts;
    private final int mask;

    public TranslationTemplateCache(int capacity) {
        int length = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.languages = new Object[length];
        this.keys = new String[length];
        this.fallbacks = new String[length];
        this.parts = new Object[length];
        this.mask = length - 1;
    }

    public synchronized Object get(Object language, String key, String fallback) {
        if (language == null || key == null) {
            return null;
        }
        int slot = slot(language, key, fallback);
        if (languages[slot] != language) {
            return null;
        }
        if (!key.equals(keys[slot])) {
            return null;
        }
        String storedFallback = fallbacks[slot];
        if (storedFallback == null ? fallback != null : !storedFallback.equals(fallback)) {
            return null;
        }
        return parts[slot];
    }

    public synchronized void put(Object language, String key, String fallback, Object value) {
        if (language == null || key == null || value == null) {
            return;
        }
        int slot = slot(language, key, fallback);
        languages[slot] = language;
        keys[slot] = key;
        fallbacks[slot] = fallback;
        parts[slot] = value;
    }

    public synchronized void clear() {
        Arrays.fill(languages, null);
        Arrays.fill(keys, null);
        Arrays.fill(fallbacks, null);
        Arrays.fill(parts, null);
    }

    private int slot(Object language, String key, String fallback) {
        int hash = System.identityHashCode(language) * 31 + key.hashCode();
        hash = hash * 31 + (fallback == null ? 0 : fallback.hashCode());
        hash ^= hash >>> 16;
        return hash & mask;
    }
}
