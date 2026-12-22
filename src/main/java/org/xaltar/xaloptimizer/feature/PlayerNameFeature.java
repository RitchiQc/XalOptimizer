package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Nom des joueurs (famille {@code playerName}) : {@code Player.getName()} construit
 * un {@code Component.literal(nom du profil)} à chaque appel (nametags, tab list,
 * scoreboard). Les appelants vanilla copient le composant avant de le modifier.
 */
public final class PlayerNameFeature implements Feature {
    public static final String KEY = "playerName";

    private final PlayerNameCache cache = new PlayerNameCache(256);
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse the literal name component of players";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
        cache.clear();
    }

    public boolean active() {
        return active;
    }

    public PlayerNameCache cache() {
        return active ? cache : null;
    }
}
