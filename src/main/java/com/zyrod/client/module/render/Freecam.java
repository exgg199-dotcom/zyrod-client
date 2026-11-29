package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Kamerayi bedenden ayirip serbestce gezdirir. Oyuncu yerinde durur, sunucuya hareket gitmez.
 * Ileri/geri/sag/sol ile gez, ziplama ile yuksel, egilme ile alcal.
 */
public class Freecam extends Module {
    private final Setting.Number speed = add(new Setting.Number("Speed", 0.6, 0.1, 3.0, 0.1));

    private Vec3d pos = Vec3d.ZERO, prevPos = Vec3d.ZERO;
    private float yaw, pitch;

    public Freecam() {
        super("Freecam", "Serbest kamera", Category.RENDER);
    }

    public static Freecam active() {
        Freecam f = ModuleManager.INSTANCE.get(Freecam.class);
        return f != null && f.isEnabled() && mc.player != null ? f : null;
    }

    @Override
    public void onEnable() {
        if (!inGame()) { setEnabled(false); return; }
        pos = prevPos = mc.gameRenderer.getCamera().getPos();
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        prevPos = pos;
        var o = mc.options;
        double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
        double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
        double v = (o.jumpKey.isPressed() ? 1 : 0) - (o.sneakKey.isPressed() ? 1 : 0);
        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad), cos = Math.cos(rad);
        double sp = speed.get() * (o.sprintKey.isPressed() ? 2 : 1);
        pos = pos.add((-sin * f + cos * s) * sp, v * sp, (cos * f + sin * s) * sp);
    }

    /** Fare hareketi oyuncuyu degil kamerayi dondurur (vanilla ile ayni carpan). */
    public void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    public Vec3d lerpedPos(float delta) { return prevPos.lerp(pos, delta); }
    public float yaw() { return yaw; }
    public float pitch() { return pitch; }
}
