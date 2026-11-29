package com.zyrod.client.mixin;

import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.render.Esp;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void zyrod$espOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Esp esp = ModuleManager.INSTANCE.get(Esp.class);
        if (esp != null && esp.isEnabled() && esp.shouldGlow(entity)) cir.setReturnValue(true);
    }
}
