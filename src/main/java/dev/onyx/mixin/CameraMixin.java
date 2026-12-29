package dev.onyx.mixin;

import dev.onyx.Freelook;
import dev.onyx.Zoom;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void onyx$zoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        float factor = Zoom.factor();
        if (factor > 1.001F) cir.setReturnValue(cir.getReturnValueF() / factor);
    }

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Redirect(method = "alignWithEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void onyx$rotation(Camera camera, float yRot, float xRot) {
        if (Freelook.active) {
            setRotation(Freelook.yaw, Freelook.pitch);
        } else {
            setRotation(yRot, xRot);
        }
    }
}
