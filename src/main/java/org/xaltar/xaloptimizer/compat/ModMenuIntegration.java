package org.xaltar.xaloptimizer.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.Minecraft;
import org.xaltar.xaloptimizer.ui.XalOptimizerScreen;

/** Optional Mod Menu integration: exposes the settings screen in the mod list. */
public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new XalOptimizerScreen(parent, Minecraft.getInstance().options);
    }
}
