package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.CreditScreen;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
abstract class CreditsKeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void sprintbridge$showCredits(long window, int action, KeyEvent key, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS || key.key() != GLFW.GLFW_KEY_UP) return;
        var client = Minecraft.getInstance();
        if (window != client.getWindow().handle() || client.level == null || client.player == null || client.gui.screen() != null) return;
        CreditScreen.open(client);
        ci.cancel();
    }
}
