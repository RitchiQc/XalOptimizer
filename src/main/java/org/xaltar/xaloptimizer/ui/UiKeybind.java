package org.xaltar.xaloptimizer.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.xaltar.xaloptimizer.XalOptimizer;

/** Touche d'ouverture de l'écran de réglage XalOptimizer (F10 par défaut, modifiable dans Contrôles). */
public final class UiKeybind {
    public static final String NAME = "key.xaloptimizer.menu";
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(XalOptimizer.MOD_ID, "main"));
    public static final KeyMapping MENU =
            new KeyMapping(NAME, InputConstants.KEY_F10, CATEGORY);

    private UiKeybind() {
    }
}
