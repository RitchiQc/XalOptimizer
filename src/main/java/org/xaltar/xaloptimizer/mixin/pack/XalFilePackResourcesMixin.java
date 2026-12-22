package org.xaltar.xaloptimizer.mixin.pack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.IoSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.QuickPackFeature;
import org.xaltar.xaloptimizer.feature.QuickPackIndex;

/** Speeds up ZIP pack listings with a sorted entry index (feature {@code quickPackLoad}). */
@Mixin(FilePackResources.class)
abstract class XalFilePackResourcesMixin {
    @Unique
    private static final Logger xaloptimizer$logger = LoggerFactory.getLogger("XalOptimizer");

    @Shadow
    private String addPrefix(String path) {
        throw new AssertionError();
    }

    @Unique
    private static Field xaloptimizer$accessField;
    @Unique
    private static Method xaloptimizer$zipMethod;
    @Unique
    private static volatile boolean xaloptimizer$resolved;

    /**
     * Resolves the private ZIP holder without hardcoding its type or member names, so the lookup
     * keeps working on remapped (intermediary) builds.
     */
    @Unique
    private static void xaloptimizer$resolve() {
        if (xaloptimizer$resolved) {
            return;
        }
        synchronized (XalFilePackResourcesMixin.class) {
            if (xaloptimizer$resolved) {
                return;
            }
            xaloptimizer$resolved = true;
            for (Field field : FilePackResources.class.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> type = field.getType();
                if (type.isPrimitive() || type == String.class || Logger.class.isAssignableFrom(type)) {
                    continue;
                }
                for (Method method : type.getDeclaredMethods()) {
                    if (method.getParameterCount() == 0 && method.getReturnType() == ZipFile.class) {
                        try {
                            field.setAccessible(true);
                            method.setAccessible(true);
                            xaloptimizer$accessField = field;
                            xaloptimizer$zipMethod = method;
                            return;
                        } catch (RuntimeException error) {
                            return;
                        }
                    }
                }
            }
        }
    }

    @Unique
    private ZipFile xaloptimizer$zip() {
        xaloptimizer$resolve();
        Field field = xaloptimizer$accessField;
        Method method = xaloptimizer$zipMethod;
        if (field == null || method == null) {
            return null;
        }
        try {
            Object access = field.get(this);
            return access == null ? null : (ZipFile) method.invoke(access);
        } catch (ReflectiveOperationException | RuntimeException error) {
            return null;
        }
    }

    @Inject(method = "listResources", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$listResources(
            PackType type,
            String namespace,
            String path,
            PackResources.ResourceOutput output,
            CallbackInfo info) {
        QuickPackFeature feature = XalOptimizer.quickPack();
        if (feature == null || !feature.active()) {
            return;
        }
        ZipFile zip = xaloptimizer$zip();
        if (zip == null) {
            return;
        }
        String base = addPrefix(type.getDirectory() + "/" + namespace + "/");
        String fullPrefix = base + path + "/";
        for (ZipEntry entry : QuickPackIndex.forZip(zip).entriesWithPrefix(fullPrefix)) {
            if (entry.isDirectory()) {
                continue;
            }
            // Vanilla retire le préfixe jusqu'au namespace : l'identifiant garde le dossier
            // (`lang/xx_yy.json`), pas seulement le nom du fichier.
            String relative = entry.getName().substring(base.length());
            Identifier identifier = Identifier.tryBuild(namespace, relative);
            if (identifier != null) {
                output.accept(identifier, IoSupplier.create(zip, entry));
            } else {
                xaloptimizer$logger.warn("Invalid path in pack: {}:{}, ignoring", namespace, relative);
            }
        }
        feature.recordCall();
        info.cancel();
    }

    @Inject(method = "getNamespaces", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$getNamespaces(
            PackType type, CallbackInfoReturnable<Set<String>> cir) {
        QuickPackFeature feature = XalOptimizer.quickPack();
        if (feature == null || !feature.active()) {
            return;
        }
        ZipFile zip = xaloptimizer$zip();
        if (zip == null) {
            return;
        }
        String base = addPrefix(type.getDirectory() + "/");
        Set<String> namespaces = new HashSet<>();
        for (ZipEntry entry : QuickPackIndex.forZip(zip).entriesWithPrefix(base)) {
            String namespace = FilePackResources.extractNamespace(base, entry.getName());
            if (namespace.isEmpty()) {
                continue;
            }
            if (Identifier.isValidNamespace(namespace)) {
                namespaces.add(namespace);
            } else {
                xaloptimizer$logger.warn(
                        "Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring",
                        namespace,
                        ((PackResources) (Object) this).packId());
            }
        }
        feature.recordCall();
        cir.setReturnValue(namespaces);
    }
}
