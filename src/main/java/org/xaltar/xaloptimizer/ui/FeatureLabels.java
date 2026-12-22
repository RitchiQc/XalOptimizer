package org.xaltar.xaloptimizer.ui;

/**
 * Libellés lisibles et formatage des réglages de l'écran XalOptimizer.
 * Logique pure (aucune dépendance Minecraft) pour être testée en JUnit.
 */
public final class FeatureLabels {
    private FeatureLabels() {
    }

    /** Nom affiché d'une clé de configuration. */
    public static String label(String key) {
        return switch (key) {
            case "enabled" -> "Activer XalOptimizer";
            case "dynamicFps" -> "Limiter les FPS (inactif / AFK / batterie)";
            case "f3Cache" -> "Cache de l'écran F3";
            case "textWidthCache" -> "Cache des mesures de texte";
            case "quickPackLoad" -> "Index rapide des packs (ZIP)";
            case "antilag2" -> "AMD Anti-Lag 2";
            case "reflex" -> "NVIDIA Reflex";
            case "unfocusedFps" -> "FPS — fenêtre inactive";
            case "idleFps" -> "FPS — après inactivité";
            case "idleSeconds" -> "Délai avant inactivité";
            case "batteryFps" -> "FPS — sur batterie";
            case "f3CacheMs" -> "Rafraîchissement du cache F3";
            default -> key;
        };
    }

    /** Valeur formatée d'un réglage numérique (0 = désactivé quand c'est pertinent). */
    public static String valueLabel(String key, int value) {
        return switch (key) {
            case "unfocusedFps", "idleFps" -> value + " FPS";
            case "batteryFps" -> value == 0 ? "Désactivé" : value + " FPS";
            case "idleSeconds" -> value == 0
                    ? "Désactivé"
                    : (value >= 60 && value % 60 == 0 ? (value / 60) + " min" : value + " s");
            case "f3CacheMs" -> value + " ms";
            default -> Integer.toString(value);
        };
    }

    /** Valeur de la liste la plus proche de la valeur courante de la configuration. */
    public static int closest(Integer[] values, int target) {
        int best = values[0];
        for (Integer value : values) {
            if (Math.abs(value - target) < Math.abs(best - target)) {
                best = value;
            }
        }
        return best;
    }

    /** Ligne d'état affichée dans la section Diagnostic. */
    public static String statusLine(int enabled, int total) {
        return enabled + " / " + total + " fonctionnalités actives";
    }
}
