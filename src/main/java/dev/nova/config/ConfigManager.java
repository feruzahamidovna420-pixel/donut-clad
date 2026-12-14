package dev.nova.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.nova.NovaClient;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigManager() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(NovaClient.MOD_ID + ".json");
    }

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            JsonObject s = new JsonObject();
            for (Setting setting : m.getSettings()) {
                s.add(setting.getName(), setting.save());
            }
            o.add("settings", s);
            root.add(m.getName(), o);
        }
        try {
            Files.writeString(file(), GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("[" + NovaClient.NAME + "] Config saqlanmadi: " + e.getMessage());
        }
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) return;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) return;
            JsonObject root = parsed.getAsJsonObject();
            for (Module m : ModuleManager.all()) {
                JsonElement me = root.get(m.getName());
                if (me == null || !me.isJsonObject()) continue;
                JsonObject o = me.getAsJsonObject();
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                JsonElement se = o.get("settings");
                if (se != null && se.isJsonObject()) {
                    JsonObject s = se.getAsJsonObject();
                    for (Setting setting : m.getSettings()) {
                        setting.load(s.get(setting.getName()));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[" + NovaClient.NAME + "] Config o'qilmadi: " + e.getMessage());
        }
    }
}
