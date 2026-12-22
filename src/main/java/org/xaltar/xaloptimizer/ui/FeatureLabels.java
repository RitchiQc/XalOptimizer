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
            case "guiItems" -> "Items GUI : chaînes de comptage mises en cache";
            case "textWidthCache" -> "Cache des mesures de texte";
            case "quickPackLoad" -> "Index rapide des packs (ZIP)";
            case "irisGuard" -> "Avertir quand Iris + XalVulkan cumulent shaders et readback";
            case "particleLight" -> "Cache de lumière des particules";
            case "particles" -> "Particules : extraction et tick sautés quand il n'y en a aucune";
            case "textSplitter" -> "Largeur du texte formaté sans allocation";
            case "preparedText" -> "Texte préparé réutilisé entre les frames";
            case "bidiFastPath" -> "Texte LTR : réordonnancement bidi ICU évité";
            case "mapColor" -> "Couleurs de carte tabulées (par pixel)";
            case "avatarScore" -> "Texte de score sous le pseudo mis en cache";
            case "debugChart" -> "Graphes F3 : colonnes fusionnées";
            case "translationTemplate" -> "Modèles de traduction décomposés mis en cache";
            case "blockEntities" -> "Block entities : portée sans allocation de Vec3";
            case "particleRotation" -> "Particules : quaternion de rotation réutilisé";
            case "playerName" -> "Noms de joueurs : composant littéral réutilisé";
            case "particleCollision" -> "Particules : collisions sautées en plein air";
            case "models" -> "Modèles : quaternion de rotation des parties réutilisé";
            case "chunks" -> "Chunks : tampons du graphe de visibilité réutilisés";
            case "startup" -> "Démarrage : regex de format sautée sur les traductions sans %";
            case "yieldSkip" -> "Attente de tâches : Thread.yield supprimé";
            case "entityLight" -> "Cache de lumière des entités";
            case "entityCull" -> "Culling d'entités mémorisé par frame";
            case "blockLight" -> "Cache de luminosité par bloc";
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
