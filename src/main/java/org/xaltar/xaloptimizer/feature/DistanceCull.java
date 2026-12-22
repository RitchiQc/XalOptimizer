package org.xaltar.xaloptimizer.feature;

/**
 * Test de distance sans allocation, équivalent exact de
 * {@code Vec3.atCenterOf(blockPos).closerThan(cameraPos, distance)} : centre de bloc
 * décalé de 0,5 sur chaque axe puis comparaison stricte de la distance au carré.
 */
public final class DistanceCull {
    private DistanceCull() {
    }

    public static boolean closerThan(
            double centerX, double centerY, double centerZ,
            double x, double y, double z, double distance) {
        double dx = centerX - x;
        double dy = centerY - y;
        double dz = centerZ - z;
        return dx * dx + dy * dy + dz * dz < distance * distance;
    }
}
