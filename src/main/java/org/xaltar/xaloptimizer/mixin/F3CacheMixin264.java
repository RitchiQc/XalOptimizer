package org.xaltar.xaloptimizer.mixin;

//? if >=26.4 {
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugCustomRenderer;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.F3CacheFeature;
import org.xaltar.xaloptimizer.feature.F3EntryCache;

/** Replays cached debug entry outputs between refreshes (Minecraft 26.4+). */
@Mixin(DebugScreenOverlay.class)
abstract class F3CacheMixin264 {
    @Unique
    private final F3EntryCache<RecordingDisplayer> xaloptimizer$cache = new F3EntryCache<>();

    @Redirect(
            method = "extractRenderState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntry;display(Lnet/minecraft/client/gui/components/debug/DebugScreenDisplayer;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/chunk/LevelChunk;Lnet/minecraft/world/level/chunk/LevelChunk;)V"))
    private void xaloptimizer$display(
            DebugScreenEntry entry,
            DebugScreenDisplayer displayer,
            Level level,
            LevelChunk clientChunk,
            LevelChunk serverChunk) {
        F3CacheFeature feature = XalOptimizer.f3Cache();
        Minecraft minecraft = Minecraft.getInstance();
        if (feature == null || !feature.active() || minecraft == null) {
            entry.display(displayer, level, clientChunk, serverChunk);
            return;
        }
        DebugScreenEntryList entries = minecraft.debugEntries;
        long now = System.nanoTime();
        long version = entries.getCurrentlyEnabledVersion();
        if (xaloptimizer$cache.isFreshCycle(now, feature.intervalNanos(), version)) {
            RecordingDisplayer recording = xaloptimizer$cache.get(entry);
            if (recording != null) {
                recording.replay(displayer);
                feature.recordCacheHit();
                return;
            }
        }
        RecordingDisplayer recorder = new RecordingDisplayer(displayer);
        entry.display(recorder, level, clientChunk, serverChunk);
        xaloptimizer$cache.put(entry, recorder);
    }

    @Unique
    private static final class RecordingDisplayer implements DebugScreenDisplayer {
        private final DebugScreenDisplayer delegate;
        private final List<Consumer<DebugScreenDisplayer>> actions = new ArrayList<>();

        private RecordingDisplayer(DebugScreenDisplayer delegate) {
            this.delegate = delegate;
        }

        private void replay(DebugScreenDisplayer target) {
            for (Consumer<DebugScreenDisplayer> action : actions) {
                action.accept(target);
            }
        }

        @Override
        public void addPriorityLine(String line) {
            actions.add(target -> target.addPriorityLine(line));
            delegate.addPriorityLine(line);
        }

        @Override
        public void addToGroup(DebugGroup group, Collection<String> lines) {
            List<String> copy = List.copyOf(lines);
            actions.add(target -> target.addToGroup(group, copy));
            delegate.addToGroup(group, copy);
        }

        @Override
        public void addToGroup(DebugGroup group, String line) {
            actions.add(target -> target.addToGroup(group, line));
            delegate.addToGroup(group, line);
        }

        @Override
        public void addFactToGroup(DebugGroup group, String name, Consumer<DebugFact> fact) {
            actions.add(target -> target.addFactToGroup(group, name, fact));
            delegate.addFactToGroup(group, name, fact);
        }

        @Override
        public void addToGroup(DebugGroup group, DebugCustomRenderer renderer) {
            actions.add(target -> target.addToGroup(group, renderer));
            delegate.addToGroup(group, renderer);
        }
    }
}
//?} else {
/*class F3CacheMixin264 {
    private F3CacheMixin264() {
    }
}
*///?}
