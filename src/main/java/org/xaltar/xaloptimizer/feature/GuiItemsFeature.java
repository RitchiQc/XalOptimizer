package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Compteurs d'items GUI sans allocation de chaîne (famille versionnée
 * {@code guiItems}) : {@code String.valueOf(count)} passe par {@link CountStrings}.
 */
public final class GuiItemsFeature implements Feature {
    public static final String KEY = "guiItems";
    private final FloatFrameCache cooldowns = new FloatFrameCache(1024);

    private volatile boolean active;

    public FloatFrameCache cooldownCache() {
        return active ? cooldowns : null;
    }

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse cached item count strings instead of formatting them every frame";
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
