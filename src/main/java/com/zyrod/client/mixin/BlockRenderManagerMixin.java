package com.zyrod.client.mixin;

import com.zyrod.client.module.render.XRay;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockRenderManager.class)
public class BlockRenderManagerMixin {
    /** XRay: listede olmayan bloklari (cimen, yaprak, cicek dahil) hic cizme. */
    @Inject(method = "renderBlock", at = @At("HEAD"), cancellable = true)
    private void zyrod$xrayBlock(BlockState state, BlockPos pos, BlockRenderView world, MatrixStack matrices,
                                 VertexConsumer vc, boolean cull, Random random, CallbackInfo ci) {
        if (XRay.active() && !XRay.isVisible(state.getBlock())) ci.cancel();
    }

    /** XRay: suyu gizle (lav gorunur kalir). */
    @Inject(method = "renderFluid", at = @At("HEAD"), cancellable = true)
    private void zyrod$xrayFluid(BlockPos pos, BlockRenderView world, VertexConsumer vc, BlockState blockState,
                                 FluidState fluidState, CallbackInfo ci) {
        if (XRay.active() && fluidState.isIn(FluidTags.WATER)) ci.cancel();
    }
}
