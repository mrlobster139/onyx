package dev.lobster.mixin;

import dev.lobster.Freelook;
import dev.lobster.View;
import dev.lobster.Zoom;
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
    private void lobster$zoom(float partialTick, CallbackInfoReturnable<Float> cir) {
        float factor = Zoom.factor();
        View.fov = cir.getReturnValueF() / Math.max(1.0F, factor);
        if (factor > 1.001F) cir.setReturnValue(cir.getReturnValueF() / factor);
    }

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Redirect(method = "alignWithEntity",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
    private void lobster$rotation(Camera camera, float yRot, float xRot) {
        if (Freelook.active) {
            yRot = Freelook.yaw;
            xRot = Freelook.pitch;
        }
        View.yaw = yRot;
        View.pitch = xRot;
        setRotation(yRot, xRot);
    }
}
