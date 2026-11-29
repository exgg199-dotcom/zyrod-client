package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;

/** Havadayken tekrar ziplayabilirsin. */
public class AirJump extends Module {
    private boolean wasPressed;

    public AirJump() {
        super("AirJump", "Havada ziplamani saglar", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        boolean pressed = mc.options.jumpKey.isPressed();
        if (pressed && !wasPressed && !mc.player.isOnGround()) mc.player.jump();
        wasPressed = pressed;
    }
}
