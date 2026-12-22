package org.xaltar.xaloptimizer.mixin;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;

/** Forwards client ticks and resource reload events to XalOptimizer. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void xaloptimizer$onClientTick(CallbackInfo info) {
        XalOptimizer.onClientTick((Minecraft) (Object) this);
    }

    @Inject(method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;", at = @At("HEAD"))
    private void xaloptimizer$invalidateOnReload(CallbackInfoReturnable<CompletableFuture<Void>> info) {
        XalOptimizer.invalidateTextWidthCache();
        XalOptimizer.invalidatePreparedTextCache();
        XalOptimizer.invalidateTranslationTemplateCache();
    }

    @Inject(method = "updateFontOptions", at = @At("HEAD"))
    private void xaloptimizer$invalidateOnFontOptions(CallbackInfo info) {
        XalOptimizer.invalidateTextWidthCache();
        XalOptimizer.invalidatePreparedTextCache();
    }
}

