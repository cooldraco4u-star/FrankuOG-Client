package com.frankuog.client.module;

import com.frankuog.client.gui.CommandShortcutsScreen;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.List;

/** Short commands that expand to longer ones, e.g. /s  becomes  /gamemode survival. */
public class CommandShortcutsModule extends Module {
    public static class Alias { public String from = "", to = ""; }
    public final List<Alias> aliases = new ArrayList<>();

    public CommandShortcutsModule() {
        super("Command Shortcuts", "Fast command shortcuts like /s -> /gamemode survival.");
        ClientSendMessageEvents.MODIFY_COMMAND.register(cmd -> isEnabled() ? rewrite(cmd) : cmd);
    }

    private String rewrite(String cmd) {
        String[] parts = cmd.split(" ", 2);
        for (Alias a : aliases) {
            if (!a.from.isEmpty() && !a.to.isEmpty() && a.from.equalsIgnoreCase(parts[0])) {
                return a.to + (parts.length > 1 ? " " + parts[1] : "");
            }
        }
        return cmd;
    }

    @Override public Item icon() { return Items.COMMAND_BLOCK; }
    @Override public Category category() { return Category.MOVEMENT; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new CommandShortcutsScreen(parent, this)); }

    @Override
    public void writeExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (Alias a : aliases) {
            JsonObject j = new JsonObject();
            j.addProperty("from", a.from); j.addProperty("to", a.to);
            arr.add(j);
        }
        o.add("aliases", arr);
    }

    @Override
    public void readExtra(JsonObject o) {
        aliases.clear();
        if (!o.has("aliases")) return;
        for (JsonElement e : o.getAsJsonArray("aliases")) {
            JsonObject j = e.getAsJsonObject();
            Alias a = new Alias();
            if (j.has("from")) a.from = j.get("from").getAsString();
            if (j.has("to")) a.to = j.get("to").getAsString();
            aliases.add(a);
        }
    }
}
