package com.zyrod.client.module;

import com.zyrod.client.module.combat.*;
import com.zyrod.client.module.movement.*;
import com.zyrod.client.module.player.*;
import com.zyrod.client.module.render.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;

import java.util.*;

public class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();

    private final List<Module> modules = new ArrayList<>();
    private final Set<Integer> heldKeys = new HashSet<>();

    public void init() {
        Module.bindClient(MinecraftClient.getInstance());
        // Combat
        modules.add(new KillAura());
        modules.add(new TriggerBot());
        modules.add(new AutoTotem());
        modules.add(new Velocity());
        modules.add(new Criticals());
        // Movement
        modules.add(new Fly());
        modules.add(new Speed());
        modules.add(new Sprint());
        modules.add(new Step());
        modules.add(new Spider());
        modules.add(new NoSlow());
        modules.add(new Jesus());
        modules.add(new Scaffold());
        modules.add(new AirJump());
        modules.add(new AutoWalk());
        // Player
        modules.add(new NoFall());
        modules.add(new FastPlace());
        modules.add(new AutoRespawn());
        modules.add(new AutoTool());
        modules.add(new ChestStealer());
        modules.add(new AutoArmor());
        modules.add(new AutoEat());
        // Render
        modules.add(new Hud());
        modules.add(new Fullbright());
        modules.add(new Esp());
        modules.add(new NoHurtCam());
        modules.add(new XRay());
        modules.add(new Tracers());
        modules.add(new StorageEsp());
        modules.add(new Zoom());
        modules.add(new Freecam());
    }

    public List<Module> getModules() { return modules; }

    public List<Module> getByCategory(Category category) {
        return modules.stream().filter(m -> m.category == category).toList();
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : modules) if (m.getClass() == clazz) return (T) m;
        return null;
    }

    public Module getByName(String name) {
        for (Module m : modules) if (m.name.equalsIgnoreCase(name)) return m;
        return null;
    }

    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        // Modul tus atamalari (sadece oyun ekranindayken)
        if (mc.currentScreen == null) {
            long window = mc.getWindow().getHandle();
            for (Module m : modules) {
                int key = m.getKey();
                if (key <= 0) continue;
                boolean down = InputUtil.isKeyPressed(window, key);
                if (down && heldKeys.add(key)) m.toggle();
                else if (!down) heldKeys.remove(key);
            }
        }

        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }

    public void onRender3D(WorldRenderContext ctx) {
        Esp esp = get(Esp.class);
        if (esp != null && esp.isEnabled()) esp.onRender3D(ctx);
    }

    public void onRender2D(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        for (Module m : modules) if (m.isEnabled()) m.onRender2D(ctx);
    }
}
