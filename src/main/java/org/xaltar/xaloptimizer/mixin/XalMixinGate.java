package org.xaltar.xaloptimizer.mixin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.xaltar.xallib.json.Json;
import org.xaltar.xallib.json.JsonObject;

/**
 * Plugin de mixin de XalOptimizer : n'applique les mixins d'une famille que si sa
 * feature est active dans {@code config/xaloptimizer.json}. La configuration est lue
 * une fois (les mixins sont appliqués avant l'initialisation des features) ; une clé
 * absente ou un fichier illisible laisse la famille active. Bypass de test :
 * {@code -Dxaloptimizer.mixinGate=off}.
 */
public final class XalMixinGate implements IMixinConfigPlugin {
    private static final String BYPASS_PROPERTY = "xaloptimizer.mixinGate";
    private static volatile Map<String, Boolean> config;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if ("off".equalsIgnoreCase(System.getProperty(BYPASS_PROPERTY))) {
            return true;
        }
        if (conflictsWithSodiumExtra(mixinClassName)) {
            return false;
        }
        return MixinGatePolicy.allows(MixinGatePolicy.familyOf(mixinClassName), config());
    }

    /**
     * Sodium Extra (« steady debug hud ») redirige les mêmes appels de
     * {@code DebugScreenOverlay.renderLines} que {@code F3CacheMixin}, avec un
     * injecteur requis : si nos deux {@code @Redirect} cohabitent, le sien est
     * écarté et Mixin lève une {@code InjectionError} fatale. On laisse donc
     * sodium-extra gérer le HUD F3 quand il est présent.
     */
    static boolean conflictsWithSodiumExtra(String mixinClassName) {
        return mixinClassName != null && mixinClassName.endsWith(".F3CacheMixin") && modLoaded();
    }

    private static boolean modLoaded() {
        try {
            return FabricLoader.getInstance().isModLoaded("sodium-extra");
        } catch (Throwable unavailable) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static Map<String, Boolean> config() {
        Map<String, Boolean> cached = config;
        if (cached != null) {
            return cached;
        }
        synchronized (XalMixinGate.class) {
            if (config != null) {
                return config;
            }
            config = readConfig();
            return config;
        }
    }

    private static Map<String, Boolean> readConfig() {
        Map<String, Boolean> values = new HashMap<>();
        try {
            Path file = FabricLoader.getInstance().getConfigDir().resolve("xaloptimizer.json");
            if (!Files.isRegularFile(file)) {
                return values;
            }
            JsonObject object = Json.parseObject(Files.readString(file));
            for (String key : object.keys()) {
                Object value = object.get(key);
                if (value instanceof Boolean bool) {
                    values.put(key, bool);
                }
            }
        } catch (IOException | RuntimeException unreadable) {
            // Fichier absent ou illisible : toutes les familles restent actives.
            return values;
        }
        return values;
    }

    /** Réinitialise la configuration lue (tests et rechargement). */
    static void reset() {
        config = null;
    }
}
