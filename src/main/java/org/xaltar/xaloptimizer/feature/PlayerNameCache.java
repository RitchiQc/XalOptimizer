package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Cache direct-mapped du composant de nom d'un joueur : clé = identifiant d'entité,
 * validée par le nom du profil (le seul élément dont dépend {@code Player.getName()}).
 */
public final class PlayerNameCache {
    private static final int NONE = Integer.MIN_VALUE;
    private final int[] ids;
    private final String[] names;
    private final Object[] components;
    private final int mask;

    public PlayerNameCache(int capacity) {
        int length = Integer.highestOneBit(Math.max(2, capacity) - 1) << 1;
        this.ids = new int[length];
        Arrays.fill(this.ids, NONE);
        this.names = new String[length];
        this.components = new Object[length];
        this.mask = length - 1;
    }

    public synchronized Object get(int id, String profileName) {
        if (profileName == null) {
            return null;
        }
        int slot = slot(id);
        if (ids[slot] != id || components[slot] == null) {
            return null;
        }
        String stored = names[slot];
        if (stored != profileName && !profileName.equals(stored)) {
            return null;
        }
        return components[slot];
    }

    public synchronized void put(int id, String profileName, Object component) {
        if (profileName == null || component == null) {
            return;
        }
        int slot = slot(id);
        ids[slot] = id;
        names[slot] = profileName;
        components[slot] = component;
    }

    public synchronized void clear() {
        Arrays.fill(ids, NONE);
        Arrays.fill(names, null);
        Arrays.fill(components, null);
    }

    private int slot(int id) {
        int hash = id * 0x9E3779B9;
        hash ^= hash >>> 16;
        return hash & mask;
    }
}
