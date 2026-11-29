package com.zyrod.client.module.player;

import com.zyrod.client.mixin.MinecraftClientAccessor;
import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;

public class FastPlace extends Module {
    public FastPlace() {
        super("FastPlace", "Blok koyma gecikmesini kaldirir", Category.PLAYER);
    }

    @Override
    public void onTick() {
        ((MinecraftClientAccessor) mc).setItemUseCooldown(0);
    }
}
