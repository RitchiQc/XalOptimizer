package org.xaltar.xaloptimizer.mixin.avatarScore;

//? if >=26.1 {
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.AvatarScoreCache;

/**
 * Variante 26.1+ : {@code belowNameDisplay} est remontée dans {@code Entity} et
 * reconstruit un composant par entité et par frame.
 */
@Mixin(Entity.class)
abstract class EntityScoreMixin {
    @Inject(method = "belowNameDisplay", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedScoreDisplay(CallbackInfoReturnable<Component> cir) {
        AvatarScoreCache cache = XalOptimizer.avatarScoreCache();
        if (cache == null) {
            return;
        }
        Entity self = (Entity) (Object) this;
        Scoreboard scoreboard = self.level().getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective == null) {
            return;
        }
        ReadOnlyScoreInfo info = scoreboard.getPlayerScoreInfo(self, objective);
        if (info == null) {
            return;
        }
        NumberFormat format = objective.numberFormatOrDefault(StyledFormat.NO_STYLE);
        Object cached = cache.get(self.getId(), objective, info.value(), format, objective.getDisplayName());
        if (cached != null) {
            cir.setReturnValue((Component) cached);
        }
    }

    @Inject(method = "belowNameDisplay", at = @At("RETURN"))
    private void xaloptimizer$storeScoreDisplay(CallbackInfoReturnable<Component> cir) {
        AvatarScoreCache cache = XalOptimizer.avatarScoreCache();
        Component result = cir.getReturnValue();
        if (cache == null || result == null) {
            return;
        }
        Entity self = (Entity) (Object) this;
        Scoreboard scoreboard = self.level().getScoreboard();
        Objective objective = scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME);
        if (objective == null) {
            return;
        }
        ReadOnlyScoreInfo info = scoreboard.getPlayerScoreInfo(self, objective);
        if (info == null) {
            return;
        }
        NumberFormat format = objective.numberFormatOrDefault(StyledFormat.NO_STYLE);
        cache.put(self.getId(), objective, info.value(), format, objective.getDisplayName(), result);
    }
}
//?}
