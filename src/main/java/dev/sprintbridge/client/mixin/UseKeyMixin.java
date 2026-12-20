package dev.sprintbridge.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.sprintbridge.client.SprintBridge;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyMapping.class)
abstract class UseKeyMixin {

    @ModifyReturnValue(method = "isDown", at = @At("RETURN"))
    private boolean sprintbridge$heldState(boolean physical) {
        return SprintBridge.keyState((KeyMapping) (Object) this, physical);
    }
}
