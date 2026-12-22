package org.xaltar.xaloptimizer.mixin.preparedText;

//? if <26.1 {
/*import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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

// Chaque drawString(String) recree FormattedText.of + l'ordre visuel (Bidi ICU) puis
// une nouvelle FormattedCharSequence, ce qui rend le cache de prepareText inoperant.
// La sequence est memorisee par contenu de chaine et rejouee sur la surcharge
// FormattedCharSequence.
@Mixin(GuiGraphics.class)
abstract class GuiGraphicsTextMixin {
    @Inject(method = "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V", at = @At("HEAD"), cancellable = true)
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
        ((GuiGraphics) (Object) this).drawString(font, (FormattedCharSequence) sequence, x, y, color, dropShadow);
        info.cancel();
    }
}
*///?}
