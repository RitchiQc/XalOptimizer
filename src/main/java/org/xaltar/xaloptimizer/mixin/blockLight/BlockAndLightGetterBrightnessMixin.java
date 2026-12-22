package org.xaltar.xaloptimizer.mixin.blockLight;

//? if >=26.1 {
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.LightLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.LightValueCache;

/**
 * Cache de luminosité par bloc pour 26.1+ : {@code BlockAndLightGetter} (ex
 * {@code BlockAndTintGetter}) porte la méthode par défaut {@code getBrightness}
 * traversée par toutes les lectures de lumière par bloc. Résultat mémorisé par
 * (position, couche) pendant un tick via HEAD/RETURN, sans réécrire le calcul vanilla.
 */
@Mixin(BlockAndLightGetter.class)
interface BlockAndLightGetterBrightnessMixin {
    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedBrightness(LightLayer layer, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.blockLightCache();
        if (cache == null || pos == null) {
            return;
        }
        long key = (pos.asLong() << 1) | (layer == null ? 0L : layer.ordinal());
        int cached = cache.get(key);
        if (cached != LightValueCache.MISS) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getBrightness", at = @At("RETURN"))
    private void xaloptimizer$storeBrightness(LightLayer layer, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.blockLightCache();
        if (cache == null || pos == null) {
            return;
        }
        long key = (pos.asLong() << 1) | (layer == null ? 0L : layer.ordinal());
        cache.put(key, cir.getReturnValue());
    }

    @Inject(method = "getRawBrightness", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedRawBrightness(BlockPos pos, int ambient, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.blockLightCache();
        if (cache == null || pos == null) {
            return;
        }
        int cached = cache.get(xaloptimizer$rawKey(pos, ambient));
        if (cached != LightValueCache.MISS) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getRawBrightness", at = @At("RETURN"))
    private void xaloptimizer$storeRawBrightness(BlockPos pos, int ambient, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.blockLightCache();
        if (cache == null || pos == null) {
            return;
        }
        cache.put(xaloptimizer$rawKey(pos, ambient), cir.getReturnValue());
    }

    private static long xaloptimizer$rawKey(BlockPos pos, int ambient) {
        // Bit de poids fort à 1 : espace de clés distinct de getBrightness.
        return Long.MIN_VALUE | (pos.asLong() << 8) | (ambient & 0xFFL);
    }
}
//?}
