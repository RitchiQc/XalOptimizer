package org.xaltar.xaloptimizer.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.IdentityIntCache;
import org.xaltar.xaloptimizer.feature.TextWidthCache;
import org.xaltar.xaloptimizer.feature.TextWidthFeature;

/** Caches {@link Font#width(String)} results. */
@Mixin(Font.class)
abstract class FontMixin {
    @Inject(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (text == null) {
            return;
        }
        TextWidthFeature feature = XalOptimizer.textWidth();
        if (feature == null || !feature.active()) {
            return;
        }
        TextWidthCache cache = feature.cache();
        if (cache == null) {
            return;
        }
        Integer cached = cache.get(text);
        if (cached != null) {
            feature.recordHit();
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("RETURN"))
    private void xaloptimizer$storeWidth(String text, CallbackInfoReturnable<Integer> cir) {
        if (text == null) {
            return;
        }
        TextWidthFeature feature = XalOptimizer.textWidth();
        if (feature == null || !feature.active()) {
            return;
        }
        TextWidthCache cache = feature.cache();
        if (cache != null) {
            cache.put(text, cir.getReturnValue());
        }
    }

    @Inject(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedSequenceWidth(FormattedCharSequence text, CallbackInfoReturnable<Integer> cir) {
        TextWidthFeature feature = XalOptimizer.textWidth();
        if (feature == null || !feature.active() || text == null) {
            return;
        }
        IdentityIntCache cache = feature.sequenceCache();
        if (cache == null) {
            return;
        }
        int cached = cache.get(this, text);
        if (cached >= 0) {
            feature.recordHit();
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "width(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("RETURN"))
    private void xaloptimizer$storeSequenceWidth(FormattedCharSequence text, CallbackInfoReturnable<Integer> cir) {
        TextWidthFeature feature = XalOptimizer.textWidth();
        if (feature == null || !feature.active() || text == null) {
            return;
        }
        IdentityIntCache cache = feature.sequenceCache();
        if (cache != null) {
            cache.put(this, text, cir.getReturnValue());
        }
    }
}
