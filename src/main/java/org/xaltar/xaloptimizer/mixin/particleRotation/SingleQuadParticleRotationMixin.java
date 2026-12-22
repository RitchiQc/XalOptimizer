package org.xaltar.xaloptimizer.mixin.particleRotation;

//? if <26.1 {
/*import net.minecraft.client.Camera;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.state.QuadParticleRenderState;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;

// Variante 1.21.11 : extract allouait un Quaternionf par particule et par frame ;
// le quaternion de travail est reutilise (par thread) apres identity().
// extractRotatedQuad ne lit que x/y/z/w du quaternion, rien n'est retenu.
@Mixin(SingleQuadParticle.class)
abstract class SingleQuadParticleRotationMixin {
    @Unique
    private static final ThreadLocal<Quaternionf> xaloptimizer$rotation = ThreadLocal.withInitial(Quaternionf::new);

    @Shadow
    protected float roll;

    @Shadow
    protected float oRoll;

    @Shadow
    public abstract SingleQuadParticle.FacingCameraMode getFacingCameraMode();

    @Shadow
    protected abstract void extractRotatedQuad(
            QuadParticleRenderState state, Camera camera, Quaternionf rotation, float partialTick);

    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$reuseRotation(
            QuadParticleRenderState state, Camera camera, float partialTick, CallbackInfo info) {
        if (!XalOptimizer.particleRotationActive()) {
            return;
        }
        Quaternionf rotation = xaloptimizer$rotation.get();
        rotation.identity();
        this.getFacingCameraMode().setRotation(rotation, camera, partialTick);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        }
        this.extractRotatedQuad(state, camera, rotation, partialTick);
        info.cancel();
    }
}
*///?}
