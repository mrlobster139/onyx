package dev.lobster.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.lobster.Cps;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {
    @Inject(method = "click", at = @At("HEAD"))
    private static void lobster$count(InputConstants.Key key, CallbackInfo ci) {
        if (key.getType() != InputConstants.Type.MOUSE) return;
        if (key.getValue() == InputConstants.MOUSE_BUTTON_LEFT) Cps.click(true);
        else if (key.getValue() == InputConstants.MOUSE_BUTTON_RIGHT) Cps.click(false);
    }
}
