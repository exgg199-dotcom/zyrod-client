package com.zyrod.client.module.combat;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;

public class TriggerBot extends Module {
    public TriggerBot() {
        super("TriggerBot", "Nisangahtaki varliga otomatik vurur", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;
        if (mc.player.getAttackCooldownProgress(0.5f) < 1f) return;
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
