package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Box modu: varliklarin ekran konumunu hesaplayip HUD uzerine 2D kutu + isim cizer.
 * HUD cizimi her cihazda calistigi icin mobil launcher'larda da gorunur ve duvar arkasindan gozukur.
 * Glow modu vanilla parlama efektidir (bazi mobil cihazlarda gorunmeyebilir).
 */
public class Esp extends Module {
    private final Setting.Bool box = add(new Setting.Bool("Box", true));
    private final Setting.Bool names = add(new Setting.Bool("Names", true));
    private final Setting.Bool glow = add(new Setting.Bool("Glow", false));
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool hostile = add(new Setting.Bool("Hostile", true));
    private final Setting.Bool passive = add(new Setting.Bool("Passive", false));
    private final Setting.Bool items = add(new Setting.Bool("Items", false));

    private record Rect(float x1, float y1, float x2, float y2, int color, String label) {}

    private final List<Rect> rects = new ArrayList<>();

    public Esp() {
        super("ESP", "Varliklari duvar arkasindan gosterir", Category.RENDER);
    }

    private int colorOf(Entity e) {
        if (e instanceof PlayerEntity) return 0xFFFF3B3B;
        if (e instanceof Monster) return 0xFFFF9F1C;
        if (e instanceof ItemEntity) return 0xFFFFFFFF;
        return 0xFF3BFF6B;
    }

    private boolean matches(Entity e) {
        if (e == mc.player || !e.isAlive()) return false;
        if (e instanceof PlayerEntity p) return players.get() && !p.isSpectator();
        if (e instanceof Monster) return hostile.get();
        if (e instanceof ItemEntity) return items.get();
        if (e instanceof LivingEntity) return passive.get();
        return false;
    }

    public boolean shouldGlow(Entity e) {
        return glow.get() && matches(e);
    }

    @Override
    public void onDisable() { rects.clear(); }

    /** Dunya cizildikten sonra: kutularin ekran koordinatlarini hesapla. */
    public void onRender3D(WorldRenderContext ctx) {
        rects.clear();
        if (!box.get() || !inGame()) return;
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(true);
        Matrix4f mvp = new Matrix4f(ctx.projectionMatrix()).mul(ctx.positionMatrix());
        float sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        Vector4f v = new Vector4f();

        for (Entity e : mc.world.getEntities()) {
            if (!matches(e)) continue;
            Vec3d lerp = e.getLerpedPos(delta);
            Box b = e.getBoundingBox().offset(lerp.subtract(e.getPos())).offset(cam.negate());
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            boolean visible = false;
            for (int i = 0; i < 8; i++) {
                double x = (i & 1) == 0 ? b.minX : b.maxX;
                double y = (i & 2) == 0 ? b.minY : b.maxY;
                double z = (i & 4) == 0 ? b.minZ : b.maxZ;
                v.set((float) x, (float) y, (float) z, 1f).mul(mvp);
                if (v.w <= 0.05f) continue; // kameranin arkasinda
                float sx = (v.x / v.w * 0.5f + 0.5f) * sw;
                float sy = (1f - (v.y / v.w * 0.5f + 0.5f)) * sh;
                minX = Math.min(minX, sx); maxX = Math.max(maxX, sx);
                minY = Math.min(minY, sy); maxY = Math.max(maxY, sy);
                visible = true;
            }
            if (!visible || maxX < 0 || maxY < 0 || minX > sw || minY > sh) continue;
            String label = null;
            if (names.get()) {
                label = e.getName().getString();
                if (e instanceof LivingEntity l) label += String.format(" §c%.0f❤", l.getHealth());
            }
            rects.add(new Rect(minX, minY, maxX, maxY, colorOf(e), label));
        }
    }

    @Override
    public void onRender2D(DrawContext ctx) {
        for (Rect r : rects) {
            int x1 = (int) r.x1, y1 = (int) r.y1, x2 = (int) r.x2, y2 = (int) r.y2;
            outline(ctx, x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0x90000000);
            outline(ctx, x1, y1, x2, y2, r.color);
            if (r.label != null) {
                int w = mc.textRenderer.getWidth(r.label);
                int lx = (x1 + x2) / 2 - w / 2;
                ctx.fill(lx - 2, y1 - 12, lx + w + 2, y1 - 2, 0x90000000);
                ctx.drawTextWithShadow(mc.textRenderer, r.label, lx, y1 - 11, r.color);
            }
        }
    }

    private static void outline(DrawContext ctx, int x1, int y1, int x2, int y2, int c) {
        ctx.fill(x1, y1, x2, y1 + 1, c);
        ctx.fill(x1, y2 - 1, x2, y2, c);
        ctx.fill(x1, y1, x1 + 1, y2, c);
        ctx.fill(x2 - 1, y1, x2, y2, c);
    }
}
