package org.xaltar.xaloptimizer.mixin.particleLight;

import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.ParticleLightCache;

/**
 * Cache la couleur de lumière calculée pour chaque particule (voir
 * {@link org.xaltar.xaloptimizer.feature.ParticleLightFeature}). La cible change
 * selon la version : {@code Particle.getLightColor} (1.21.11), puis
 * {@code getLightCoords} sur 26.1+ avec deux appels différents.
 */
@Mixin(Particle.class)
abstract class ParticleLightMixin {

    //? if <26.1 {
    /*@Redirect(
            method = "getLightColor",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I"))
    private int xaloptimizer$lightColor(net.minecraft.world.level.BlockAndTintGetter getter, BlockPos pos) {
        ParticleLightCache cache = XalOptimizer.particleLightCache();
        if (cache == null) {
            return net.minecraft.client.renderer.LevelRenderer.getLightColor(getter, pos);
        }
        long key = pos.asLong();
        int cached = cache.get(key);
        if (cached != ParticleLightCache.MISS) {
            return cached;
        }
        int value = net.minecraft.client.renderer.LevelRenderer.getLightColor(getter, pos);
        cache.put(key, value);
        return value;
    }
    *///?} else if <26.2 {
    /*@Redirect(
            method = "getLightCoords",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"))
    private int xaloptimizer$lightCoords(net.minecraft.world.level.BlockAndLightGetter getter, BlockPos pos) {
        ParticleLightCache cache = XalOptimizer.particleLightCache();
        if (cache == null) {
            return net.minecraft.client.renderer.LevelRenderer.getLightCoords(getter, pos);
        }
        long key = pos.asLong();
        int cached = cache.get(key);
        if (cached != ParticleLightCache.MISS) {
            return cached;
        }
        int value = net.minecraft.client.renderer.LevelRenderer.getLightCoords(getter, pos);
        cache.put(key, value);
        return value;
    }
    *///?} else {
    @Redirect(
            method = "getLightCoords",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/LightCoordsUtil;getLightCoords(Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/core/BlockPos;)I"))
    private int xaloptimizer$lightCoords(net.minecraft.world.level.BlockAndLightGetter getter, BlockPos pos) {
        ParticleLightCache cache = XalOptimizer.particleLightCache();
        if (cache == null) {
            return net.minecraft.util.LightCoordsUtil.getLightCoords(getter, pos);
        }
        long key = pos.asLong();
        int cached = cache.get(key);
        if (cached != ParticleLightCache.MISS) {
            return cached;
        }
        int value = net.minecraft.util.LightCoordsUtil.getLightCoords(getter, pos);
        cache.put(key, value);
        return value;
    }
    //?}
}
