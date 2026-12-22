package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Démarrage / rechargement des ressources (famille {@code startup}) : chaque entrée
 * de traduction passait par {@code Pattern.matcher(...).replaceAll("%$1s")} même
 * sans spécificateur de format.
 */
public final class StartupFeature implements Feature {
    public static final String KEY = "startup";

    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Skip format regex on translation values without placeholders";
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
