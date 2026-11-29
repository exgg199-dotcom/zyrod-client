package com.zyrod.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class MoveUtil {
    private MoveUtil() {}

    public static boolean isMoving() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        return p != null && (p.input.movementForward != 0 || p.input.movementSideways != 0);
    }

    /** Klavye girdisine gore yatay hareket vektoru (uzunlugu = speed). */
    public static Vec3d horizontal(double speed) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        float forward = p.input.movementForward;
        float side = p.input.movementSideways;
        if (forward == 0 && side == 0) return Vec3d.ZERO;

        double yaw = Math.toRadians(p.getYaw());
        double len = Math.sqrt(forward * forward + side * side);
        forward /= len;
        side /= len;
        double x = (-Math.sin(yaw) * forward + Math.cos(yaw) * side) * speed;
        double z = (Math.cos(yaw) * forward + Math.sin(yaw) * side) * speed;
        return new Vec3d(x, 0, z);
    }
}
