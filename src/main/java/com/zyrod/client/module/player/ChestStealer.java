package com.zyrod.client.module.player;

import com.zyrod.client.module.Category;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.Setting;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

/** Sandik / fici / shulker acinca icindekileri otomatik envantere alir. */
public class ChestStealer extends Module {
    private final Setting.Number delay = add(new Setting.Number("Delay", 2, 0, 10, 1));
    private final Setting.Bool autoClose = add(new Setting.Bool("AutoClose", true));
    private int timer;

    public ChestStealer() {
        super("ChestStealer", "Sandiktaki esyalari otomatik alir", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!inGame()) return;
        int containerSlots;
        ScreenHandler handler;
        if (mc.currentScreen instanceof GenericContainerScreen s) {
            handler = s.getScreenHandler();
            containerSlots = s.getScreenHandler().getRows() * 9;
        } else if (mc.currentScreen instanceof ShulkerBoxScreen s) {
            handler = s.getScreenHandler();
            containerSlots = 27;
        } else {
            timer = 0;
            return;
        }
        if (timer-- > 0) return;

        int moves = delay.get() == 0 ? containerSlots : 1;
        boolean moved = false;
        for (int i = 0; i < containerSlots && moves > 0; i++) {
            if (handler.getSlot(i).hasStack()) {
                mc.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                moves--;
                moved = true;
            }
        }
        timer = delay.get().intValue();
        if (!moved && autoClose.get()) mc.player.closeHandledScreen();
    }
}
