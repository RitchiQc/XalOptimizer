package org.xaltar.xaloptimizer.mixin.blockEntities;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.DistanceCull;

/**
 * {@code BlockEntityRenderer.shouldRender(T, Vec3)} (méthode par défaut, identique
 * 1.21.11 → 26.4) construisait {@code Vec3.atCenterOf(blockPos)} pour chaque block
 * entity et chaque frame. Le test est fait ici sans allocation, à l'identique :
 * centre du bloc (+0,5) puis distance au carré strictement inférieure à la portée.
 */
@Mixin(BlockEntityRenderer.class)
interface BlockEntityRendererCullMixin {
    @Shadow
    int getViewDistance();

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$allocFreeDistance(
            BlockEntity blockEntity, Vec3 cameraPos, CallbackInfoReturnable<Boolean> cir) {
        if (!XalOptimizer.blockEntitiesActive() || blockEntity == null || cameraPos == null) {
            return;
        }
        BlockPos pos = blockEntity.getBlockPos();
        cir.setReturnValue(DistanceCull.closerThan(
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                cameraPos.x,
                cameraPos.y,
                cameraPos.z,
                this.getViewDistance()));
    }
}
