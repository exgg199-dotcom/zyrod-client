package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.MoveUtil;
import net.minecraft.block.Block;
import net.minecraft.block.FallingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Yururken ayaginin altina otomatik blok koyar (kopru yapar). */
public class Scaffold extends Module {
    private final Setting.Bool tower = add(new Setting.Bool("Tower", true));

    public Scaffold() {
        super("Scaffold", "Ayaginin altina otomatik blok koyar", Category.MOVEMENT);
    }

    /** Kopru icin uygun mu: tam, kati blok (fidan, cicek, kum, cakil vb. degil). */
    private boolean isGoodBlock(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem bi)) return false;
        Block block = bi.getBlock();
        if (block instanceof FallingBlock) return false;
        return block.getDefaultState().isFullCube(mc.world, BlockPos.ORIGIN);
    }

    private int findBlockSlot() {
        var inv = mc.player.getInventory();
        if (isGoodBlock(inv.getStack(inv.selectedSlot))) return inv.selectedSlot;
        for (int i = 0; i < 9; i++) if (isGoodBlock(inv.getStack(i))) return i;
        return -1;
    }

    private boolean place(BlockPos target) {
        if (!mc.world.getBlockState(target).isReplaceable()) return false;
        for (Direction dir : Direction.values()) {
            BlockPos neighbor = target.offset(dir);
            if (mc.world.getBlockState(neighbor).isReplaceable()) continue;
            Direction face = dir.getOpposite();
            Vec3d hit = Vec3d.ofCenter(neighbor).add(Vec3d.of(face.getVector()).multiply(0.5));
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(hit, face, neighbor, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            return true;
        }
        return false;
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.interactionManager == null) return;
        BlockPos below = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 0.5, mc.player.getZ());
        if (!mc.world.getBlockState(below).isReplaceable()) return;

        int slot = findBlockSlot();
        if (slot == -1) return;
        var inv = mc.player.getInventory();
        int prev = inv.selectedSlot;
        inv.selectedSlot = slot;

        boolean placed = place(below);
        if (!placed) {
            // Dogrudan komsu yoksa yandaki bloga once destek koy
            for (Direction d : Direction.Type.HORIZONTAL) {
                if (place(below.offset(d))) { place(below); break; }
            }
        }
        // Tower: yerinde ziplarken hizli yukari cik
        if (placed && tower.get() && mc.options.jumpKey.isPressed() && !MoveUtil.isMoving()) {
            mc.player.setVelocity(0, 0.42, 0);
        }
        inv.selectedSlot = prev;
    }
}
