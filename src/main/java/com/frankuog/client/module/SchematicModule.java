package com.frankuog.client.module;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.gui.SchematicScreen;
import com.frankuog.client.schematic.Schematic;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.ColorSetting;
import com.frankuog.client.setting.ModeSetting;
import com.frankuog.client.setting.NumberSetting;
import com.frankuog.client.util.Draw;
import com.frankuog.client.util.WorldToScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;
import java.nio.file.Path;

/**
 * Shows a .litematic build as outlines in your world so you can build it layer by layer.
 * Put files in .minecraft/schematics . Blue = missing block, red = wrong block.
 */
public class SchematicModule extends Module {
    public Schematic schem;
    public boolean placed;
    public int originX, originY, originZ;
    public int rotation;            // 0, 90, 180, 270
    public int layer;

    public final ModeSetting layerMode = add(new ModeSetting("Layers", "Current Layer", "Current Layer", "Up To Layer", "All Layers"));
    private final NumberSetting maxDistance = add(new NumberSetting("Render Distance", 32, 8, 64, 2));
    private final BooleanSetting showCorrect = add(new BooleanSetting("Show Correct Blocks", false));
    private final BooleanSetting fillMissing = add(new BooleanSetting("Tint Missing Blocks", true));
    private final ColorSetting missingColor = add(new ColorSetting("Missing Color", 0xFF55FFFF));
    private final ColorSetting wrongColor = add(new ColorSetting("Wrong Color", 0xFFFF5555));
    private final ColorSetting correctColor = add(new ColorSetting("Correct Color", 0xFF55FF55));

    private final KeyBinding layerUp = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.schematic_layer_up", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, FrankuOGClient.CATEGORY));
    private final KeyBinding layerDown = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.frankuog.schematic_layer_down", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_BRACKET, FrankuOGClient.CATEGORY));

    public SchematicModule() { super("Schematics", "Shows a .litematic build in your world, layer by layer.", GLFW.GLFW_KEY_J); }

    @Override public Item icon() { return Items.STRUCTURE_BLOCK; }
    @Override public Category category() { return Category.VISUAL; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new SchematicScreen(parent, this)); }

    public static Path folder() { return FabricLoader.getInstance().getGameDir().resolve("schematics"); }

    public void load(Path file) throws Exception {
        schem = Schematic.load(file);
        if (!isEnabled()) toggle();
        placed = false;
        layer = 0;
        rotation = 0;
    }

    public void placeHere(MinecraftClient mc) {
        if (mc.player == null || schem == null) return;
        originX = (int) Math.floor(mc.player.getX());
        originY = (int) Math.floor(mc.player.getY());
        originZ = (int) Math.floor(mc.player.getZ());
        placed = true;
        if (!isEnabled()) toggle();
    }

    public void unload() { schem = null; placed = false; }

    public int sizeX() { return schem == null ? 0 : (rotation % 180 == 0 ? schem.sizeX : schem.sizeZ); }
    public int sizeZ() { return schem == null ? 0 : (rotation % 180 == 0 ? schem.sizeZ : schem.sizeX); }

    /** World position of block i of the build after rotation. */
    public BlockPos worldPos(int i) {
        int x = schem.xs[i], z = schem.zs[i], rx, rz;
        switch (rotation) {
            case 90 -> { rx = schem.sizeZ - 1 - z; rz = x; }
            case 180 -> { rx = schem.sizeX - 1 - x; rz = schem.sizeZ - 1 - z; }
            case 270 -> { rx = z; rz = schem.sizeX - 1 - x; }
            default -> { rx = x; rz = z; }
        }
        return new BlockPos(originX + rx, originY + schem.ys[i], originZ + rz);
    }

    public static String idOf(BlockState s) { return Registries.BLOCK.getId(s.getBlock()).toString(); }

    @Override
    public void onTick(MinecraftClient mc) {
        while (layerUp.wasPressed()) if (schem != null) layer = Math.min(schem.sizeY - 1, layer + 1);
        while (layerDown.wasPressed()) if (schem != null) layer = Math.max(0, layer - 1);
    }

    @Override
    public void onOverlay(DrawContext ctx, MinecraftClient mc, float tp) {
        if (schem == null || !placed || mc.world == null) return;
        WorldToScreen w = WorldToScreen.create(mc, ctx, tp);
        if (w == null) return;

        double max = maxDistance.get();
        double max2 = max * max;
        boolean current = layerMode.is("Current Layer"), upTo = layerMode.is("Up To Layer");
        int drawn = 0, checked = 0;

        for (int i = 0; i < schem.count && drawn < 700 && checked < 30000; i++) {
            int y = schem.ys[i];
            if (current && y != layer) continue;
            if (upTo && y > layer) continue;
            BlockPos pos = worldPos(i);
            double dx = pos.getX() + 0.5 - w.camPos.x, dy = pos.getY() + 0.5 - w.camPos.y, dz = pos.getZ() + 0.5 - w.camPos.z;
            if (dx * dx + dy * dy + dz * dz > max2) continue;
            checked++;

            BlockState have = mc.world.getBlockState(pos);
            boolean isAir = have.isAir();
            boolean correct = idOf(have).equals(schem.names.get(schem.ids[i]));
            if (correct && !showCorrect.get()) continue;
            int color = correct ? correctColor.get() : (isAir ? missingColor.get() : wrongColor.get());

            Box box = new Box(pos).expand(-0.02);
            Draw.boxLines(ctx, w, box, color);
            if (!correct && isAir && fillMissing.get()) {
                Vec3d[] c = {
                        new Vec3d(box.minX, box.maxY, box.minZ), new Vec3d(box.maxX, box.maxY, box.minZ),
                        new Vec3d(box.maxX, box.maxY, box.maxZ), new Vec3d(box.minX, box.maxY, box.maxZ) };
                float[][] p = new float[4][];
                boolean ok = true;
                for (int k = 0; k < 4 && ok; k++) { p[k] = w.project(c[k]); ok = p[k] != null; }
                if (ok) Draw.fillQuad(ctx, p, 0x40000000 | (color & 0x00FFFFFF));
            }
            drawn++;
        }

        if (current) {
            String t = "Layer " + (layer + 1) + " / " + schem.sizeY + "    ([ and ] to change)";
            ctx.drawTextWithShadow(mc.textRenderer, t, ctx.getScaledWindowWidth() / 2 - mc.textRenderer.getWidth(t) / 2, 6, 0xFFFFA500);
        }
    }
}
