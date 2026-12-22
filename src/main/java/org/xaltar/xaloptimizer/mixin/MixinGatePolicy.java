package org.xaltar.xaloptimizer.mixin;

import java.util.Map;

/**
 * Décide si les mixins d'une famille doivent être appliqués, d'après la
 * configuration de XalOptimizer. Logique pure (aucune dépendance Minecraft).
 *
 * <p>La famille est le segment de paquet qui suit {@code org.xaltar.xaloptimizer.mixin} :
 * {@code org.xaltar.xaloptimizer.mixin.particleLight.ParticleLightMixin} → {@code particleLight},
 * qui est aussi la clé de configuration de la feature.</p>
 */
public final class MixinGatePolicy {
    private static final String ROOT = "org.xaltar.xaloptimizer.mixin.";

    private MixinGatePolicy() {
    }

    /** Famille d'un nom de classe de mixin, ou {@code null} s'il n'est pas dans un sous-paquet. */
    public static String familyOf(String mixinClassName) {
        if (mixinClassName == null || !mixinClassName.startsWith(ROOT)) {
            return null;
        }
        String rest = mixinClassName.substring(ROOT.length());
        int separator = rest.indexOf('.');
        if (separator <= 0) {
            return null;
        }
        return rest.substring(0, separator);
    }

    /**
     * {@code false} si le maître ou la famille est désactivé dans la configuration.
     * Une clé absente ou non booléenne laisse la famille active (valeur par défaut).
     */
    public static boolean allows(String family, Map<String, Boolean> config) {
        if (family == null || config == null) {
            return true;
        }
        Boolean master = config.get("enabled");
        if (Boolean.FALSE.equals(master)) {
            return false;
        }
        Boolean familyValue = config.get(family);
        return !Boolean.FALSE.equals(familyValue);
    }
}
