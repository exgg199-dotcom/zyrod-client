package com.zyrod.client.mixin;

import com.zyrod.client.module.render.XRay;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientStaticMixin {
    /** XRay acikken golgelendirme (ambient occlusion) madenleri karartmasin. */
    @Inject(method = "isAmbientOcclusionEnabled", at = @At("HEAD"), cancellable = true)
    private static void zyrod$noAo(CallbackInfoReturnable<Boolean> cir) {
        if (XRay.active()) cir.setReturnValue(false);
    }
}
