package org.xaltar.xaloptimizer.mixin.particleCollision;

//? if >=26.2 {
import java.util.List;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.AirSweep;

/**
 * Variante 26.2+ : {@code Particle.move} appelle la surcharge
 * {@code collideBoundingBox(CollisionContext, Vec3, AABB, Level, List)}.
 * Si tout le volume balayé est de l'air, aucune forme ne peut interrompre le
 * déplacement : le vecteur d'origine est renvoyé sans aucune allocation.
 */
@Mixin(Particle.class)
abstract class ParticleMove262Mixin {
    @Unique
    private static final ThreadLocal<BlockPos.MutableBlockPos> xaloptimizer$cursor =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    @Redirect(
            method = "move",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;collideBoundingBox(Lnet/minecraft/world/phys/shapes/CollisionContext;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Lnet/minecraft/world/level/Level;Ljava/util/List;)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 xaloptimizer$skipAirCollision(
            CollisionContext context, Vec3 movement, AABB box, Level level, List<VoxelShape> shapes) {
        if (XalOptimizer.particleCollisionActive() && xaloptimizer$allAir(level, box, movement)) {
            return movement;
        }
        return Entity.collideBoundingBox(context, movement, box, level, shapes);
    }

    @Unique
    private static boolean xaloptimizer$allAir(Level level, AABB box, Vec3 movement) {
        int minX = AirSweep.minBound(box.minX, movement.x);
        int minY = AirSweep.minBound(box.minY, movement.y);
        int minZ = AirSweep.minBound(box.minZ, movement.z);
        int maxX = AirSweep.maxBound(box.maxX, movement.x);
        int maxY = AirSweep.maxBound(box.maxY, movement.y);
        int maxZ = AirSweep.maxBound(box.maxZ, movement.z);
        if (AirSweep.volume(minX, minY, minZ, maxX, maxY, maxZ) > 27) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = xaloptimizer$cursor.get();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (!level.getBlockState(cursor.set(x, y, z)).isAir()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
//?}
