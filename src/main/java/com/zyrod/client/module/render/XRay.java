package com.zyrod.client.module.render;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import org.lwjgl.glfw.GLFW;

import java.util.Set;

public class XRay extends Module {
    private static final Set<Block> VISIBLE = Set.of(
            Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE,
            Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.RAW_IRON_BLOCK,
            Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE,
            Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE, Blocks.RAW_GOLD_BLOCK,
            Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE,
            Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE,
            Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE,
            Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE,
            Blocks.NETHER_QUARTZ_ORE, Blocks.ANCIENT_DEBRIS,
            Blocks.SPAWNER, Blocks.TRIAL_SPAWNER, Blocks.VAULT,
            Blocks.CHEST, Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST, Blocks.BARREL,
            Blocks.LAVA, Blocks.OBSIDIAN, Blocks.END_PORTAL_FRAME
    );

    public XRay() {
        super("XRay", "Sadece madenleri ve onemli bloklari gosterir", Category.RENDER, GLFW.GLFW_KEY_X);
    }

    public static boolean isVisible(Block block) {
        return VISIBLE.contains(block);
    }

    public static boolean active() {
        XRay x = ModuleManager.INSTANCE.get(XRay.class);
        return x != null && x.isEnabled();
    }

    private void reload() {
        if (mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    @Override
    public void onEnable() { reload(); }

    @Override
    public void onDisable() {
        reload();
        Fullbright fb = ModuleManager.INSTANCE.get(Fullbright.class);
        if (inGame() && (fb == null || !fb.isEnabled())) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
    }

    @Override
    public void onTick() {
        // Karanlik madenleri gorebilmek icin gece gorusu
        if (!inGame()) return;
        var e = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (e == null || e.getDuration() < 250) {
            mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
        }
    }
}
