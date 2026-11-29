package com.zyrod.client.gui;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import com.zyrod.client.module.render.Hud;
import com.zyrod.client.util.ConfigManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

/**
 * Sol tik: modulu ac/kapat | Sag tik veya sagdaki [+]: ayarlari goster
 * Orta tik: tus ata (ESC/DELETE = tusu kaldir) | Baslik surukle: paneli tasi
 * Dokunmatik ekranlar icin [+] dugmesi ve sag ustte [X] kapatma butonu vardir.
 */
public class ClickGuiScreen extends Screen {
    private static final int W = 110, H = 12, EXP = 12;
    private static final Map<Category, int[]> POS = new EnumMap<>(Category.class);
    private static final Set<Module> EXPANDED = new HashSet<>();

    private Category dragging;
    private int dragX, dragY;
    private Setting.Number slider;
    private int sliderX;
    private Module binding;

    public ClickGuiScreen() {
        super(Text.literal("Zyrod ClickGUI"));
    }

    @Override
    protected void init() {
        // Ilk acilista veya bir panel ekrandan tasiyorsa: her paneli en bos sutunun altina yerlestir
        boolean relayout = POS.size() < Category.values().length;
        for (int[] p : POS.values()) if (p[0] + W > width || p[1] + H > height) relayout = true;
        if (relayout) {
            int cols = Math.max(1, (width - 6) / (W + 6));
            int[] colY = new int[cols];
            java.util.Arrays.fill(colY, 20);
            for (Category c : Category.values()) {
                int col = 0;
                for (int i = 1; i < cols; i++) if (colY[i] < colY[col]) col = i;
                POS.put(c, new int[]{6 + col * (W + 6), colY[col]});
                colY[col] += H + 2 + ModuleManager.INSTANCE.getByCategory(c).size() * H + 6;
            }
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("X"), b -> close())
                .dimensions(width - 24, height - 24, 20, 20).build());
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        TextRenderer tr = textRenderer;
        int accent = Hud.color(0);

        for (Category c : Category.values()) {
            int[] p = POS.get(c);
            int x = p[0], y = p[1];
            ctx.fill(x, y, x + W, y + H + 2, accent);
            ctx.drawTextWithShadow(tr, c.displayName, x + 4, y + 3, 0xFFFFFFFF);
            y += H + 2;

            for (Module m : ModuleManager.INSTANCE.getByCategory(c)) {
                boolean hover = in(mouseX, mouseY, x, y, W, H);
                ctx.fill(x, y, x + W, y + H, hover ? 0xE0252530 : 0xE0151519);
                if (m.isEnabled()) ctx.fill(x, y, x + 2, y + H, accent);
                String label = binding == m ? "Tusa bas..." : m.name;
                ctx.drawTextWithShadow(tr, label, x + 5, y + 2, m.isEnabled() ? accent : 0xFFCCCCCC);
                boolean hasSettings = !m.getSettings().isEmpty();
                int right = x + W - 4;
                if (hasSettings) {
                    String e = EXPANDED.contains(m) ? "-" : "+";
                    ctx.fill(x + W - EXP, y, x + W, y + H, 0x40FFFFFF);
                    ctx.drawTextWithShadow(tr, e, x + W - EXP / 2 - tr.getWidth(e) / 2, y + 2, 0xFFFFFFFF);
                    right -= EXP;
                }
                if (m.getKey() > 0 && binding != m) {
                    String k = keyName(m.getKey());
                    ctx.drawTextWithShadow(tr, k, right - tr.getWidth(k), y + 2, 0xFF777777);
                }
                if (hover && slider == null && dragging == null) {
                    ctx.drawTooltip(tr, Text.literal(m.description), mouseX, mouseY + 20);
                }
                y += H;

                if (EXPANDED.contains(m)) {
                    for (Setting<?> s : m.getSettings()) {
                        ctx.fill(x, y, x + W, y + H, 0xE00C0C10);
                        if (s instanceof Setting.Bool b) {
                            ctx.drawTextWithShadow(tr, s.name, x + 8, y + 2, 0xFFAAAAAA);
                            String v = b.get() ? "ON" : "OFF";
                            ctx.drawTextWithShadow(tr, v, x + W - tr.getWidth(v) - 4, y + 2, b.get() ? 0xFF55FF55 : 0xFFFF5555);
                        } else if (s instanceof Setting.Number n) {
                            double pct = (n.get() - n.min) / (n.max - n.min);
                            ctx.fill(x + 6, y + H - 3, x + 6 + (int) ((W - 12) * pct), y + H - 1, accent);
                            ctx.drawTextWithShadow(tr, s.name, x + 8, y + 1, 0xFFAAAAAA);
                            String v = String.format("%.2f", n.get());
                            ctx.drawTextWithShadow(tr, v, x + W - tr.getWidth(v) - 4, y + 1, 0xFFFFFFFF);
                        }
                        y += H;
                    }
                }
            }
        }

        ctx.drawTextWithShadow(tr, "Dokun: ac/kapat  [+]: ayarlar  Baslik: tasi  X: kapat", 4, height - 12, 0xFF888888);

        if (slider != null) updateSlider(mouseX);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Category c : Category.values()) {
            int[] p = POS.get(c);
            int x = p[0], y = p[1];
            if (in(mx, my, x, y, W, H + 2) && button == 0) {
                dragging = c;
                dragX = (int) mx - x;
                dragY = (int) my - y;
                return true;
            }
            y += H + 2;
            for (Module m : ModuleManager.INSTANCE.getByCategory(c)) {
                if (in(mx, my, x, y, W, H)) {
                    boolean onExpand = !m.getSettings().isEmpty() && mx >= x + W - EXP;
                    if (button == 0 && !onExpand) m.toggle();
                    else if ((button == 1 || onExpand) && !m.getSettings().isEmpty()) {
                        if (!EXPANDED.remove(m)) EXPANDED.add(m);
                    } else if (button == 2) binding = m;
                    return true;
                }
                y += H;
                if (EXPANDED.contains(m)) {
                    for (Setting<?> s : m.getSettings()) {
                        if (in(mx, my, x, y, W, H)) {
                            if (s instanceof Setting.Bool b) b.toggle();
                            else if (s instanceof Setting.Number n) {
                                slider = n;
                                sliderX = x;
                                updateSlider(mx);
                            }
                            return true;
                        }
                        y += H;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void updateSlider(double mx) {
        double pct = Math.max(0, Math.min(1, (mx - sliderX - 6) / (W - 12)));
        slider.set(slider.min + (slider.max - slider.min) * pct);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null) {
            int[] p = POS.get(dragging);
            p[0] = (int) mx - dragX;
            p[1] = (int) my - dragY;
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        slider = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            binding.setKey(keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -1 : keyCode);
            binding = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        ConfigManager.save();
        super.close();
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static String keyName(int key) {
        return InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString().toUpperCase(Locale.ROOT);
    }
}
