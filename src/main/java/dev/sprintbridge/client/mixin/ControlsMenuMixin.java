package dev.sprintbridge.client.mixin;

import dev.sprintbridge.client.SpeedTellyScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsSubScreen.class)
abstract class ControlsMenuMixin extends Screen {
    protected ControlsMenuMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addSpeedTellyButton(CallbackInfo ci) {
        Screen parent = this;
        if (!(parent instanceof ControlsScreen || parent instanceof KeyBindsScreen)) return;
        Component name = Component.literal("Speed Telly settings");
        addRenderableWidget(Button.builder(Component.literal("·"), button -> minecraft.gui.setScreen(new SpeedTellyScreen(parent)))
                .dimensions(4, 4, 14, 14).tooltip(Tooltip.of(name)).narrationSupplier(label -> name.copy()).build());
    }
}
