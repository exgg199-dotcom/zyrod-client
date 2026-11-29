package com.zyrod.client.module.player;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;

/** Envanterdeki en iyi zirhi otomatik giyer. */
public class AutoArmor extends Module {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private int delay;

    public AutoArmor() {
        super("AutoArmor", "En iyi zirhi otomatik giyer", Category.PLAYER);
    }

    private static double score(ItemStack s) {
        if (!(s.getItem() instanceof ArmorItem a)) return -1;
        return a.getProtection() + a.getToughness() * 0.5 + (s.hasEnchantments() ? 0.25 : 0);
    }

    /** PlayerScreenHandler slot id'leri: kafa=5, gogus=6, bacak=7, ayak=8 */
    private static int armorSlotId(EquipmentSlot slot) {
        return 5 + (3 - slot.getEntitySlotId());
    }

    private static int invSlotId(int i) { return i < 9 ? 36 + i : i; }

    @Override
    public void onTick() {
        if (!inGame() || mc.interactionManager == null) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof InventoryScreen)) return;
        if (delay > 0) { delay--; return; }
        if (!mc.player.playerScreenHandler.getCursorStack().isEmpty()) return;

        var inv = mc.player.getInventory();
        int sync = mc.player.playerScreenHandler.syncId;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack worn = mc.player.getEquippedStack(slot);
            if (slot == EquipmentSlot.CHEST && worn.isOf(Items.ELYTRA)) continue; // elytrayi elleme
            double best = score(worn);
            int bestIdx = -1;
            for (int i = 0; i < 36; i++) {
                ItemStack s = inv.getStack(i);
                if (s.getItem() instanceof ArmorItem a && a.getSlotType() == slot && score(s) > best) {
                    best = score(s);
                    bestIdx = i;
                }
            }
            if (bestIdx == -1) continue;

            int from = invSlotId(bestIdx), to = armorSlotId(slot);
            if (worn.isEmpty()) {
                mc.interactionManager.clickSlot(sync, from, 0, SlotActionType.QUICK_MOVE, mc.player);
            } else { // yer degistir: yeniyi al, giy, eskisini yerine koy
                mc.interactionManager.clickSlot(sync, from, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(sync, to, 0, SlotActionType.PICKUP, mc.player);
                mc.interactionManager.clickSlot(sync, from, 0, SlotActionType.PICKUP, mc.player);
            }
            delay = 4;
            return;
        }
    }
}
