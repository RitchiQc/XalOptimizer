package org.xaltar.xaloptimizer.mixin.guiItems;

//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.feature.CountStrings;

/**
 * Équivalent 26.1+ de {@link GuiGraphicsItemCountMixin} : {@code itemCount} appelle
 * {@code String.valueOf(count)} pour chaque item et chaque frame.
 */
@Mixin(GuiGraphicsExtractor.class)
abstract class GuiGraphicsExtractorItemCountMixin {
    @Redirect(
            method = "itemCount",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;valueOf(I)Ljava/lang/String;"))
    private String xaloptimizer$countString(int count) {
        return CountStrings.of(count);
    }
}
//?}
