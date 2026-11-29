package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;

public class Sprint extends Module {
    public Sprint() {
        super("Sprint", "Her zaman kosar", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        var p = mc.player;
        if (p.input.movementForward > 0 && !p.isSneaking() && !p.horizontalCollision
                && (p.getHungerManager().getFoodLevel() > 6 || p.getAbilities().allowFlying)) {
            p.setSprinting(true);
        }
    }
}
