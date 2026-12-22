package org.xaltar.xaloptimizer.mixin.yieldSkip;

import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code BlockableEventLoop.waitForTasks()} fait {@code Thread.yield()} puis
 * {@code LockSupport.parkNanos("waiting for tasks", 100_000)} : le yield avant un
 * park de 100 µs ne sert à rien et provoque un changement de contexte inutile à
 * chaque attente. Méthode et appel identiques sur 1.21.11 → 26.4.
 */
@Mixin(BlockableEventLoop.class)
abstract class BlockableEventLoopYieldMixin {
    @Redirect(
            method = "waitForTasks",
            at = @At(value = "INVOKE", target = "Ljava/lang/Thread;yield()V"))
    private void xaloptimizer$skipYield() {
        // volontairement vide : on laisse le parkNanos faire l'attente
    }
}
