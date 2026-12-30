package dev.lobster.mixin;

import dev.lobster.Zoom;
import net.minecraft.client.ScrollWheelHandler;
import org.joml.Vector2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScrollWheelHandler.class)
public class ScrollMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void lobster$zoomScroll(double x, double y, CallbackInfoReturnable<Vector2i> cir) {
        if (Zoom.active()) {
            Zoom.scroll(y);
            cir.setReturnValue(new Vector2i(0, 0));
        }
    }
}
