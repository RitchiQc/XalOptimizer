package org.xaltar.xaloptimizer.mixin.textSplitter;

import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.text.TailWidthSink;
import org.xaltar.xaloptimizer.text.WidthLimitedSink;

/**
 * {@code StringSplitter.stringWidth(FormattedCharSequence)} alloue un
 * {@code MutableFloat} et un lambda {@code FormattedCharSink} à chaque appel.
 * On réutilise un sink unique et un champ de largeur : même calcul (le style passe
 * toujours par {@code widthProvider.getWidth(codepoint, style)}), zéro allocation.
 * API identique sur 1.21.11 et 26.4.
 */
@Mixin(StringSplitter.class)
abstract class StringSplitterWidthMixin {
    @Shadow
    @Final
    private StringSplitter.WidthProvider widthProvider;

    @Unique
    private float xaloptimizer$width;

    @Unique
    private final FormattedCharSink xaloptimizer$sink = (index, style, codepoint) -> {
        xaloptimizer$width += widthProvider.getWidth(codepoint, style);
        return true;
    };

    @Unique
    private final WidthLimitedSink xaloptimizer$limited = new WidthLimitedSink();

    @Unique
    private final TailWidthSink xaloptimizer$tail = new TailWidthSink();

    @Inject(method = "plainTailByWidth", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$plainTailByWidth(String text, int width, Style style, CallbackInfoReturnable<String> cir) {
        xaloptimizer$tail.reset(widthProvider, (float) width, text.length());
        StringDecomposer.iterateBackwards(text, style, xaloptimizer$tail);
        cir.setReturnValue(text.substring(xaloptimizer$tail.index()));
    }

    @Inject(method = "plainIndexAtWidth", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$plainIndexAtWidth(String text, int width, Style style, CallbackInfoReturnable<Integer> cir) {
        xaloptimizer$limited.reset(widthProvider, (float) width);
        StringDecomposer.iterate(text, style, xaloptimizer$limited);
        cir.setReturnValue(xaloptimizer$limited.position());
    }

    @Inject(method = "stringWidth(Lnet/minecraft/util/FormattedCharSequence;)F", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$stringWidth(FormattedCharSequence text, CallbackInfoReturnable<Float> cir) {
        xaloptimizer$width = 0.0F;
        text.accept(xaloptimizer$sink);
        cir.setReturnValue(xaloptimizer$width);
    }

    @Inject(
            method = "stringWidth(Lnet/minecraft/network/chat/FormattedText;)F",
            at = @At("HEAD"),
            cancellable = true)
    private void xaloptimizer$formattedTextWidth(FormattedText text, CallbackInfoReturnable<Float> cir) {
        xaloptimizer$width = 0.0F;
        StringDecomposer.iterateFormatted(text, Style.EMPTY, xaloptimizer$sink);
        cir.setReturnValue(xaloptimizer$width);
    }

    @Inject(method = "stringWidth(Ljava/lang/String;)F", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$plainTextWidth(String text, CallbackInfoReturnable<Float> cir) {
        if (text == null) {
            cir.setReturnValue(0.0F);
            return;
        }
        xaloptimizer$width = 0.0F;
        StringDecomposer.iterateFormatted(text, Style.EMPTY, xaloptimizer$sink);
        cir.setReturnValue(xaloptimizer$width);
    }
}
