package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;

public class Esp extends Module {
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    private final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    private final Setting.Bool items = add(new Setting.Bool("Items", false));

    public Esp() {
        super("ESP", "Varliklari duvar arkasindan parlak gosterir", Category.RENDER);
    }

    public boolean shouldGlow(Entity e) {
        if (e == mc.player) return false;
        if (e instanceof PlayerEntity) return players.get();
        if (e instanceof Monster) return mobs.get();
        if (e instanceof AnimalEntity) return animals.get();
        if (e instanceof ItemEntity) return items.get();
        return false;
    }
}
