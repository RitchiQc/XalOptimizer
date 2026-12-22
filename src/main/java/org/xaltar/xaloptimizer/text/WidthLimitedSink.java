package org.xaltar.xaloptimizer.text;

import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;

/**
 * Réplique réutilisable du {@code StringSplitter.WidthLimitedCharSink} vanilla
 * (package-private, donc recopié) : mêmes règles exactement — on retire la largeur
 * du glyphe à {@code maxWidth}, on avance {@code position} si le budget reste
 * positif, sinon on arrête l'itération. Aucune allocation par appel.
 *
 * <p>Hors du package de mixins : une classe utilitaire référencée par un mixin ne
 * doit jamais vivre dans {@code org.xaltar.xaloptimizer.mixin.*} (Mixin l'interdit).</p>
 */
public final class WidthLimitedSink implements FormattedCharSink {
    private StringSplitter.WidthProvider provider;
    private float maxWidth;
    private int position;

    public void reset(StringSplitter.WidthProvider provider, float maxWidth) {
        this.provider = provider;
        this.maxWidth = maxWidth;
        this.position = 0;
    }

    @Override
    public boolean accept(int index, Style style, int codepoint) {
        maxWidth -= provider.getWidth(codepoint, style);
        if (maxWidth >= 0.0F) {
            position += Character.charCount(codepoint);
            return true;
        }
        return false;
    }

    public int position() {
        return position;
    }
}