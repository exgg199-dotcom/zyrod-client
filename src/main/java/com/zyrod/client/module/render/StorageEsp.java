package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.Projection;
import com.zyrod.client.util.Render2D;
import net.minecraft.block.entity.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

/** Sandik, fici, shulker, ender sandigi ve spawner'lari duvar arkasindan gosterir. */
public class StorageEsp extends Module {
    private final Setting.Number range = add(new Setting.Number("Range", 64, 16, 128, 16));
    private final Setting.Bool spawners = add(new Setting.Bool("Spawners", true));

    public StorageEsp() {
        super("StorageESP", "Sandiklari duvar arkasindan gosterir", Category.RENDER);
    }

    private int colorOf(BlockEntity be) {
        if (be instanceof ChestBlockEntity) return 0xFFFFB000;       // sandik (tuzakli dahil)
        if (be instanceof BarrelBlockEntity) return 0xFFB5651D;
        if (be instanceof ShulkerBoxBlockEntity) return 0xFFC77DFF;
        if (be instanceof EnderChestBlockEntity) return 0xFF7B2CBF;
        if (be instanceof MobSpawnerBlockEntity && spawners.get()) return 0xFFFF3B3B;
        return 0;
    }

    @Override
    public void onRender2D(DrawContext ctx) {
        if (!inGame()) return;
        int r = (int) (range.get() / 16) + 1;
        ChunkPos center = mc.player.getChunkPos();
        double max = range.get() * range.get();
        for (int cx = center.x - r; cx <= center.x + r; cx++) {
            for (int cz = center.z - r; cz <= center.z + r; cz++) {
                for (BlockEntity be : mc.world.getChunk(cx, cz).getBlockEntities().values()) {
                    int c = colorOf(be);
                    if (c == 0 || be.getPos().getSquaredDistance(mc.player.getPos()) > max) continue;
                    float[] s = Projection.box(new Box(be.getPos()));
                    if (s == null) continue;
                    Render2D.outline(ctx, (int) s[0] - 1, (int) s[1] - 1, (int) s[2] + 1, (int) s[3] + 1, 0x90000000);
                    Render2D.outline(ctx, (int) s[0], (int) s[1], (int) s[2], (int) s[3], c);
                }
            }
        }
    }
}
