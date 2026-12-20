package dev.sprintbridge.client.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MouseHandler.class)
public interface MouseButtonAccessor {
    @Invoker("onMouseButton")
    void sprintbridge$mouseButton(long window, MouseButtonInfo input, int action);
}
