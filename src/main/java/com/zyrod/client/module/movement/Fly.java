package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.MoveUtil;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Fly extends Module {
    private final Setting.Number speed = add(new Setting.Number("Speed", 1.0, 0.1, 5.0, 0.1));
    private final Setting.Bool antiKick = add(new Setting.Bool("AntiKick", true));
    private int ticks;

    public Fly() {
        super("Fly", "Hayatta kalma modunda ucus", Category.MOVEMENT, GLFW.GLFW_KEY_F);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        ticks++;
        double s = speed.get();
        Vec3d h = MoveUtil.horizontal(s);
        double y = 0;
        if (mc.options.jumpKey.isPressed()) y += s * 0.6;
        if (mc.options.sneakKey.isPressed()) y -= s * 0.6;
        if (antiKick.get() && y == 0 && ticks % 40 == 0) y = -0.04;
        mc.player.setVelocity(h.x, y, h.z);
        mc.player.fallDistance = 0;
    }

    @Override
    public void onDisable() {
        if (inGame()) mc.player.setVelocity(0, 0, 0);
    }
}
