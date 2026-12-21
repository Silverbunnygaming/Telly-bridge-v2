package dev.sprintbridge.client.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface ClientUseAccessor {
    @Invoker("startUseItem")
    void sprintbridge$use();
}
