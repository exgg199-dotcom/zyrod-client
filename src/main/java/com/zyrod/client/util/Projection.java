package com.zyrod.client.util;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Dunya koordinatlarini HUD (olceklenmis ekran) koordinatlarina cevirir. Her karede guncellenir. */
public final class Projection {
    private static final Matrix4f MVP = new Matrix4f();
    private static final Vector4f TMP = new Vector4f();
    private static Vec3d cam = Vec3d.ZERO;
    private static float tickDelta = 1f;

    private Projection() {}

    public static void update(WorldRenderContext ctx) {
        MVP.set(ctx.projectionMatrix()).mul(ctx.positionMatrix());
        cam = ctx.camera().getPos();
        tickDelta = ctx.tickCounter().getTickDelta(true);
    }

    public static float tickDelta() { return tickDelta; }

    /** [x, y, w]; w <= 0 ise nokta kameranin arkasindadir. */
    public static float[] project(double x, double y, double z) {
        TMP.set((float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z), 1f).mul(MVP);
        var win = MinecraftClient.getInstance().getWindow();
        float w = TMP.w;
        float aw = Math.max(Math.abs(w), 1e-4f);
        float sx = (TMP.x / aw * 0.5f + 0.5f) * win.getScaledWidth();
        float sy = (1f - (TMP.y / aw * 0.5f + 0.5f)) * win.getScaledHeight();
        return new float[]{sx, sy, w};
    }

    /** Kutunun ekrandaki sinirlari [minX, minY, maxX, maxY] veya gorunmuyorsa null. */
    public static float[] box(Box b) {
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        boolean any = false;
        for (int i = 0; i < 8; i++) {
            float[] p = project((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
            if (p[2] <= 0.05f) continue;
            minX = Math.min(minX, p[0]); maxX = Math.max(maxX, p[0]);
            minY = Math.min(minY, p[1]); maxY = Math.max(maxY, p[1]);
            any = true;
        }
        var win = MinecraftClient.getInstance().getWindow();
        if (!any || maxX < 0 || maxY < 0 || minX > win.getScaledWidth() || minY > win.getScaledHeight()) return null;
        return new float[]{minX, minY, maxX, maxY};
    }
}
