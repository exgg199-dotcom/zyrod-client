package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.MoveUtil;
import net.minecraft.util.math.Vec3d;

public class Speed extends Module {
    private final Setting.Number speed = add(new Setting.Number("Speed", 0.35, 0.2, 1.5, 0.01));
    private final Setting.Bool autoJump = add(new Setting.Bool("AutoJump", true));

    public Speed() {
        super("Speed", "Daha hizli yurur", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!inGame() || !MoveUtil.isMoving()) return;
        if (mc.player.isTouchingWater() || mc.player.isInLava() || mc.player.isSneaking()) return;
        Vec3d h = MoveUtil.horizontal(speed.get());
        mc.player.setVelocity(h.x, mc.player.getVelocity().y, h.z);
        if (autoJump.get() && mc.player.isOnGround()) mc.player.jump();
    }
}
