package com.zyrod.client.mixin;

import com.zyrod.client.module.combat.Velocity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    private static final String FORCE_MAIN = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V";

    /** Vurulma geri tepmesi (yalnizca ana thread'de, paket bir kez islenir). */
    @Inject(method = "onEntityVelocityUpdate", at = @At(value = "INVOKE", target = FORCE_MAIN, shift = At.Shift.AFTER), cancellable = true)
    private void zyrod$velocity(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        Velocity vel = Velocity.active();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (vel == null || mc.player == null || packet.getEntityId() != mc.player.getId()) return;
        ci.cancel();
        double h = vel.h(), v = vel.v();
        if (h == 0 && v == 0) return;
        mc.player.setVelocityClient(packet.getVelocityX() * h, packet.getVelocityY() * v, packet.getVelocityZ() * h);
    }

    @Redirect(method = "onExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;getPlayerVelocityX()F"))
    private float zyrod$explX(ExplosionS2CPacket p) { return scale(p.getPlayerVelocityX(), true); }

    @Redirect(method = "onExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;getPlayerVelocityY()F"))
    private float zyrod$explY(ExplosionS2CPacket p) { return scale(p.getPlayerVelocityY(), false); }

    @Redirect(method = "onExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;getPlayerVelocityZ()F"))
    private float zyrod$explZ(ExplosionS2CPacket p) { return scale(p.getPlayerVelocityZ(), true); }

    private static float scale(float value, boolean horizontal) {
        Velocity vel = Velocity.active();
        if (vel == null || !vel.explosions.get()) return value;
        return (float) (value * (horizontal ? vel.h() : vel.v()));
    }
}
