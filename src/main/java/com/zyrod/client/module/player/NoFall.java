package com.zyrod.client.module.player;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class NoFall extends Module {
    public NoFall() {
        super("NoFall", "Dusme hasarini engeller", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.player.isCreative()) return;
        if (mc.player.fallDistance > 2.5f && !mc.player.isFallFlying()) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true));
            mc.player.fallDistance = 0;
        }
    }
}
