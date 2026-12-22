package org.xaltar.xaloptimizer.feature;

import java.util.Arrays;

/**
 * Table des 256 couleurs ARGB indexées par identifiant compact (matériau + luminosité)
 * des cartes. {@code 0} sert de sentinelle « non encore calculé » : la seule couleur
 * nulle de vanilla est {@code MapColor.NONE}, donc rien n'est perdu.
 */
public final class PackedColorTable {
    private final int[] colors = new int[256];

    public int get(int packedId) {
        return colors[packedId & 0xFF];
    }

    public void put(int packedId, int argb) {
        if (argb != 0) {
            colors[packedId & 0xFF] = argb;
        }
    }

    public int size() {
        int filled = 0;
        for (int color : colors) {
            if (color != 0) {
                filled++;
            }
        }
        return filled;
    }

    public void clear() {
        Arrays.fill(colors, 0);
    }
}
