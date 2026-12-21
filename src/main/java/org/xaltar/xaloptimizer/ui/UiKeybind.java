package org.xaltar.xaloptimizer.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.xaltar.xaloptimizer.XalOptimizer;

/** Custom key binding opening the XalOptimizer screen, registered without Fabric API. */
public final class UiKeybind {
    public static final String NAME = "key.xaloptimizer.menu";
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(XalOptimizer.MOD_ID, "main"));
    public static final KeyMapping MENU =
            new KeyMapping(NAME, InputConstants.UNKNOWN.getValue(), CATEGORY);

    private UiKeybind() {
    }
}
