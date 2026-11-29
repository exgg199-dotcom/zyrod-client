package com.zyrod.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    /**
     * Final degil: Module sinifi oyun baslarken (bloklar kaydedilirken) erken yuklenirse
     * getInstance() henuz null olabilir; ModuleManager.init() bunu tekrar ayarlar.
     */
    protected static MinecraftClient mc = MinecraftClient.getInstance();

    static void bindClient(MinecraftClient client) { mc = client; }

    public final String name;
    public final String description;
    public final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int key;

    protected Module(String name, String description, Category category, int key) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.key = key;
    }

    protected Module(String name, String description, Category category) {
        this(name, description, category, -1);
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> getSettings() { return settings; }

    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    public int getKey() { return key; }
    public void setKey(int key) { this.key = key; }

    /** Oyuncu ve dunya yuklu oldugunda cagrilir. */
    protected boolean inGame() { return mc.player != null && mc.world != null; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public void onRender2D(DrawContext ctx) {}

    /** ArrayList'te modul adinin yaninda gosterilecek bilgi. */
    public String getInfo() { return null; }
}
