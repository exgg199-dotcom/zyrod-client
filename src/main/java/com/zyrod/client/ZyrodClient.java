package com.zyrod.client;

import com.zyrod.client.gui.ClickGuiScreen;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.util.ConfigManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZyrodClient implements ClientModInitializer {
    public static final String NAME = "Zyrod";
    public static final String VERSION = "1.0.0";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);
    public static final MinecraftClient mc = MinecraftClient.getInstance();

    private static KeyBinding clickGuiKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.INSTANCE.init();
        ConfigManager.load();

        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zyrod.clickgui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.zyrod"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGuiScreen());
            }
            ModuleManager.INSTANCE.onTick();
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> ModuleManager.INSTANCE.onRender2D(ctx));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

        LOG.info("{} {} yuklendi. ClickGUI: Sag Shift", NAME, VERSION);
    }
}
