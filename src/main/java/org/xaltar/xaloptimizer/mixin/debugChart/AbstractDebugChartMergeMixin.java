package org.xaltar.xaloptimizer.mixin.debugChart;

//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debugchart.AbstractDebugChart;
import net.minecraft.client.gui.components.debugchart.TpsDebugChart;
import net.minecraft.util.debugchart.SampleStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.ChartBarMerger;

// Variante 1.21.11 : drawChart(GuiGraphics, x, height) appelle drawDimensions par
// colonne ; les colonnes adjacentes identiques sont fusionnees en un seul fill.
// TpsDebugChart empile des segments par-dessus la barre principale : pas de fusion.
@Mixin(AbstractDebugChart.class)
abstract class AbstractDebugChartMergeMixin {
    @Shadow
    @Final
    protected SampleStorage sampleStorage;

    @Unique
    private final ChartBarMerger xaloptimizer$merger = new ChartBarMerger();

    @Unique
    private int xaloptimizer$lastIndex = -1;

    @Shadow
    protected abstract int getSampleHeight(double value);

    @Shadow
    protected abstract int getSampleColor(long value);

    @Shadow
    protected abstract void drawDimensions(GuiGraphics graphics, int guiHeight, int x, int index);

    @Inject(method = "drawChart", at = @At("HEAD"))
    private void xaloptimizer$beginMerge(GuiGraphics graphics, int x, int height, CallbackInfo info) {
        this.xaloptimizer$merger.reset();
        this.xaloptimizer$lastIndex = XalOptimizer.debugChartActive() ? xaloptimizer$computeLastIndex(height) : -1;
    }

    @Redirect(
            method = "drawChart",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debugchart/AbstractDebugChart;drawDimensions(Lnet/minecraft/client/gui/GuiGraphics;III)V"))
    private void xaloptimizer$mergeColumns(
            AbstractDebugChart chart, GuiGraphics graphics, int guiHeight, int x, int index) {
        if (this.xaloptimizer$lastIndex < 0 || ((Object) this) instanceof TpsDebugChart) {
            this.drawDimensions(graphics, guiHeight, x, index);
            return;
        }
        long value = this.sampleStorage.get(index);
        int top = guiHeight - this.getSampleHeight((double) value);
        int color = this.getSampleColor(value);
        ChartBarMerger merger = this.xaloptimizer$merger;
        if (!merger.extend(x, top, color)) {
            xaloptimizer$flush(graphics, merger, guiHeight);
            merger.start(x, top, color);
        }
        if (index == this.xaloptimizer$lastIndex) {
            xaloptimizer$flush(graphics, merger, guiHeight);
        }
    }

    @Unique
    private int xaloptimizer$computeLastIndex(int height) {
        int start = Math.max(0, this.sampleStorage.capacity() - (height - 2));
        int count = this.sampleStorage.size() - start;
        return count > 0 ? start + count - 1 : -1;
    }

    @Unique
    private void xaloptimizer$flush(GuiGraphics graphics, ChartBarMerger merger, int guiHeight) {
        if (!merger.pending()) {
            return;
        }
        graphics.fill(merger.startX(), merger.top(), merger.endX() + 1, guiHeight, merger.color());
        merger.reset();
    }
}
*///?}
