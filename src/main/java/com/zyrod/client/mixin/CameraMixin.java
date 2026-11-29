package com.zyrod.client.mixin;

import com.zyrod.client.module.render.Freecam;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPos(Vec3d pos);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void zyrod$freecam(BlockView area, Entity focused, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        Freecam f = Freecam.active();
        if (f == null) return;
        setPos(f.lerpedPos(tickDelta));
        setRotation(f.yaw(), f.pitch());
    }

    /** Freecam acikken kendi karakterini de gorebilmen icin. */
    @Inject(method = "isThirdPerson", at = @At("HEAD"), cancellable = true)
    private void zyrod$freecamThird(CallbackInfoReturnable<Boolean> cir) {
        if (Freecam.active() != null) cir.setReturnValue(true);
    }
}
