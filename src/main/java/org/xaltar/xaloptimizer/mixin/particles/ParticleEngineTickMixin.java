package org.xaltar.xaloptimizer.mixin.particles;

import java.util.Map;
import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TrackingEmitter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code ParticleEngine.tick} itère les groupes, les émetteurs et la file d'ajout
 * à chaque tick. Quand tout est vide, il n'y a rien à faire : on coupe.
 */
@Mixin(ParticleEngine.class)
abstract class ParticleEngineTickMixin {
    @Shadow
    @Final
    private Map<ParticleRenderType, ParticleGroup<?>> particles;
    @Shadow
    @Final
    private Queue<TrackingEmitter> trackingEmitters;
    @Shadow
    @Final
    private Queue<Particle> particlesToAdd;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$skipEmptyTick(CallbackInfo info) {
        if (particles.isEmpty() && trackingEmitters.isEmpty() && particlesToAdd.isEmpty()) {
            info.cancel();
        }
    }
}
