package org.xaltar.xaloptimizer.mixin.chunks;

import it.unimi.dsi.fastutil.ints.IntArrayFIFOQueue;
import java.util.EnumSet;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * {@code VisGraph.floodFill} allouait un {@code EnumSet<Direction>} et un
 * {@code IntArrayFIFOQueue} à chaque appel ; {@code resolve()} enchaîne jusqu'à six
 * remplissages par section (méthode privée, résultat consommé immédiatement par
 * {@code VisibilitySet.add}, file vidée par le BFS). Les deux sont donc réutilisés
 * sur l'instance. Le graphe est construit sur le thread de compilation des sections,
 * chaque {@code VisGraph} n'étant utilisé que par un seul thread.
 */
@Mixin(VisGraph.class)
abstract class VisGraphScratchMixin {
    @Unique
    private IntArrayFIFOQueue xaloptimizer$queue;

    @Unique
    private EnumSet<Direction> xaloptimizer$edges;

    @Redirect(
            method = "floodFill",
            at = @At(value = "INVOKE", target = "Ljava/util/EnumSet;noneOf(Ljava/lang/Class;)Ljava/util/EnumSet;"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private EnumSet<Direction> xaloptimizer$reuseEdges(Class type) {
        if (!XalOptimizer.chunksActive()) {
            return EnumSet.noneOf(type);
        }
        EnumSet<Direction> edges = this.xaloptimizer$edges;
        if (edges == null) {
            edges = EnumSet.noneOf(Direction.class);
            this.xaloptimizer$edges = edges;
        } else {
            edges.clear();
        }
        return edges;
    }

    @Redirect(
            method = "floodFill",
            at = @At(value = "NEW", target = "it/unimi/dsi/fastutil/ints/IntArrayFIFOQueue"))
    private IntArrayFIFOQueue xaloptimizer$reuseQueue() {
        if (!XalOptimizer.chunksActive()) {
            return new IntArrayFIFOQueue();
        }
        IntArrayFIFOQueue queue = this.xaloptimizer$queue;
        if (queue == null) {
            queue = new IntArrayFIFOQueue();
            this.xaloptimizer$queue = queue;
        } else {
            queue.clear();
        }
        return queue;
    }
}
