package org.xaltar.xaloptimizer.mixin.models;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * {@code ModelPart.translateAndRotate} (identique 1.21.11 → 26.4) construisait
 * {@code new Quaternionf().rotationZYX(zRot, yRot, xRot)} pour chaque partie en
 * rotation et chaque frame. Le quaternion de travail est réutilisé par thread ;
 * {@code PoseStack.mulPose}/{@code rotate} le multiplie immédiatement dans la pose
 * sans le retenir. Le renommage {@code mulPose} → {@code rotate} date de 26.3.
 */
@Mixin(ModelPart.class)
abstract class ModelPartMixin {
    @Unique
    private static final ThreadLocal<Quaternionf> xaloptimizer$rotation = ThreadLocal.withInitial(Quaternionf::new);

    @Shadow
    public float x;

    @Shadow
    public float y;

    @Shadow
    public float z;

    @Shadow
    public float xRot;

    @Shadow
    public float yRot;

    @Shadow
    public float zRot;

    @Shadow
    public float xScale;

    @Shadow
    public float yScale;

    @Shadow
    public float zScale;

    @Inject(method = "translateAndRotate", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$reuseRotation(PoseStack poseStack, CallbackInfo info) {
        if (!XalOptimizer.modelsActive()) {
            return;
        }
        poseStack.translate(this.x / 16.0F, this.y / 16.0F, this.z / 16.0F);
        if (this.xRot != 0.0F || this.yRot != 0.0F || this.zRot != 0.0F) {
            Quaternionf rotation = xaloptimizer$rotation.get();
            rotation.rotationZYX(this.zRot, this.yRot, this.xRot);
            //? if >=26.3 {
            poseStack.rotate(rotation);
            //?} else {
            /*poseStack.mulPose(rotation);
            *///?}
        }
        if (this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F) {
            poseStack.scale(this.xScale, this.yScale, this.zScale);
        }
        info.cancel();
    }
}
