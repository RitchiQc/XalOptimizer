package org.xaltar.xaloptimizer.feature;

/**
 * Bornes entières d'un balayage AABB + déplacement, sans allocation (équivalent à
 * {@code AABB.expandTowards(dx, dy, dz)} suivi d'un parcours de blocs inclusif).
 */
public final class AirSweep {
    private AirSweep() {
    }

    public static int minBound(double min, double delta) {
        return floor(min + Math.min(0.0, delta));
    }

    public static int maxBound(double max, double delta) {
        return floor(max + Math.max(0.0, delta));
    }

    public static int volume(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (maxX < minX || maxY < minY || maxZ < minZ) {
            return 0;
        }
        long volume = (long) (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
        return volume > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) volume;
    }

    private static int floor(double value) {
        int truncated = (int) value;
        return value < truncated ? truncated - 1 : truncated;
    }
}
