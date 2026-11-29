package com.zyrod.client.mixin;

import com.zyrod.client.module.movement.Jesus;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidBlock.class)
public class FluidBlockMixin {
    @Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
    private void zyrod$jesus(BlockState state, BlockView world, BlockPos pos, ShapeContext context,
                             CallbackInfoReturnable<VoxelShape> cir) {
        // Blok sekil onbellegi oyun acilirken entity'siz context ile hesaplanir; onlari atla
        if (!(context instanceof EntityShapeContext esc) || !(esc.getEntity() instanceof ClientPlayerEntity)) return;
        FluidState fluid = state.getFluidState();
        if (!Jesus.solidFor(esc.getEntity(), fluid.isIn(FluidTags.LAVA))) return;
        // Sadece yuzeydeki sivi blogu kati olsun ve oyuncu ustundeyse
        if (!world.getFluidState(pos.up()).isEmpty()) return;
        VoxelShape shape = VoxelShapes.fullCube();
        if (esc.isAbove(shape, pos, true)) cir.setReturnValue(shape);
    }
}
