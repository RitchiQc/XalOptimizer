package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Culling d'entités (famille versionnée {@code entityCull}) :
 * {@code EntityRenderDispatcher.shouldRender} est appelé deux fois par entité et
 * par frame (ombres + rendu principal) ; le résultat est mémorisé pour la frame
 * courante (tampon {@code Minecraft.getFrameTimeNs()}).
 */
public final class EntityCullFeature implements Feature {
    public static final String KEY = "entityCull";
    private static final int CAPACITY = 2048;

    private final FrameBooleanCache cache = new FrameBooleanCache(CAPACITY);
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Memoise entity culling per frame instead of twice per entity";
    }

    @Override
    public void enable() {
        active = true;
    }

    @Override
    public void disable() {
        active = false;
    }

    public FrameBooleanCache cache() {
        return active ? cache : null;
    }

    public boolean active() {
        return active;
    }
}
