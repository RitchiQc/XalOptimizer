package org.xaltar.xaloptimizer.feature;

/**
 * Machine à états pure de fusion des colonnes d'un graphe F3 : deux colonnes
 * adjacentes de même hauteur et de même couleur forment un seul rectangle.
 */
public final class ChartBarMerger {
    private int startX = -1;
    private int endX = -1;
    private int top;
    private int color;

    public void reset() {
        startX = -1;
        endX = -1;
    }

    public boolean pending() {
        return startX >= 0;
    }

    /** {@code true} si la colonne prolonge le rectangle en attente (x contigu, même haut, même couleur). */
    public boolean extend(int x, int top, int color) {
        if (startX >= 0 && endX + 1 == x && this.top == top && this.color == color) {
            endX = x;
            return true;
        }
        return false;
    }

    /** Démarre un nouveau rectangle (après flush éventuel du précédent). */
    public void start(int x, int top, int color) {
        startX = x;
        endX = x;
        this.top = top;
        this.color = color;
    }

    public int startX() {
        return startX;
    }

    public int endX() {
        return endX;
    }

    public int top() {
        return top;
    }

    public int color() {
        return color;
    }
}
