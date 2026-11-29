package com.zyrod.client.mixin;

import com.zyrod.client.module.render.Freecam;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin {
    /** Freecam acikken tuslar kamerayi yonetir, oyuncu kipirdamaz. */
    @Inject(method = "tick", at = @At("TAIL"))
    private void zyrod$freecamFreeze(boolean slowDown, float slowDownFactor, CallbackInfo ci) {
        if (Freecam.active() == null) return;
        Input in = (Input) (Object) this;
        in.movementForward = 0;
        in.movementSideways = 0;
        in.pressingForward = in.pressingBack = in.pressingLeft = in.pressingRight = false;
        in.jumping = false;
        in.sneaking = false;
    }
}
