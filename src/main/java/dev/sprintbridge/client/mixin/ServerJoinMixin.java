package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.ServerPolicy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
abstract class ServerJoinMixin implements ServerPolicy.GuardedConnection {
    @Inject(method = "startConnecting(Lnet/minecraft/client/gui/screens/Screen;Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/multiplayer/resolver/ServerAddress;Lnet/minecraft/client/multiplayer/ServerData;ZLnet/minecraft/client/multiplayer/TransferState;)V",
            at = @At("HEAD"), cancellable = true)
    private static void sprintbridge$checkDestination(Screen parent, Minecraft client,
            ServerAddress address, ServerData info, boolean quickPlay, TransferState cookies, CallbackInfo ci) {
        if (ServerPolicy.blocked(address.getHost()) || (info != null && ServerPolicy.blocked(info.ip))) {
            ci.cancel();
            client.gui.setScreen(new DisconnectedScreen(parent, Component.literal("Speed Telly"),
                    Component.literal(ServerPolicy.BLOCKED)));
        }
    }
}
