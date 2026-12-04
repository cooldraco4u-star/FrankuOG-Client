package com.frankuog.client.module;

import com.frankuog.client.gui.InventoryLayoutScreen;
import com.frankuog.client.setting.BooleanSetting;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Save how your inventory is arranged (a "kit") and re-arrange it later with one click. */
public class InventoryLayoutModule extends Module {
    public static class Kit {
        public String name = "Kit";
        public String[] items = new String[36];
        public Kit() { java.util.Arrays.fill(items, ""); }
    }

    public final List<Kit> kits = new ArrayList<>();
    private final BooleanSetting saveLastDeath = add(new BooleanSetting("Save Last Death", true));
    private final Deque<int[]> moves = new ArrayDeque<>();
    private String[] lastAlive;
    private boolean deathHandled;

    public InventoryLayoutModule() { super("Inventory Layout", "Save and re-apply inventory kits."); }

    @Override public Item icon() { return Items.ENDER_CHEST; }
    @Override public Category category() { return Category.MOVEMENT; }
    @Override public boolean hasEditor() { return true; }
    @Override public void openEditor(MinecraftClient mc, Screen parent) { mc.setScreen(new InventoryLayoutScreen(parent, this)); }

    public static String[] snapshot(MinecraftClient mc) {
        String[] out = new String[36];
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            out[i] = s.isEmpty() ? "" : Registries.ITEM.getId(s.getItem()).toString();
        }
        return out;
    }

    public void saveKit(Kit kit, MinecraftClient mc) { kit.items = snapshot(mc); }

    /** Works out which stacks to swap, then performs one swap per tick. */
    public void apply(Kit kit, MinecraftClient mc) {
        if (mc.player == null) return;
        String[] cur = snapshot(mc);
        moves.clear();
        for (int t = 0; t < 36; t++) {
            String want = kit.items[t];
            if (want == null || want.isEmpty() || want.equals(cur[t])) continue;
            int src = -1;
            for (int s = 0; s < 36; s++) {
                if (s == t || !want.equals(cur[s])) continue;
                if (kit.items[s] != null && kit.items[s].equals(cur[s])) continue;   // already where it belongs
                src = s;
                break;
            }
            if (src < 0) continue;
            moves.add(new int[]{src, t});
            String tmp = cur[t]; cur[t] = cur[src]; cur[src] = tmp;
        }
        if (!isEnabled()) toggle();
        mc.player.sendMessage(Text.literal(moves.isEmpty() ? "Inventory already matches this kit."
                : "Applying kit (" + moves.size() + " moves)..."), true);
    }

    private static int slotId(int invIndex) { return invIndex < 9 ? 36 + invIndex : invIndex; }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player.getHealth() > 0) {
            lastAlive = snapshot(mc);
            deathHandled = false;
        } else if (!deathHandled && lastAlive != null && saveLastDeath.get()) {
            deathHandled = true;
            Kit k = null;
            for (Kit x : kits) if (x.name.equals("Last Death")) k = x;
            if (k == null) { k = new Kit(); k.name = "Last Death"; kits.add(k); }
            k.items = lastAlive.clone();
        }

        if (moves.isEmpty() || mc.interactionManager == null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        int[] m = moves.poll();
        int a = slotId(m[0]), b = slotId(m[1]);
        mc.interactionManager.clickSlot(0, a, 0, SlotActionType.PICKUP, mc.player);
        mc.interactionManager.clickSlot(0, b, 0, SlotActionType.PICKUP, mc.player);
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) {
            mc.interactionManager.clickSlot(0, a, 0, SlotActionType.PICKUP, mc.player);
        }
    }

    @Override
    public void writeExtra(JsonObject o) {
        JsonArray arr = new JsonArray();
        for (Kit k : kits) {
            JsonObject j = new JsonObject();
            j.addProperty("name", k.name);
            JsonArray items = new JsonArray();
            for (String s : k.items) items.add(s == null ? "" : s);
            j.add("items", items);
            arr.add(j);
        }
        o.add("kits", arr);
    }

    @Override
    public void readExtra(JsonObject o) {
        kits.clear();
        if (!o.has("kits")) return;
        for (JsonElement e : o.getAsJsonArray("kits")) {
            JsonObject j = e.getAsJsonObject();
            Kit k = new Kit();
            if (j.has("name")) k.name = j.get("name").getAsString();
            if (j.has("items")) {
                JsonArray items = j.getAsJsonArray("items");
                for (int i = 0; i < 36 && i < items.size(); i++) k.items[i] = items.get(i).getAsString();
            }
            kits.add(k);
        }
    }
}
