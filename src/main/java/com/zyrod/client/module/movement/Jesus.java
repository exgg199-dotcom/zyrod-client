package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import net.minecraft.entity.Entity;

/** Su ve lav ustunde yurur. Egilerek (shift) suya dalabilirsin. */
public class Jesus extends Module {
    private final Setting.Bool lava = add(new Setting.Bool("Lava", true));

    public Jesus() {
        super("Jesus", "Su ve lav ustunde yurur", Category.MOVEMENT);
    }

    public static boolean solidFor(Entity entity, boolean isLava) {
        Jesus j = ModuleManager.INSTANCE.get(Jesus.class);
        if (j == null || !j.isEnabled() || mc == null || entity == null || entity != mc.player) return false;
        if (mc.player.isSneaking() || mc.player.fallDistance > 3f) return false;
        return !isLava || j.lava.get();
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.player.isSneaking()) return;
        // Suya dusersen yuzeye cikar
        if (mc.player.isTouchingWater() || (lava.get() && mc.player.isInLava())) {
            var v = mc.player.getVelocity();
            mc.player.setVelocity(v.x, 0.11, v.z);
        }
    }
}
