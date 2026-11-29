package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;

public class Spider extends Module {
    public Spider() {
        super("Spider", "Duvarlara tirmanir", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!inGame() || !mc.player.horizontalCollision) return;
        var v = mc.player.getVelocity();
        mc.player.setVelocity(v.x, 0.2, v.z);
    }
}
