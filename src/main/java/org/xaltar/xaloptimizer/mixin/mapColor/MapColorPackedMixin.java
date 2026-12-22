package org.xaltar.xaloptimizer.mixin.mapColor;

import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.PackedColorTable;

/**
 * Table des couleurs de carte : {@code getColorFromPackedId} est appelé par pixel
 * lors des mises à jour de carte ; le résultat ne dépend que de l'octet compact
 * (matériau + luminosité). Remplissage paresseux sur le chemin vanilla (HEAD =
 * lecture, RETURN = écriture). Signal et descripteur identiques 1.21.11 → 26.4.
 */
@Mixin(MapColor.class)
abstract class MapColorPackedMixin {
    @Inject(method = "getColorFromPackedId", at = @At("HEAD"), cancellable = true)
    private static void xaloptimizer$cachedColor(int packedId, CallbackInfoReturnable<Integer> cir) {
        PackedColorTable table = XalOptimizer.mapColorTable();
        if (table == null) {
            return;
        }
        int cached = table.get(packedId);
        if (cached != 0) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getColorFromPackedId", at = @At("RETURN"))
    private static void xaloptimizer$storeColor(int packedId, CallbackInfoReturnable<Integer> cir) {
        PackedColorTable table = XalOptimizer.mapColorTable();
        if (table != null) {
            table.put(packedId, cir.getReturnValue());
        }
    }
}
