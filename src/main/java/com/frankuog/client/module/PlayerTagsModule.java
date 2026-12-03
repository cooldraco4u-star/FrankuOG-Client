package com.frankuog.client.module;

import com.frankuog.client.gui.PlayerTagsScreen;
import com.frankuog.client.setting.BooleanSetting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import java.util.ArrayList;
import java.util.List;

/**
 * Custom colored labels above players you pick by name (friends, teammates, targets).
 * Labels are drawn on screen from the player's position, and can be hidden behind walls.
 */
public class PlayerTagsModule extends Module {
    public static class TagPlayer {
        public String name = "";
        public String label = "";
        public int color = 0xFF00FFEE;
        public double size = 1.6;
        public double offset = 0;
        public double opacity = 25;
        public double distance = 10;
        public boolean shadow = true;
    }

    public final List<TagPlayer> players = new ArrayList<>();
    private final BooleanSetting hideBehindWalls = add(new BooleanSetting("Hide Behind Walls", true));
    private final BooleanSetting showDistance = add(new BooleanSetting("Show Distance", false));

    public PlayerTagsModule() { super("Player Tags", "Colored labels above players you choose."); }

    @Override public Item icon() { return Items.PLAYER_HEAD; }
    @Override public Category category() { return Category.VISUAL; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new PlayerTagsScreen(parent, this)); }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tickProgress) {
        if (mc.world == null || mc.player == null || players.isEmpty()) return;
        Entity ce = mc.getCameraEntity();
        if (ce == null) return;

        Vec3d camPos = ce.getCameraPosVec(tickProgress);
        float yaw = ce.getYaw(tickProgress), pitch = ce.getPitch(tickProgress);
        Vec3d fwd = Vec3d.fromPolar(pitch, yaw);
        double yawRad = Math.toRadians(yaw);
        Vec3d right = new Vec3d(-Math.cos(yawRad), 0, -Math.sin(yawRad));
        Vec3d up = right.crossProduct(fwd);

        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        double fov = mc.options.getFov().getValue() * ZoomModule.currentFactor();
        double tanHalf = Math.tan(Math.toRadians(fov) / 2.0);
        double aspect = sw / (double) sh;

        for (AbstractClientPlayerEntity p : mc.world.getPlayers()) {
            if (p == ce) continue;
            TagPlayer tp = find(p.getName().getString());
            if (tp == null) continue;

            Vec3d base = p.getLerpedPos(tickProgress);
            Vec3d anchor = base.add(0, p.getHeight() + 0.35, 0);
            Vec3d d = anchor.subtract(camPos);
            double z = d.dotProduct(fwd);
            if (z < 0.1) continue;

            if (hideBehindWalls.get()) {
                Vec3d target = base.add(0, p.getHeight() * 0.9, 0);
                HitResult hit = mc.world.raycast(new RaycastContext(camPos, target,
                        RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, ce));
                if (hit.getType() != HitResult.Type.MISS) continue;
            }

            double nx = d.dotProduct(right) / (z * tanHalf * aspect);
            double ny = d.dotProduct(up) / (z * tanHalf);
            if (Math.abs(nx) > 1.2 || Math.abs(ny) > 1.2) continue;
            float sx = (float) (sw / 2.0 + nx * sw / 2.0);
            float sy = (float) (sh / 2.0 - ny * sh / 2.0 - tp.offset);

            double dist = camPos.distanceTo(base);
            String text = tp.label.isEmpty() ? p.getName().getString() : tp.label;
            if (showDistance.get()) text += " " + (int) dist + "m";
            float scale = (float) (dist <= tp.distance ? tp.size : Math.min(tp.size, 1.0) * 0.75);

            int tw = mc.textRenderer.getWidth(text);
            int bw = tw + 8, bh = 13;
            int alpha = (int) Math.max(0, Math.min(255, tp.opacity * 2.55));
            int color = tp.color | 0xFF000000;

            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(sx, sy);
            ctx.getMatrices().scale(scale, scale);
            ctx.fill(-bw / 2, -bh, bw / 2, 0, alpha << 24);
            ctx.fill(-bw / 2, -1, bw / 2, 0, color);
            ctx.drawText(mc.textRenderer, text, -tw / 2, -bh + 3, color, tp.shadow);
            ctx.getMatrices().popMatrix();
        }
    }

    private TagPlayer find(String name) {
        for (TagPlayer t : players) if (!t.name.isEmpty() && t.name.equalsIgnoreCase(name)) return t;
        return null;
    }

    @Override
    public void writeExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (TagPlayer t : players) {
            JsonObject j = new JsonObject();
            j.addProperty("name", t.name);
            j.addProperty("label", t.label);
            j.addProperty("color", t.color);
            j.addProperty("size", t.size);
            j.addProperty("offset", t.offset);
            j.addProperty("opacity", t.opacity);
            j.addProperty("distance", t.distance);
            j.addProperty("shadow", t.shadow);
            arr.add(j);
        }
        o.add("players", arr);
    }

    @Override
    public void readExtra(JsonObject o) {
        players.clear();
        if (!o.has("players")) return;
        for (JsonElement e : o.getAsJsonArray("players")) {
            JsonObject j = e.getAsJsonObject();
            TagPlayer t = new TagPlayer();
            if (j.has("name")) t.name = j.get("name").getAsString();
            if (j.has("label")) t.label = j.get("label").getAsString();
            if (j.has("color")) t.color = j.get("color").getAsInt();
            if (j.has("size")) t.size = j.get("size").getAsDouble();
            if (j.has("offset")) t.offset = j.get("offset").getAsDouble();
            if (j.has("opacity")) t.opacity = j.get("opacity").getAsDouble();
            if (j.has("distance")) t.distance = j.get("distance").getAsDouble();
            if (j.has("shadow")) t.shadow = j.get("shadow").getAsBoolean();
            players.add(t);
        }
    }
}
