package org.xaltar.xaloptimizer.mixin.particles;

import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Plafonne la file {@code particlesToAdd} de {@code ParticleEngine} : une rafale
 * d'émetteurs (explosions, farm, particules de serveur) ne peut plus faire grossir
 * la file sans limite avant le prochain tick. {@code add(Particle)} est {@code void}
 * sur 1.21.11 comme sur 26.4, la cible ne demande aucune branche de version.
 */
@Mixin(ParticleEngine.class)
abstract class ParticleEngineCapMixin {
    /** Nombre maximal de particules en attente d'intégration (généreux : garde-fou). */
    private static final int PENDING_CAP = 2048;

    @Shadow
    @Final
    private Queue<Particle> particlesToAdd;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$capPending(Particle particle, CallbackInfo info) {
        if (particlesToAdd.size() >= PENDING_CAP) {
            info.cancel();
        }
    }
}
