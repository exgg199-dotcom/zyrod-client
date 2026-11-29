package com.zyrod.client.mixin;

import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.render.NoHurtCam;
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
}
