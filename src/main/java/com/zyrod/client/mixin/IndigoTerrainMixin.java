package com.zyrod.client.mixin;

import com.zyrod.client.module.render.XRay;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fabric API'nin Indigo renderer'i blok cizimini devraldiginda XRay icin. */
@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.TerrainRenderContext", remap = false)
public class IndigoTerrainMixin {
    @Inject(method = "tessellateBlock", at = @At("HEAD"), cancellable = true, require = 0)
    private void zyrod$xray(BlockState state, BlockPos pos, BakedModel model, MatrixStack matrices, CallbackInfo ci) {
        if (XRay.active() && !XRay.isVisible(state.getBlock())) ci.cancel();
    }
}
