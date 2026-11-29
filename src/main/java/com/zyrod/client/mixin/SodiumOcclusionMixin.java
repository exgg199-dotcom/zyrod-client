package com.zyrod.client.mixin;

import com.zyrod.client.module.render.XRay;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sodium yukluyse XRay icin Sodium'un kendi yuz gizleme (culling) kodu kullanilir.
 * Sodium yoksa bu mixin hic uygulanmaz ve vanilla/Indigo yontemi calisir.
 * 0.5.x (me.jellysquid) ve 0.6+ (net.caffeinemc) paketleri desteklenir.
 */
@Pseudo
@Mixin(targets = {
        "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache",
        "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache"
}, remap = false)
public class SodiumOcclusionMixin {
    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true, require = 0)
    private void zyrod$xray(BlockState state, BlockView view, BlockPos pos, Direction facing,
                            CallbackInfoReturnable<Boolean> cir) {
        if (XRay.active()) cir.setReturnValue(XRay.isVisible(state.getBlock()));
    }
}
