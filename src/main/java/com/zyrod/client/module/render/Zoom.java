package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import org.lwjgl.glfw.GLFW;

/** Durbun gibi yakinlastirma (PC'de C tusu, telefonda menuden ac/kapat). */
public class Zoom extends Module {
    private final Setting.Number level = add(new Setting.Number("Level", 4, 1.5, 10, 0.5));

    public Zoom() {
        super("Zoom", "Yakinlastirir", Category.RENDER, GLFW.GLFW_KEY_C);
    }

    public static double apply(double fov) {
        Zoom z = ModuleManager.INSTANCE.get(Zoom.class);
        return z != null && z.isEnabled() ? fov / z.level.get() : fov;
    }
}
