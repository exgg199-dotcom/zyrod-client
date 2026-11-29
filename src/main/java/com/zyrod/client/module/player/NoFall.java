package com.zyrod.client.module.player;

import com.zyrod.client.mixin.PlayerMoveC2SPacketAccessor;
import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Dusus sirasinda sunucuya giden her hareket paketini "yerdeyim" olarak isaretler.
 * Boylece sunucunun tuttugu dusme mesafesi hic birikmez ve hasar hesaplanmaz.
 * (Eski surum 2.5 blokta tek paket gonderiyordu; sunucu o ana kadar ~3 blok saydigi
 * icin dusus sirasinda yarim kalp hasar veriyordu.)
 */
public class NoFall extends Module {
    public NoFall() {
        super("NoFall", "Dusme hasarini engeller", Category.PLAYER);
    }

    public void onMovePacket(PlayerMoveC2SPacket packet) {
        if (!inGame() || mc.player.isCreative() || mc.player.isSpectator() || mc.player.isFallFlying()) return;
        if (mc.player.fallDistance > 0.5f || mc.player.getVelocity().y < -0.5) {
            ((PlayerMoveC2SPacketAccessor) packet).setOnGround(true);
        }
    }
}
