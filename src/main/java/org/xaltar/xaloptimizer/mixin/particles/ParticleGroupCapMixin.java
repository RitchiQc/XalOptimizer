package org.xaltar.xaloptimizer.mixin.particles;

//? if <26.2 {
/*import java.util.Queue;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Plafonne le nombre de particules par groupe (vanilla : MAX_PARTICLES = 16384).
// add(Particle) est void en 1.21.11 / 26.1, boolean a partir de 26.2.
@Mixin(ParticleGroup.class)
abstract class ParticleGroupCapMixin {
    private static final int GROUP_CAP = 8192;

    @Shadow
    @Final
    protected Queue<Particle> particles;

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$capGroup(Particle particle, CallbackInfo info) {
        if (particles.size() >= GROUP_CAP) {
            info.cancel();
        }
    }
}
*///?}
