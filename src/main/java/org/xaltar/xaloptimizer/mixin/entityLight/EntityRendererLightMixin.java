package org.xaltar.xaloptimizer.mixin.entityLight;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.LightValueCache;

/**
 * {@code EntityRenderer.getPackedLightCoords(Entity, float)} recalcule la lumière
 * de chaque entité à chaque image. La valeur ne change pas au sein d'un tick : on
 * la mémorise par identifiant d'entité (HEAD = lecture, RETURN = écriture), sans
 * jamais reproduire le calcul vanilla — donc aucune dépendance à la version.
 * Nom et signature identiques sur 1.21.11 → 26.4.
 */
@Mixin(EntityRenderer.class)
abstract class EntityRendererLightMixin {
    @Inject(method = "getPackedLightCoords", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedLight(Entity entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.entityLightCache();
        if (cache == null || entity == null) {
            return;
        }
        int cached = cache.get(entity.getId());
        if (cached != LightValueCache.MISS) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getPackedLightCoords", at = @At("RETURN"))
    private void xaloptimizer$storeLight(Entity entity, float partialTick, CallbackInfoReturnable<Integer> cir) {
        LightValueCache cache = XalOptimizer.entityLightCache();
        if (cache == null || entity == null) {
            return;
        }
        cache.put(entity.getId(), cir.getReturnValue());
    }
}
