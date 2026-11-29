package com.zyrod.client.module.combat;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.stream.StreamSupport;

public class KillAura extends Module {
    private final Setting.Number range = add(new Setting.Number("Range", 4.0, 2.0, 6.0, 0.1));
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool mobs = add(new Setting.Bool("Mobs", true));
    private final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    private final Setting.Bool rotate = add(new Setting.Bool("Rotate", true));
    private final Setting.Bool cooldown = add(new Setting.Bool("Cooldown", true));

    private LivingEntity target;

    public KillAura() {
        super("KillAura", "Yakindaki varliklara otomatik vurur", Category.COMBAT, GLFW.GLFW_KEY_R);
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.player.isDead()) return;

        double r = range.get();
        target = StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(this::isValid)
                .map(e -> (LivingEntity) e)
                .filter(e -> mc.player.distanceTo(e) <= r)
                .min(Comparator.comparingDouble(e -> mc.player.distanceTo(e)))
                .orElse(null);
        if (target == null) return;

        if (cooldown.get() && mc.player.getAttackCooldownProgress(0.5f) < 1f) return;

        if (rotate.get()) {
            float[] rot = RotationUtil.lookAt(mc.player, target);
            mc.player.setYaw(rot[0]);
            mc.player.setPitch(rot[1]);
        }
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean isValid(Entity e) {
        if (!(e instanceof LivingEntity living) || e == mc.player) return false;
        if (!living.isAlive() || living.getHealth() <= 0) return false;
        if (e instanceof PlayerEntity p) return players.get() && !p.isSpectator() && !p.isCreative();
        if (e instanceof Monster) return mobs.get();
        if (e instanceof AnimalEntity) return animals.get();
        return false;
    }

    @Override
    public String getInfo() { return target != null ? target.getName().getString() : null; }
}
