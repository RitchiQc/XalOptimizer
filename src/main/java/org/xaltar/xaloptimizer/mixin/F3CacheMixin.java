package org.xaltar.xaloptimizer.mixin;

import java.util.Collection;
import java.util.List;
//? if <26.1 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?}
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.F3CacheFeature;
import org.xaltar.xaloptimizer.feature.F3LineCache;

/** Skips F3 entry computation between cache refreshes (Minecraft 1.21.11 to 26.3). */
@Mixin(DebugScreenOverlay.class)
abstract class F3CacheMixin {
    @Unique
    private final F3LineCache xaloptimizer$cache = new F3LineCache();

    @Unique
    private boolean xaloptimizer$usingCache;

    //? if <26.1 {
    /*@Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;getCurrentlyEnabled()Ljava/util/Collection;"))
    *///?}
    //? if >=26.1 {
    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;getCurrentlyEnabled()Ljava/util/Collection;"))
    //?}
    private Collection<?> xaloptimizer$skipEntries(DebugScreenEntryList entries) {
        F3CacheFeature feature = XalOptimizer.f3Cache();
        if (feature == null || !feature.active()) {
            xaloptimizer$usingCache = false;
            return entries.getCurrentlyEnabled();
        }
        long now = System.nanoTime();
        long version = entries.getCurrentlyEnabledVersion();
        if (xaloptimizer$cache.isValid(now, feature.intervalNanos(), version)) {
            xaloptimizer$usingCache = true;
            feature.recordCacheHit();
            return List.of();
        }
        xaloptimizer$usingCache = false;
        xaloptimizer$cache.beginRefresh(now, version);
        return entries.getCurrentlyEnabled();
    }

    //? if <26.1 {
    /*@Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;renderLines(Lnet/minecraft/client/gui/GuiGraphics;Ljava/util/List;Z)V"))
    private void xaloptimizer$renderLines(
            DebugScreenOverlay overlay, GuiGraphics graphics, List<String> lines, boolean rightSide) {
        List<String> toRender = xaloptimizer$selectLines(lines, rightSide);
        ((DebugScreenOverlayInvoker) (Object) overlay).xaloptimizer$renderLines(graphics, toRender, rightSide);
    }
    *///?}
    //? if >=26.1 && <26.3 {
    /*@Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;extractLines(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/util/List;Z)V"))
    private void xaloptimizer$extractLines(
            DebugScreenOverlay overlay,
            GuiGraphicsExtractor graphics,
            List<String> lines,
            boolean rightSide) {
        List<String> toRender = xaloptimizer$selectLines(lines, rightSide);
        ((DebugScreenOverlayInvoker) (Object) overlay).xaloptimizer$renderLines(graphics, toRender, rightSide);
    }
    *///?}
    //? if >=26.3 {
    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;extractLines(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/util/List;ZI)V"))
    private void xaloptimizer$extractLines(
            DebugScreenOverlay overlay,
            GuiGraphicsExtractor graphics,
            List<String> lines,
            boolean rightSide,
            int extra) {
        List<String> toRender = xaloptimizer$selectLines(lines, rightSide);
        ((DebugScreenOverlayInvoker) (Object) overlay).xaloptimizer$renderLines(graphics, toRender, rightSide, extra);
    }
    //?}

    @Unique
    private List<String> xaloptimizer$selectLines(List<String> lines, boolean rightSide) {
        F3LineCache.Side side = rightSide ? F3LineCache.Side.SECONDARY : F3LineCache.Side.PRIMARY;
        if (xaloptimizer$usingCache) {
            return xaloptimizer$cache.get(side);
        }
        xaloptimizer$cache.capture(side, lines);
        return lines;
    }
}
