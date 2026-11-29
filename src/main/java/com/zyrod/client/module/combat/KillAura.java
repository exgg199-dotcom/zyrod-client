package com.zyrod.client.module.combat;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import com.zyrod.client.util.RotationUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class KillAura extends Module {
    private final Setting.Number range = add(new Setting.Number("Range", 4.0, 2.0, 6.0, 0.1));
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool hostile = add(new Setting.Bool("Hostile", true));
    private final Setting.Bool passive = add(new Setting.Bool("Passive", true));
    private final Setting.Bool rotate = add(new Setting.Bool("Rotate", true));
    private final Setting.Bool cooldown = add(new Setting.Bool("Cooldown", true));

    private LivingEntity target;

    public KillAura() {
        super("KillAura", "Yakindaki varliklara otomatik vurur", Category.COMBAT, GLFW.GLFW_KEY_R);
    }

    @Override
    public void onTick() {
        target = null;
        if (!inGame() || !mc.player.isAlive() || mc.interactionManager == null) return;

        double best = range.get();
        for (Entity e : mc.world.getEntities()) {
            if (!isValid(e)) continue;
            double d = mc.player.distanceTo(e);
            if (d <= best) {
                best = d;
                target = (LivingEntity) e;
            }
        }
        if (target == null) return;

        if (cooldown.get() && mc.player.getAttackCooldownProgress(0.5f) < 1f) return;

        if (rotate.get()) {
            // Sunucuya hedefe bakiyormus gibi rotasyon gonder (kamera oynamaz)
            float[] rot = RotationUtil.lookAt(mc.player, target);
            mc.player.networkHandler.sendPacket(
                    new PlayerMoveC2SPacket.LookAndOnGround(rot[0], rot[1], mc.player.isOnGround()));
        }
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    private boolean isValid(Entity e) {
        if (!(e instanceof LivingEntity living) || e == mc.player) return false;
        if (!living.isAlive() || living.getHealth() <= 0 || e instanceof ArmorStandEntity) return false;
        if (e instanceof PlayerEntity p) return players.get() && !p.isSpectator() && !p.isCreative();
        if (e instanceof Monster) return hostile.get();
        return passive.get();
    }

    @Override
    public String getInfo() { return target != null ? target.getName().getString() : null; }
}
