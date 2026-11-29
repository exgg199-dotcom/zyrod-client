package com.zyrod.client.mixin;

import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.render.NoHurtCam;
import com.zyrod.client.module.render.Freecam;
import com.zyrod.client.module.render.Zoom;
import org.joml.Matrix4f;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void zyrod$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoHurtCam m = ModuleManager.INSTANCE.get(NoHurtCam.class);
        if (m != null && m.isEnabled()) ci.cancel();
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zyrod$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        cir.setReturnValue(Zoom.apply(cir.getReturnValue()));
    }

    /** Freecam acikken kamera bedenden uzakta oldugu icin eli cizme. */
    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    private void zyrod$freecamHand(Camera camera, float tickDelta, Matrix4f matrix, CallbackInfo ci) {
        if (Freecam.active() != null) ci.cancel();
    }
}
