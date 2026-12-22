package org.xaltar.xaloptimizer.mixin.guiItems;

//? if <26.1 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.feature.FloatFrameCache;

// renderItemCooldown demande le pourcentage de cooldown de chaque item a chaque frame :
// on le memorise pour la frame courante (cle = identite de la pile + partialTick).
@Mixin(GuiGraphics.class)
abstract class GuiGraphicsItemCooldownMixin {
    @Redirect(
            method = "renderItemCooldown",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;getCooldownPercent(Lnet/minecraft/world/item/ItemStack;F)F"))
    private float xaloptimizer$cachedCooldown(ItemCooldowns cooldowns, ItemStack stack, float partialTick) {
        FloatFrameCache cache = XalOptimizer.guiCooldownCache();
        Minecraft client = Minecraft.getInstance();
        if (cache == null || stack == null || client == null) {
            return cooldowns.getCooldownPercent(stack, partialTick);
        }
        long key = FloatFrameCache.key(stack, partialTick);
        long stamp = client.getFrameTimeNs();
        float cached = cache.get(key, stamp);
        if (cached != FloatFrameCache.MISS) {
            return cached;
        }
        float value = cooldowns.getCooldownPercent(stack, partialTick);
        cache.put(key, stamp, value);
        return value;
    }
}
*///?}
