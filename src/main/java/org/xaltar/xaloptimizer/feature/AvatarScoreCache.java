package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped du texte de score affiché sous le pseudo : clé = identité
 * d'entité + objectif + valeur + format + nom d'objectif (tous des références
 * stables chez vanilla). Aucune allocation par lecture.
 */
public final class AvatarScoreCache {
    private static final int NONE = Integer.MIN_VALUE;
    private final int[] entityIds;
    private final Object[] objectives;
    private final Object[] formats;
    private final Object[] displayNames;
    private final int[] scores;
    private final Object[] components;
    private final int mask;

    public AvatarScoreCache(int capacity) {
        int length = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.entityIds = new int[length];
        Arrays.fill(this.entityIds, NONE);
        this.objectives = new Object[length];
        this.formats = new Object[length];
        this.displayNames = new Object[length];
        this.scores = new int[length];
        this.components = new Object[length];
        this.mask = length - 1;
    }

    public synchronized Object get(int entityId, Object objective, int score, Object format, Object displayName) {
        int slot = slot(entityId);
        if (entityIds[slot] != entityId
                || objectives[slot] != objective
                || scores[slot] != score
                || formats[slot] != format
                || displayNames[slot] != displayName) {
            return null;
        }
        return components[slot];
    }

    public synchronized void put(
            int entityId, Object objective, int score, Object format, Object displayName, Object component) {
        if (objective == null || format == null || displayName == null || component == null) {
            return;
        }
        int slot = slot(entityId);
        entityIds[slot] = entityId;
        objectives[slot] = objective;
        scores[slot] = score;
        formats[slot] = format;
        displayNames[slot] = displayName;
        components[slot] = component;
    }

    public synchronized void clear() {
        Arrays.fill(entityIds, NONE);
        Arrays.fill(objectives, null);
        Arrays.fill(formats, null);
        Arrays.fill(displayNames, null);
        Arrays.fill(components, null);
    }

    private int slot(int entityId) {
        int hash = entityId * 0x9E3779B9;
        hash ^= hash >>> 16;
        return hash & mask;
    }
}
