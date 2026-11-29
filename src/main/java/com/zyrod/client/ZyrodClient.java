package com.zyrod.client;

import com.zyrod.client.gui.ClickGuiScreen;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.util.ConfigManager;
import com.zyrod.client.util.Projection;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZyrodClient implements ClientModInitializer {
    public static final String NAME = "Zyrod";
    public static final String VERSION = "1.3.0";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);
    public static final MinecraftClient mc = MinecraftClient.getInstance();

    private static KeyBinding clickGuiKey;
    /** Komut sohbet ekrani icinden calistigi icin GUI bir sonraki tick'te acilir. */
    private static boolean openGuiNextTick;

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
            if (openGuiNextTick && client.currentScreen == null) {
                openGuiNextTick = false;
                client.setScreen(new ClickGuiScreen());
            }
            ModuleManager.INSTANCE.onTick();
        });

        // Klavyesi olmayan cihazlar (iOS/Android launcher) icin: sohbete /zyrod yaz
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("zyrod")
                        .executes(ctx -> {
                            openGuiNextTick = true;
                            return 1;
                        })
                        // /zyrod <modul> : modulu ac/kapat
                        .then(ClientCommandManager.argument("module", StringArgumentType.word())
                                .suggests((ctx, b) -> {
                                    ModuleManager.INSTANCE.getModules().forEach(m -> b.suggest(m.name));
                                    return b.buildFuture();
                                })
                                .executes(ctx -> {
                                    String name = StringArgumentType.getString(ctx, "module");
                                    Module m = ModuleManager.INSTANCE.getByName(name);
                                    if (m == null) {
                                        ctx.getSource().sendError(Text.literal("[Zyrod] Modul bulunamadi: " + name));
                                        return 0;
                                    }
                                    m.toggle();
                                    ctx.getSource().sendFeedback(Text.literal("§d[Zyrod]§f " + m.name + ": "
                                            + (m.isEnabled() ? "§aACIK" : "§cKAPALI")));
                                    return 1;
                                }))));

        // Duraklat (ESC) menusune dokunmatik "Zyrod" butonu
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(ButtonWidget.builder(Text.literal("§dZyrod"),
                        b -> client.setScreen(new ClickGuiScreen())).dimensions(4, 4, 60, 20).build());
            }
        });

        // Dunyaya girince nasil acilacagini hatirlat
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            if (client.player != null) {
                client.player.sendMessage(Text.literal(
                        "§d[Zyrod]§f Menu: §eSag Shift§f, sohbete §e/zyrod§f veya ESC menusundeki §dZyrod§f butonu"), false);
            }
        }));

        WorldRenderEvents.LAST.register(ctx -> {
            Projection.update(ctx);
            ModuleManager.INSTANCE.onRender3D(ctx);
        });
        HudRenderCallback.EVENT.register((ctx, tickCounter) -> ModuleManager.INSTANCE.onRender2D(ctx));
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

        LOG.info("{} {} yuklendi. ClickGUI: Sag Shift / /zyrod", NAME, VERSION);
    }
}
