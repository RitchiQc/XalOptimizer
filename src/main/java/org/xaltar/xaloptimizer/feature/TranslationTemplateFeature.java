package org.xaltar.xaloptimizer.feature;

import org.xaltar.xallib.feature.Feature;

/**
 * Modèles de traduction (famille {@code translationTemplate}) : chaque
 * {@code TranslatableContents} recréé (noms de mobs, tooltips, libellés) relance la
 * décomposition regex + construction de liste ; le résultat sans argument est
 * mémorisé par clé de traduction.
 */
public final class TranslationTemplateFeature implements Feature {
    public static final String KEY = "translationTemplate";

    private final TranslationTemplateCache cache = new TranslationTemplateCache(2048);
    private volatile boolean active;

    @Override
    public String key() {
        return KEY;
    }

    @Override
    public String description() {
        return "Reuse decomposed argument-less translation templates";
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

    public TranslationTemplateCache cache() {
        return active ? cache : null;
    }

    public void invalidate() {
        cache.clear();
    }
}
