package com.zyrod.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.zyrod.client.module.render.XRay;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Sodium 0.6+ : XRay acikken suyu gizle (lav gorunur kalir). */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.fabric.render.FluidRendererImpl", remap = false)
public class SodiumFluidRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void zyrod$xray(CallbackInfo ci, @Local(argsOnly = true) FluidState fluid) {
        if (XRay.active() && fluid.isIn(FluidTags.WATER)) ci.cancel();
    }
}
