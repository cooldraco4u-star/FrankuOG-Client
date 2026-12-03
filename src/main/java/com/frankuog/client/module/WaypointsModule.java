package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.gui.WaypointsScreen;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

/** Saved markers in the world. Press B to drop one where you stand. */
public class WaypointsModule extends Module {
    public static class Waypoint {
        public String name = "Waypoint";
        public double x, y, z;
        public int color = 0xFF00FFEE;
        public String dim = "minecraft:overworld";
    }

    public final List<Waypoint> points = new ArrayList<>();
    private final BooleanSetting showDistance = add(new BooleanSetting("Show Distance", true));
    private final NumberSetting maxDistance = add(new NumberSetting("Max Distance", 500, 50, 2000, 50));
    private final KeyBinding addKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.waypoint_add", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, FrankuOGClient.CATEGORY));

    public WaypointsModule() { super("Waypoints", "Saved markers you can see in the world."); }

    @Override public Item icon() { return Items.BLUE_BANNER; }
    @Override public Category category() { return Category.VISUAL; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new WaypointsScreen(parent, this)); }

    public static String dimension(MinecraftClient mc) {
        return mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
    }

    public Waypoint addHere(MinecraftClient mc) {
        Waypoint w = new Waypoint();
        w.name = "Waypoint " + (points.size() + 1);
        w.x = Math.floor(mc.player.getX()); w.y = Math.floor(mc.player.getY()); w.z = Math.floor(mc.player.getZ());
        w.dim = dimension(mc);
        w.color = new int[]{0xFF00FFEE, 0xFFFFD700, 0xFF3DFF1F, 0xFFFF3F6F, 0xFF1A6EEB}[points.size() % 5];
        points.add(w);
        return w;
    }

    @Override
    public void onTick(MinecraftClient mc) {
        while (addKey.wasPressed()) {
            Waypoint w = addHere(mc);
            mc.player.sendMessage(Text.literal("Added " + w.name), true);
        }
    }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (mc.world == null || points.isEmpty()) return;
        WorldToScreen ws = WorldToScreen.create(mc, ctx, tp);
        if (ws == null) return;
        String dim = dimension(mc);
        for (Waypoint p : points) {
            if (!p.dim.equals(dim)) continue;
            Vec3d at = new Vec3d(p.x + 0.5, p.y + 1.0, p.z + 0.5);
            double dist = ws.camPos.distanceTo(at);
            if (dist > maxDistance.get()) continue;
            float[] s = ws.project(at);
            if (s == null) continue;
            int x = (int) s[0], y = (int) s[1];
            ctx.fill(x - 3, y - 3, x + 4, y + 4, 0xFF000000);
            ctx.fill(x - 2, y - 2, x + 3, y + 3, p.color);
            String t = showDistance.get() ? p.name + " " + (int) dist + "m" : p.name;
            Draw.label(ctx, mc, t, x, y - 14, p.color);
        }
    }

    @Override
    public void writeExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (Waypoint p : points) {
            JsonObject j = new JsonObject();
            j.addProperty("name", p.name); j.addProperty("x", p.x); j.addProperty("y", p.y);
            j.addProperty("z", p.z); j.addProperty("color", p.color); j.addProperty("dim", p.dim);
            arr.add(j);
        }
        o.add("points", arr);
    }

    @Override
    public void readExtra(JsonObject o) {
        points.clear();
        if (!o.has("points")) return;
        for (JsonElement e : o.getAsJsonArray("points")) {
            JsonObject j = e.getAsJsonObject();
            Waypoint p = new Waypoint();
            if (j.has("name")) p.name = j.get("name").getAsString();
            if (j.has("x")) p.x = j.get("x").getAsDouble();
            if (j.has("y")) p.y = j.get("y").getAsDouble();
            if (j.has("z")) p.z = j.get("z").getAsDouble();
            if (j.has("color")) p.color = j.get("color").getAsInt();
            if (j.has("dim")) p.dim = j.get("dim").getAsString();
            points.add(p);
        }
    }
}
