package org.xaltar.xaloptimizer.mixin.entityCull;

//? if <26.3 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.FrameBooleanCache;

// shouldRender est appele deux fois par entite et par frame (ombres + rendu
// principal) ; le resultat ne change pas dans une frame, on le memorise avec le
// tampon getFrameTimeNs(). Signature 5 parametres : 1.21.11, 26.1, 26.2.
@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherCullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedShouldRender(
            Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        FrameBooleanCache cache = XalOptimizer.entityCullCache();
        Minecraft client = Minecraft.getInstance();
        if (cache == null || entity == null || client == null) {
            return;
        }
        int cached = cache.get(entity.getId(), client.getFrameTimeNs());
        if (cached >= 0) {
            cir.setReturnValue(cached == 1);
        }
    }

    @Inject(method = "shouldRender", at = @At("RETURN"))
    private void xaloptimizer$storeShouldRender(
            Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        FrameBooleanCache cache = XalOptimizer.entityCullCache();
        Minecraft client = Minecraft.getInstance();
        if (cache == null || entity == null || client == null) {
            return;
        }
        cache.put(entity.getId(), client.getFrameTimeNs(), cir.getReturnValue());
    }
}
*///?}
