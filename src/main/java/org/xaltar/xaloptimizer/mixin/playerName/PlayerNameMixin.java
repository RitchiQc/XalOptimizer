package org.xaltar.xaloptimizer.mixin.playerName;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.PlayerNameCache;

/**
 * {@code Player.getName()} allouait un {@code Component.literal(nom)} à chaque appel
 * (une fois par joueur et par frame pour les nametags et la tab list). Le composant
 * est mémorisé par joueur ; {@code PlayerTeam.formatNameForTeam} en fait une copie
 * avant toute décoration. Signature identique 1.21.11 → 26.4.
 */
@Mixin(Player.class)
abstract class PlayerNameMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedName(CallbackInfoReturnable<Component> cir) {
        PlayerNameCache cache = XalOptimizer.playerNameCache();
        if (cache == null) {
            return;
        }
        Player self = (Player) (Object) this;
        String profileName = self.getGameProfile().name();
        Object cached = cache.get(self.getId(), profileName);
        if (cached != null) {
            cir.setReturnValue((Component) cached);
        }
    }

    @Inject(method = "getName", at = @At("RETURN"))
    private void xaloptimizer$storeName(CallbackInfoReturnable<Component> cir) {
        PlayerNameCache cache = XalOptimizer.playerNameCache();
        Component result = cir.getReturnValue();
        if (cache == null || result == null) {
            return;
        }
        Player self = (Player) (Object) this;
        cache.put(self.getId(), self.getGameProfile().name(), result);
    }
}
