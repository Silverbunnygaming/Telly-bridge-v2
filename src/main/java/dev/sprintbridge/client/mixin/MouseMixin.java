package dev.sprintbridge.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseMixin {
    @Inject(method = "handleAccumulatedMovement", at = @At("RETURN"))
    private void sprintbridge$sampleTurn(CallbackInfo ci) {
        SprintBridge.frameLook(Minecraft.getInstance());
    }

    @WrapWithCondition(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
    private boolean sprintbridge$keepPlacementAngle(LocalPlayer player, double dx, double dy) {
        return !SprintBridge.controlsLook();
    }
}
