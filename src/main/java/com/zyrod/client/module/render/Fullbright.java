package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {
    public Fullbright() {
        super("Fullbright", "Karanlikta her seyi aydinlik gosterir", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        var e = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (e == null || e.getDuration() < 250) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
        }
    }

    @Override
    public void onDisable() {
        if (inGame()) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }
}
