package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;

/** Surekli ileri yurur (telefonda parmagini yormaz). */
public class AutoWalk extends Module {
    public AutoWalk() {
        super("AutoWalk", "Otomatik ileri yurur", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (inGame()) mc.options.forwardKey.setPressed(true);
    }

    @Override
    public void onDisable() {
        mc.options.forwardKey.setPressed(false);
    }
}
