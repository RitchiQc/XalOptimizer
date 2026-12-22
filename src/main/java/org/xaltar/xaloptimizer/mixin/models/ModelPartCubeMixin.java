package org.xaltar.xaloptimizer.mixin.models;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * {@code ModelPart.Cube.compile} (identique 1.21.11 → 26.4) construisait un
 * {@code new Vector3f()} de travail pour chaque cube, chaque frame et chaque entité
 * (normales transformées puis positions des sommets). Le vecteur est réutilisé par
 * thread : chaque usage est lu immédiatement, rien n'est conservé.
 */
@Mixin(ModelPart.Cube.class)
abstract class ModelPartCubeMixin {
    @Unique
    private static final ThreadLocal<Vector3f> xaloptimizer$vector = ThreadLocal.withInitial(Vector3f::new);

    @Redirect(
            method = "compile",
            at = @At(value = "NEW", target = "org/joml/Vector3f"))
    private Vector3f xaloptimizer$reuseVector() {
        if (!XalOptimizer.modelsActive()) {
            return new Vector3f();
        }
        return xaloptimizer$vector.get();
    }
}
