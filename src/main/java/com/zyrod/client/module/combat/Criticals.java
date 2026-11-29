package com.zyrod.client.module.combat;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/** Her vurusu kritik vurus yapar (yerdeyken kucuk bir sahte ziplama gonderir). */
public class Criticals extends Module {
    public Criticals() {
        super("Criticals", "Her vurus kritik vurus olur", Category.COMBAT);
    }

    public static void onAttack(Entity target) {
        Criticals c = ModuleManager.INSTANCE.get(Criticals.class);
        if (c == null || !c.isEnabled() || mc.player == null || !(target instanceof LivingEntity)) return;
        var p = mc.player;
        if (!p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.isClimbing() || p.hasVehicle()) return;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        p.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false));
        p.networkHandler.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false));
    }
}
