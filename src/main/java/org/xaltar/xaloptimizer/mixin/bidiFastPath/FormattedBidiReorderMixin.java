package org.xaltar.xaloptimizer.mixin.bidiFastPath;

import java.util.Optional;
import net.minecraft.client.resources.language.FormattedBidiReorder;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.StringDecomposer;
import net.minecraft.util.Unit;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.BidiFastPath;
import org.xaltar.xaloptimizer.feature.BidiFastPathFeature;

/**
 * Chemin rapide LTR de {@code FormattedBidiReorder.reorder} : vanilla construit un
 * {@code SubStringSource} et un {@code Bidi} ICU (puis parcourt les runs et compose
 * une liste) pour chaque texte, y compris en langue LTR sans aucun caractère de
 * droite à gauche. Ici, si la langue n'est pas RTL et que le texte ne contient
 * aucun caractère bidi, la séquence est produite directement par
 * {@code StringDecomposer.iterateFormatted} (même chemin que {@code Language} par
 * défaut). Sinon le calcul vanilla reste inchangé.
 */
@Mixin(FormattedBidiReorder.class)
abstract class FormattedBidiReorderMixin {
    @Unique
    private static final ThreadLocal<boolean[]> xaloptimizer$rtl = ThreadLocal.withInitial(() -> new boolean[1]);

    @Inject(method = "reorder", at = @At("HEAD"), cancellable = true)
    private static void xaloptimizer$ltrFastPath(
            FormattedText text, boolean rightToLeft, CallbackInfoReturnable<FormattedCharSequence> cir) {
        BidiFastPathFeature feature = XalOptimizer.bidiFastPath();
        if (feature == null || !feature.active() || rightToLeft || text == null) {
            return;
        }
        boolean[] rtl = xaloptimizer$rtl.get();
        rtl[0] = false;
        //? if >=26.4 {
        text.visit((style, string) -> {
            if (BidiFastPath.requiresBidi(string)) {
                rtl[0] = true;
                return FormattedText.STOP_ITERATION;
            }
            return Optional.<Unit>empty();
        }, Unit.INSTANCE, Style.EMPTY);
        //?} else {
        /*text.visit((style, string) -> {
            if (BidiFastPath.requiresBidi(string)) {
                rtl[0] = true;
                return FormattedText.STOP_ITERATION;
            }
            return Optional.<Unit>empty();
        }, Style.EMPTY);
        *///?}
        if (rtl[0]) {
            return;
        }
        //? if >=26.4 {
        cir.setReturnValue(sink -> text.visit(
                (style, string) -> StringDecomposer.iterateFormatted(string, style, sink)
                        ? Optional.<Unit>empty()
                        : FormattedText.STOP_ITERATION,
                Unit.INSTANCE,
                Style.EMPTY).isPresent());
        //?} else {
        /*cir.setReturnValue(sink -> text.visit(
                (style, string) -> StringDecomposer.iterateFormatted(string, style, sink)
                        ? Optional.<Unit>empty()
                        : FormattedText.STOP_ITERATION,
                Style.EMPTY).isPresent());
        *///?}
    }
}
