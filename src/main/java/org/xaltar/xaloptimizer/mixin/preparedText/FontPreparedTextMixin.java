package org.xaltar.xaloptimizer.mixin.preparedText;

import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.PreparedTextCache;
import org.xaltar.xaloptimizer.feature.PreparedTextFeature;

/**
 * Mémorise {@code Font.prepareText} (variantes {@code String} et
 * {@code FormattedCharSequence}) entre les frames : le texte préparé ne dépend que
 * de la séquence, de la position, des couleurs et des drapeaux. Le résultat vanilla
 * n'est jamais réécrit (HEAD = lecture, RETURN = écriture), seule la clé distingue
 * les appels. Signatures identiques 1.21.11 → 26.4.
 */
@Mixin(Font.class)
abstract class FontPreparedTextMixin {
    @Inject(
            method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            cancellable = true)
    private void xaloptimizer$cachedString(
            String text, float x, float y, int color, boolean dropShadow, int backgroundColor,
            CallbackInfoReturnable<Font.PreparedText> cir) {
        PreparedTextFeature feature = XalOptimizer.preparedText();
        if (feature == null || text == null) {
            return;
        }
        PreparedTextCache<Object> cache = feature.stringCache();
        if (cache == null) {
            return;
        }
        long hi = xaloptimizer$packFloats(x, y);
        long lo = xaloptimizer$packInts(color, backgroundColor);
        Object cached = cache.get(this, text, hi, lo, dropShadow ? 1 : 0);
        if (cached != null) {
            cir.setReturnValue((Font.PreparedText) cached);
        }
    }

    @Inject(
            method = "prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("RETURN"))
    private void xaloptimizer$storeString(
            String text, float x, float y, int color, boolean dropShadow, int backgroundColor,
            CallbackInfoReturnable<Font.PreparedText> cir) {
        PreparedTextFeature feature = XalOptimizer.preparedText();
        if (feature == null || text == null) {
            return;
        }
        PreparedTextCache<Object> cache = feature.stringCache();
        if (cache != null) {
            cache.put(this, text, xaloptimizer$packFloats(x, y), xaloptimizer$packInts(color, backgroundColor),
                    dropShadow ? 1 : 0, cir.getReturnValue());
        }
    }

    @Inject(
            method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("HEAD"),
            cancellable = true)
    private void xaloptimizer$cachedSequence(
            FormattedCharSequence text, float x, float y, int color, boolean dropShadow, boolean includeEmpty,
            int backgroundColor, CallbackInfoReturnable<Font.PreparedText> cir) {
        PreparedTextFeature feature = XalOptimizer.preparedText();
        if (feature == null || text == null) {
            return;
        }
        PreparedTextCache<Object> cache = feature.sequenceCache();
        if (cache == null) {
            return;
        }
        long hi = xaloptimizer$packFloats(x, y);
        long lo = xaloptimizer$packInts(color, backgroundColor);
        Object cached = cache.get(this, text, hi, lo, (dropShadow ? 1 : 0) | (includeEmpty ? 2 : 0));
        if (cached != null) {
            cir.setReturnValue((Font.PreparedText) cached);
        }
    }

    @Inject(
            method = "prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;",
            at = @At("RETURN"))
    private void xaloptimizer$storeSequence(
            FormattedCharSequence text, float x, float y, int color, boolean dropShadow, boolean includeEmpty,
            int backgroundColor, CallbackInfoReturnable<Font.PreparedText> cir) {
        PreparedTextFeature feature = XalOptimizer.preparedText();
        if (feature == null || text == null) {
            return;
        }
        PreparedTextCache<Object> cache = feature.sequenceCache();
        if (cache != null) {
            cache.put(this, text, xaloptimizer$packFloats(x, y), xaloptimizer$packInts(color, backgroundColor),
                    (dropShadow ? 1 : 0) | (includeEmpty ? 2 : 0), cir.getReturnValue());
        }
    }

    @Unique
    private static long xaloptimizer$packFloats(float x, float y) {
        return ((long) Float.floatToRawIntBits(x) << 32) | (Float.floatToRawIntBits(y) & 0xFFFFFFFFL);
    }

    @Unique
    private static long xaloptimizer$packInts(int first, int second) {
        return ((long) first << 32) | (second & 0xFFFFFFFFL);
    }
}
