package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.Projection;
import com.zyrod.client.util.Render2D;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

/** Ekran ortasindan varliklara cizgi ceker; arkandakiler icin cizgi ekran kenarini gosterir. */
public class Tracers extends Module {
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool hostile = add(new Setting.Bool("Hostile", false));
    private final Setting.Bool passive = add(new Setting.Bool("Passive", false));
    private final Setting.Number range = add(new Setting.Number("Range", 128, 16, 512, 16));

    public Tracers() {
        super("Tracers", "Varliklara cizgi ceker", Category.RENDER);
    }

    private boolean matches(Entity e) {
        if (e == mc.player || !e.isAlive() || !(e instanceof LivingEntity)) return false;
        if (mc.player.distanceTo(e) > range.get()) return false;
        if (e instanceof PlayerEntity p) return players.get() && !p.isSpectator();
        if (e instanceof Monster) return hostile.get();
        return passive.get();
    }

    @Override
    public void onRender2D(DrawContext ctx) {
        float cx = ctx.getScaledWindowWidth() / 2f, cy = ctx.getScaledWindowHeight() / 2f;
        float td = Projection.tickDelta();
        for (Entity e : mc.world.getEntities()) {
            if (!matches(e)) continue;
            Vec3d p = e.getLerpedPos(td).add(0, e.getHeight() / 2, 0);
            float[] s = Projection.project(p.x, p.y, p.z);
            float tx = s[0], ty = s[1];
            if (s[2] <= 0) { // kameranin arkasinda: yonu ters cevirip ekran disina tasi
                tx = cx - (tx - cx) * 100;
                ty = cy - (ty - cy) * 100;
            }
            int color = e instanceof PlayerEntity ? 0xFFFF3B3B : e instanceof Monster ? 0xFFFF9F1C : 0xFF3BFF6B;
            Render2D.line(ctx, cx, cy, tx, ty, color);
        }
    }
}
