package org.xaltar.xaloptimizer.mixin.translationTemplate;

import java.util.List;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * Mémorise la décomposition des {@code TranslatableContents} sans argument : la clé
 * de traduction et le repli déterminent entièrement la liste produite (regex +
 * sous-chaînes + {@code ImmutableList}), et la {@code Language} courante fait partie
 * de la clé. HEAD = lecture, RETURN = écriture, le calcul vanilla n'est pas réécrit.
 */
@Mixin(TranslatableContents.class)
abstract class TranslatableContentsDecomposeMixin {
    @Shadow
    @Final
    private String key;

    @Shadow
    @Final
    private String fallback;

    @Shadow
    @Final
    private Object[] args;

    @Shadow
    private Language decomposedWith;

    @Shadow
    private List<FormattedText> decomposedParts;

    @Inject(method = "decompose", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$cachedDecompose(CallbackInfo info) {
        if (this.args.length != 0) {
            return;
        }
        Object cached = XalOptimizer.translationTemplateLookup(this.key, this.fallback);
        if (cached == null) {
            return;
        }
        this.decomposedWith = Language.getInstance();
        this.decomposedParts = castParts(cached);
        info.cancel();
    }

    @Inject(method = "decompose", at = @At("RETURN"))
    private void xaloptimizer$storeDecompose(CallbackInfo info) {
        if (this.args.length != 0) {
            return;
        }
        XalOptimizer.translationTemplateStore(this.key, this.fallback, this.decomposedParts);
    }

    @SuppressWarnings("unchecked")
    private static List<FormattedText> castParts(Object parts) {
        return (List<FormattedText>) parts;
    }
}
