package com.zyrod.client.util;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.RotationAxis;

public final class Render2D {
    private Render2D() {}

    public static void outline(DrawContext ctx, int x1, int y1, int x2, int y2, int c) {
        ctx.fill(x1, y1, x2, y1 + 1, c);
        ctx.fill(x1, y2 - 1, x2, y2, c);
        ctx.fill(x1, y1, x1 + 1, y2, c);
        ctx.fill(x2 - 1, y1, x2, y2, c);
    }

    /** 1 piksel kalinliginda cizgi (dondurulmus dikdortgen). */
    public static void line(DrawContext ctx, float x1, float y1, float x2, float y2, int c) {
        float dx = x2 - x1, dy = y2 - y1;
        float len = (float) Math.sqrt(dx * dx + dy * dy);
        if (len < 1) return;
        var m = ctx.getMatrices();
        m.push();
        m.translate(x1, y1, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotation((float) Math.atan2(dy, dx)));
        ctx.fill(0, 0, Math.round(len), 1, c);
        m.pop();
    }
}
