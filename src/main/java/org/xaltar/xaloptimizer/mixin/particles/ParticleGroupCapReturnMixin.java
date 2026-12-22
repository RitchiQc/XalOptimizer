package org.xaltar.xaloptimizer.mixin.particles;

//? if >=26.2 {
import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Variante 26.2+ du cap par groupe : {@code add(Particle)} renvoie désormais un
 * {@code boolean} ({@code false} = particule refusée).
 */
@Mixin(ParticleGroup.class)
abstract class ParticleGroupCapReturnMixin {
    private static final int GROUP_CAP = 8192;

    @Shadow
    @Final
    protected Queue<Particle> particles;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$capGroup(Particle particle, CallbackInfoReturnable<Boolean> cir) {
        if (particles.size() >= GROUP_CAP) {
            cir.setReturnValue(false);
        }
    }
}
//?}
