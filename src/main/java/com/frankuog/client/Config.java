package com.frankuog.client;

import com.frankuog.client.module.Module;
import com.frankuog.client.module.ModuleManager;
import com.frankuog.client.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private Config() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("frankuog-client.json");
    }

    public static void load(ModuleManager mm) {
        try {
            Path p = path();
            if (!Files.exists(p)) return;
            JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
            if (!root.has("modules")) return;
            JsonObject mods = root.getAsJsonObject("modules");
            for (Module m : mm.all()) {
                if (!mods.has(m.getName()) || !mods.get(m.getName()).isJsonObject()) continue;
                JsonObject o = mods.getAsJsonObject(m.getName());
                if (m.isPersistent() && o.has("enabled")) m.setEnabledRaw(o.get("enabled").getAsBoolean());
                if (m.hasHud() && o.has("x") && o.has("y")) {
                    m.hudX = o.get("x").getAsInt();
                    m.hudY = o.get("y").getAsInt();
                    m.setPlaced(true);
                }
                if (o.has("settings")) {
                    JsonObject so = o.getAsJsonObject("settings");
                    for (Setting s : m.getSettings()) s.read(so);
                }
                if (o.has("extra") && o.get("extra").isJsonObject()) m.readExtra(o.getAsJsonObject("extra"));
            }
        } catch (Exception e) {
            FrankuOGClient.LOGGER.warn("Could not load config", e);
        }
    }

    public static void save(ModuleManager mm) {
        try {
            JsonObject root = new JsonObject();
            JsonObject mods = new JsonObject();
            for (Module m : mm.all()) {
                JsonObject o = new JsonObject();
                if (m.isPersistent()) o.addProperty("enabled", m.isEnabled());
                if (m.hasHud() && m.isPlaced()) {
                    o.addProperty("x", m.hudX);
                    o.addProperty("y", m.hudY);
                }
                JsonObject so = new JsonObject();
                for (Setting s : m.getSettings()) s.write(so);
                o.add("settings", so);
                JsonObject extra = new JsonObject();
                m.writeExtra(extra);
                o.add("extra", extra);
                mods.add(m.getName(), o);
            }
            root.add("modules", mods);
            Files.writeString(path(), GSON.toJson(root));
        } catch (Exception e) {
            FrankuOGClient.LOGGER.warn("Could not save config", e);
        }
    }
}
