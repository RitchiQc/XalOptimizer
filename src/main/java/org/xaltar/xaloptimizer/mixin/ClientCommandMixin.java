package org.xaltar.xaloptimizer.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.xaltar.xaloptimizer.XalOptimizer;
import org.xaltar.xaloptimizer.command.XalCommand;
import org.xaltar.xaloptimizer.ui.XalOptimizerScreen;

/** Intercepts the client-side {@code /xaloptimizer} command before it is sent to the server. */
@Mixin(ClientPacketListener.class)
abstract class ClientCommandMixin {
    @Inject(method = "sendCommand", at = @At("HEAD"), cancellable = true)
    private void xaloptimizer$command(String command, CallbackInfo info) {
        if (!XalCommand.matches(command)) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client == null || XalOptimizer.config() == null || XalOptimizer.features() == null) {
            return;
        }
        XalCommand.execute(
                command,
                XalOptimizer.config(),
                XalOptimizer.features(),
                message -> {
                    if (client.player != null) {
                        //? if >=26.1 {
                        client.player.sendSystemMessage(Component.literal(message));
                        //?} else {
                        /*client.player.displayClientMessage(Component.literal(message), false);
                        *///?}
                    }
                },
                () -> XalOptimizerScreen.open(client));
        info.cancel();
    }
}
