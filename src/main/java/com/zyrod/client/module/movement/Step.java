package com.zyrod.client.module.movement;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;

public class Step extends Module {
    private final Setting.Number height = add(new Setting.Number("Height", 1.0, 0.6, 3.0, 0.5));

    public Step() {
        super("Step", "Bloklara ziplamadan cikar", Category.MOVEMENT);
    }

    private EntityAttributeInstance attr() {
        return mc.player == null ? null : mc.player.getAttributeInstance(EntityAttributes.GENERIC_STEP_HEIGHT);
    }

    @Override
    public void onTick() {
        EntityAttributeInstance a = attr();
        if (a != null && a.getBaseValue() != height.get()) a.setBaseValue(height.get());
    }

    @Override
    public void onDisable() {
        EntityAttributeInstance a = attr();
        if (a != null) a.setBaseValue(0.6);
    }
}
