package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Texte de score sous le pseudo (famille {@code avatarScore}) : {@code belowNameDisplay}
 * reconstruit un composant (chaîne {@code Component.empty().append(...).append(espace)
 * .append(nom)}) pour chaque entité et chaque frame.
 */
public final class AvatarScoreFeature implements Feature {
    public static final String KEY = "avatarScore";

    private final AvatarScoreCache cache = new AvatarScoreCache(256);
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse the score text shown below player name tags";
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

    public AvatarScoreCache cache() {
        return active ? cache : null;
    }
}
