package com.zyrod.client.util;

import com.google.gson.*;
import com.zyrod.client.ZyrodClient;
import com.zyrod.client.module.Module;
import com.zyrod.client.module.ModuleManager;
import com.zyrod.client.module.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zyrod.json");

    private ConfigManager() {}

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.getKey());
            JsonObject s = new JsonObject();
            for (Setting<?> set : m.getSettings()) {
                if (set instanceof Setting.Bool b) s.addProperty(set.name, b.get());
                else if (set instanceof Setting.Number n) s.addProperty(set.name, n.get());
            }
            o.add("settings", s);
            root.add(m.name, o);
        }
        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (Exception e) {
            ZyrodClient.LOG.error("Config kaydedilemedi", e);
        }
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            for (Module m : ModuleManager.INSTANCE.getModules()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("key")) m.setKey(o.get("key").getAsInt());
                if (o.has("settings")) {
                    JsonObject s = o.getAsJsonObject("settings");
                    for (Setting<?> set : m.getSettings()) {
                        if (!s.has(set.name)) continue;
                        if (set instanceof Setting.Bool b) b.set(s.get(set.name).getAsBoolean());
                        else if (set instanceof Setting.Number n) n.set(s.get(set.name).getAsDouble());
                    }
                }
                if (o.has("enabled") && o.get("enabled").getAsBoolean()) m.setEnabled(true);
            }
        } catch (Exception e) {
            ZyrodClient.LOG.error("Config okunamadi", e);
        }
    }
}
