package org.xaltar.xaloptimizer.mixin.startup;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import net.minecraft.locale.Language;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;

/**
 * {@code Language.loadFromJson(InputStream, BiConsumer)} (identique 1.21.11 → 26.4)
 * applique {@code UNSUPPORTED_FORMAT_PATTERN.matcher(valeur).replaceAll("%$1s")} à
 * <b>chaque</b> entrée de traduction (des milliers par fichier de langue, à chaque
 * démarrage et rechargement de ressources). Seules les valeurs contenant un
 * {@code %} peuvent être modifiées : le motif et le remplacement sont reproduits à
 * l'identique (même regex {@code %(\d+$)?[\d.]*[df]}).
 */
@Mixin(Language.class)
abstract class LanguageLoadMixin {
    @Unique
    private static final Gson xaloptimizer$gson = new Gson();

    @Unique
    private static final Pattern xaloptimizer$unsupportedFormat = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");

    @Inject(method = "loadFromJson", at = @At("HEAD"), cancellable = true)
    private static void xaloptimizer$fastLoad(
            InputStream stream, BiConsumer<String, String> consumer, CallbackInfo info) {
        if (!XalOptimizer.startupActive()) {
            return;
        }
        JsonObject object = xaloptimizer$gson.fromJson(
                new InputStreamReader(stream, StandardCharsets.UTF_8), JsonObject.class);
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            String value = GsonHelper.convertToString(entry.getValue(), entry.getKey());
            if (value.indexOf('%') >= 0) {
                value = xaloptimizer$unsupportedFormat.matcher(value).replaceAll("%$1s");
            }
            consumer.accept(entry.getKey(), value);
        }
        info.cancel();
    }
}
