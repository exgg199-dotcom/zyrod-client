package com.zyrod.client.module.player;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

import java.util.Set;

/** Aclik belli seviyenin altina dusunce hotbardaki yemegi otomatik yer. */
public class AutoEat extends Module {
    private static final Set<Item> BAD = Set.of(Items.ROTTEN_FLESH, Items.SPIDER_EYE, Items.POISONOUS_POTATO,
            Items.PUFFERFISH, Items.SUSPICIOUS_STEW, Items.CHORUS_FRUIT, Items.CHICKEN);
    private final Setting.Number hunger = add(new Setting.Number("Hunger", 14, 1, 19, 1));

    private boolean eating;
    private int prevSlot = -1, ticks;

    public AutoEat() {
        super("AutoEat", "Acikinca otomatik yemek yer", Category.PLAYER);
    }

    private static boolean isFood(ItemStack s) {
        return s.get(DataComponentTypes.FOOD) != null && !BAD.contains(s.getItem());
    }

    private void stop() {
        mc.options.useKey.setPressed(false);
        if (prevSlot != -1 && mc.player != null) mc.player.getInventory().selectedSlot = prevSlot;
        prevSlot = -1;
        eating = false;
    }

    @Override
    public void onDisable() { if (eating) stop(); }

    @Override
    public void onTick() {
        if (!inGame() || mc.interactionManager == null) return;
        int food = mc.player.getHungerManager().getFoodLevel();
        if (eating) {
            ticks++;
            boolean done = (!mc.player.isUsingItem() && ticks > 5) || food >= 20
                    || !isFood(mc.player.getMainHandStack()) || ticks > 60;
            if (done) stop(); else mc.options.useKey.setPressed(true);
            return;
        }
        if (food > hunger.get() || mc.currentScreen != null || mc.player.isUsingItem()) return;

        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            if (!isFood(inv.getStack(i))) continue;
            prevSlot = inv.selectedSlot;
            inv.selectedSlot = i;
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            mc.options.useKey.setPressed(true);
            eating = true;
            ticks = 0;
            return;
        }
    }

    @Override
    public String getInfo() { return eating ? "yiyor" : null; }
}
