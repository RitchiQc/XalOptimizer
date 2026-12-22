package org.xaltar.xaloptimizer.mixin.preparedText;

//? if >=26.1 {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.PreparedTextFeature;
import org.xaltar.xaloptimizer.feature.VisualOrderCache;

/**
 * Variante 26.1+ ({@code GuiGraphicsExtractor.text}) du cache d'ordre visuel des
 * chaînes dessinées.
 */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorTextMixin {
    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$memoVisualOrder(
            Font font, String text, int x, int y, int color, boolean dropShadow, CallbackInfo info) {
        PreparedTextFeature feature = XalOptimizer.preparedText();
        if (feature == null || text == null) {
            return;
        }
        VisualOrderCache cache = feature.visualOrderCache();
        if (cache == null) {
            return;
        }
        Object sequence = cache.get(text);
        if (sequence == null) {
            sequence = Language.getInstance().getVisualOrder(FormattedText.of(text));
            cache.put(text, sequence);
        }
        ((GuiGraphicsExtractor) (Object) this)
                .text(font, (FormattedCharSequence) sequence, x, y, color, dropShadow);
        info.cancel();
    }
}
//?}
