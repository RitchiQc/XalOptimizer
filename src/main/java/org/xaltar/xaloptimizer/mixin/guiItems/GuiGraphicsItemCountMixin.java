package org.xaltar.xaloptimizer.mixin.guiItems;

//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.feature.CountStrings;

// renderItemCount appelle String.valueOf(count) pour chaque item et chaque frame :
// on passe par le cache de chaines. Classe 1.21.11 (GuiGraphics -> GuiGraphicsExtractor en 26.1).
@Mixin(GuiGraphics.class)
abstract class GuiGraphicsItemCountMixin {
    @Redirect(
            method = "renderItemCount",
            at = @At(value = "INVOKE", target = "Ljava/lang/String;valueOf(I)Ljava/lang/String;"))
    private String xaloptimizer$countString(int count) {
        return CountStrings.of(count);
    }
}
*///?}
