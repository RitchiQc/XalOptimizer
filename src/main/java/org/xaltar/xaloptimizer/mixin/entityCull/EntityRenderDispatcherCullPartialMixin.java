package org.xaltar.xaloptimizer.mixin.entityCull;

//? if >=26.3 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.FrameBooleanCache;

/**
 * Variante 6 paramètres (26.3+, un {@code partialTick} a été ajouté à
 * {@code shouldRender}) du cache de culling par frame.
 */
@Mixin(EntityRenderDispatcher.class)
abstract class EntityRenderDispatcherCullPartialMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedShouldRender(
            Entity entity, Frustum frustum, double x, double y, double z, float partialTick,
            CallbackInfoReturnable<Boolean> cir) {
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
            Entity entity, Frustum frustum, double x, double y, double z, float partialTick,
            CallbackInfoReturnable<Boolean> cir) {
        FrameBooleanCache cache = XalOptimizer.entityCullCache();
        Minecraft client = Minecraft.getInstance();
        if (cache == null || entity == null || client == null) {
            return;
        }
        cache.put(entity.getId(), client.getFrameTimeNs(), cir.getReturnValue());
    }
}
//?}
