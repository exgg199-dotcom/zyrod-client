package com.zyrod.client.module.render;

import com.zyrod.client.ZyrodClient;
import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;
import java.util.Comparator;
import java.util.List;

public class Hud extends Module {
    private final Setting.Bool watermark = add(new Setting.Bool("Watermark", true));
    private final Setting.Bool arrayList = add(new Setting.Bool("ArrayList", true));
    private final Setting.Bool coords = add(new Setting.Bool("Coords", true));
    private final Setting.Bool rainbow = add(new Setting.Bool("Rainbow", true));

    public Hud() {
        super("HUD", "Ekran bilgilerini gosterir", Category.RENDER);
        setEnabled(true);
    }

    public static int color(int offset) {
        float hue = ((System.currentTimeMillis() + offset * 120L) % 4000L) / 4000f;
        return Color.HSBtoRGB(hue, 0.6f, 1f) | 0xFF000000;
    }

    private String label(Module m) {
        String info = m.getInfo();
        return info == null ? m.name : m.name + " §7" + info;
    }

    @Override
    public void onRender2D(DrawContext ctx) {
        var tr = mc.textRenderer;
        int accent = rainbow.get() ? color(0) : 0xFF8A5CFF;

        if (watermark.get()) {
            String text = ZyrodClient.NAME + " §f" + ZyrodClient.VERSION + " §7| " + mc.getCurrentFps() + " FPS";
            ctx.fill(2, 2, 8 + tr.getWidth(text), 15, 0x90000000);
            ctx.fill(2, 2, 4, 15, accent);
            ctx.drawTextWithShadow(tr, text, 6, 5, accent);
        }

        if (arrayList.get()) {
            int sw = ctx.getScaledWindowWidth();
            List<Module> active = ModuleManager.INSTANCE.getModules().stream()
                    .filter(Module::isEnabled).filter(m -> m != this)
                    .sorted(Comparator.comparingInt((Module m) -> tr.getWidth(label(m))).reversed())
                    .toList();
            int y = 2;
            int i = 0;
            for (Module m : active) {
                String s = label(m);
                int w = tr.getWidth(s);
                int c = rainbow.get() ? color(i) : accent;
                ctx.fill(sw - w - 6, y, sw, y + 11, 0x90000000);
                ctx.fill(sw - 2, y, sw, y + 11, c);
                ctx.drawTextWithShadow(tr, s, sw - w - 4, y + 2, c);
                y += 11;
                i++;
            }
        }

        if (coords.get() && mc.player != null) {
            String s = String.format("XYZ §f%.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            int sh = ctx.getScaledWindowHeight();
            int y = mc.currentScreen instanceof net.minecraft.client.gui.screen.ChatScreen ? sh - 26 : sh - 12;
            ctx.drawTextWithShadow(tr, s, 4, y, accent);
        }
    }
}
