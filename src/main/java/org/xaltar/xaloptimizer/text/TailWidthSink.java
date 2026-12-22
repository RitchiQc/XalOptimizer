package org.xaltar.xaloptimizer.text;

import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;

/**
 * Réplique réutilisable du sink de {@code StringSplitter.plainTailByWidth} : accumule
 * la largeur, arrête l'itération dès qu'elle dépasse la cible, mémorise le dernier
 * index accepté. Évite un {@code MutableFloat}, un {@code MutableInt} et un lambda
 * par appel.
 *
 * <p>Hors du package de mixins : voir {@link WidthLimitedSink}.</p>
 */
public final class TailWidthSink implements FormattedCharSink {
    private StringSplitter.WidthProvider provider;
    private float target;
    private float width;
    private int index;

    public void reset(StringSplitter.WidthProvider provider, float target, int textLength) {
        this.provider = provider;
        this.target = target;
        this.width = 0.0F;
        this.index = textLength;
    }

    @Override
    public boolean accept(int position, Style style, int codepoint) {
        width += provider.getWidth(codepoint, style);
        if (width > target) {
            return false;
        }
        index = position;
        return true;
    }

    public int index() {
        return index;
    }
}