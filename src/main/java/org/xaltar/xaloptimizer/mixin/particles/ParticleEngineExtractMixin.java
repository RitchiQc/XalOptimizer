package org.xaltar.xaloptimizer.mixin.particles;

import java.util.Map;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code ParticleEngine.extract} parcourt chaque type de rendu à chaque frame pour
 * construire l'état de rendu des particules. Quand aucune particule n'existe, tout
 * ce parcours ne produit rien : on le coupe. Le nom de la méthode est stable sur
 * 1.21.11 → 26.4 (seul le type de l'état de rendu change), la cible est donc sans
 * descripteur.
 */
@Mixin(ParticleEngine.class)
abstract class ParticleEngineExtractMixin {
    @Shadow
    @Final
    private Map<ParticleRenderType, ParticleGroup<?>> particles;

    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$skipEmptyExtract(CallbackInfo info) {
        if (particles.isEmpty()) {
            info.cancel();
        }
    }
}
