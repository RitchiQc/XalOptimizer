package org.xaltar.xaloptimizer.compat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Pont vers XalVulkan : détecte le backend Vulkan patché (1.21.11 → 26.1) et
 * l'état des shaders Iris. XalVulkan garde le rendu en OpenGL interne et compose
 * la frame vers Vulkan : Sodium 0.8 et Iris restent donc compatibles, mais un
 * shaderpack coûte un readback par image.
 */
public final class XalVulkanBridge {
    public static final String MOD_ID = "xalvulkan";
    public static final String IRIS_ID = "iris";

    private XalVulkanBridge() {
    }

    public static boolean loaded() {
        return isModLoaded(MOD_ID);
    }

    public static boolean irisLoaded() {
        return isModLoaded(IRIS_ID);
    }

    private static boolean isModLoaded(String id) {
        try {
            return FabricLoader.getInstance().isModLoaded(id);
        } catch (Throwable unavailable) {
            // Contexte de test unitaire : pas de chargeur Fabric.
            return false;
        }
    }

    /** Nom du shaderpack actif d'après {@code config/iris.properties} (vide si aucun). */
    public static String activeShaderPack() {
        Path file;
        try {
            file = FabricLoader.getInstance().getConfigDir().resolve("iris.properties");
        } catch (Throwable unavailable) {
            return "";
        }
        if (!Files.isRegularFile(file)) {
            return "";
        }
        try {
            for (String line : Files.readAllLines(file)) {
                int separator = line.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                if (!line.substring(0, separator).trim().equalsIgnoreCase("shaderpack")) {
                    continue;
                }
                String value = line.substring(separator + 1).trim();
                if (value.isEmpty() || value.equalsIgnoreCase("off") || value.equalsIgnoreCase("(off)")) {
                    return "";
                }
                return value;
            }
        } catch (IOException ignored) {
            return "";
        }
        return "";
    }

    /** Vrai quand un shaderpack Iris passe par le chemin OpenGL interne de XalVulkan. */
    public static boolean shadersThroughOpenGlPath() {
        return loaded() && irisLoaded() && !activeShaderPack().isEmpty();
    }
}
