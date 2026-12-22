package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Famille {@code particles} : coupe {@code ParticleEngine.extract} et
 * {@code ParticleEngine.tick} quand il n'y a rien à traiter. Le gate de mixin fait
 * le vrai travail d'activation (clé de configuration {@code particles}).
 */
public final class ParticleExtractFeature implements Feature {
    public static final String KEY = "particles";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Skip particle extraction and ticking when nothing has to be processed";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
    }

    public boolean active() {
        return active;
    }
}
