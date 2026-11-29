package com.zyrod.client.module.player;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

/** Blok kirarken hotbardaki en hizli aleti otomatik secer. */
public class AutoTool extends Module {
    public AutoTool() {
        super("AutoTool", "Kazarken en iyi aleti secer", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.interactionManager == null) return;
        if (!mc.options.attackKey.isPressed() && !mc.interactionManager.isBreakingBlock()) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockState state = mc.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) return;

        var inv = mc.player.getInventory();
        int best = inv.selectedSlot;
        float bestSpeed = inv.getStack(best).getMiningSpeedMultiplier(state);
        for (int i = 0; i < 9; i++) {
            float s = inv.getStack(i).getMiningSpeedMultiplier(state);
            if (s > bestSpeed) { bestSpeed = s; best = i; }
        }
        inv.selectedSlot = best;
    }
}
