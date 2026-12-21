package org.xaltar.xaloptimizer.mixin;

import java.util.List;
//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Calls the private debug line renderer of {@link DebugScreenOverlay}. */
@Mixin(DebugScreenOverlay.class)
interface DebugScreenOverlayInvoker {
    //? if <26.1 {
    /*@Invoker("renderLines")
    void xaloptimizer$renderLines(GuiGraphics graphics, List<String> lines, boolean rightSide);
    *///?}
    //? if >=26.1 && <26.3 {
    /*@Invoker("extractLines")
    void xaloptimizer$renderLines(GuiGraphicsExtractor graphics, List<String> lines, boolean rightSide);
    *///?}
    //? if >=26.3 {
    @Invoker("extractLines")
    void xaloptimizer$renderLines(GuiGraphicsExtractor graphics, List<String> lines, boolean rightSide, int extra);
    //?}
}
