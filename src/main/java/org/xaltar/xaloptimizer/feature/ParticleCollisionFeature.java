package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Collisions des particules (famille {@code particleCollision}) : pour chaque
 * particule physique et chaque tick, {@code Particle.move} appelait
 * {@code Entity.collideBoundingBox} (liste immuable + parcours des blocs + formes)
 * même en plein air.
 */
public final class ParticleCollisionFeature implements Feature {
    public static final String KEY = "particleCollision";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Skip particle block collision when the swept volume is only air";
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
