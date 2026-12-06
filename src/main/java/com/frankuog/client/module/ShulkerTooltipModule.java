package com.frankuog.client.module;

import com.frankuog.client.mixin.HandledScreenAccessor;
import com.frankuog.client.setting.BooleanSetting;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Hover a shulker box in any inventory to see everything inside it, as a grid, without opening it. */
public class ShulkerTooltipModule extends Module {
    private static final Map<String, Integer> COLORS = Map.ofEntries(
            Map.entry("white", 0xFFE6E6E6), Map.entry("orange", 0xFFF07613), Map.entry("magenta", 0xFFBD44B3),
            Map.entry("light_blue", 0xFF3AAFD9), Map.entry("yellow", 0xFFF8C627), Map.entry("lime", 0xFF70B919),
            Map.entry("pink", 0xFFED8DAC), Map.entry("gray", 0xFF3E4447), Map.entry("light_gray", 0xFF8E8E86),
            Map.entry("cyan", 0xFF158991), Map.entry("purple", 0xFF792AAC), Map.entry("blue", 0xFF35399D),
            Map.entry("brown", 0xFF724728), Map.entry("green", 0xFF546D1B), Map.entry("red", 0xFFA12722),
            Map.entry("black", 0xFF1D1D21));

    private final BooleanSetting counts = add(new BooleanSetting("Show Item Counts", true));

    public ShulkerTooltipModule() { super("Shulker Tooltip", "Shows what is inside a shulker box when you hover it."); }
    @Override public Item icon() { return Items.SHULKER_BOX; }
    @Override public Category category() { return Category.VISUAL; }

    public static void register(ModuleManager modules) {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof HandledScreen<?> hs)) return;
            ScreenEvents.afterRender(screen).register((s, ctx, mx, my, delta) ->
                    modules.get(ShulkerTooltipModule.class).draw(client, hs, ctx, mx, my));
        });
    }

    private void draw(MinecraftClient mc, HandledScreen<?> hs, DrawContext ctx, int mx, int my) {
        if (!isEnabled() || !hs.getScreenHandler().getCursorStack().isEmpty()) return;
        Slot hov = ((HandledScreenAccessor) hs).frankuog$getFocusedSlot();
        if (hov == null || !hov.hasStack()) return;
        ItemStack st = hov.getStack();
        String path = Registries.ITEM.getId(st.getItem()).getPath();
        if (!path.endsWith("shulker_box")) return;

        List<ItemStack> items = new ArrayList<>();
        ContainerComponent c = st.get(DataComponentTypes.CONTAINER);
        if (c != null) for (ItemStack s : c.iterateNonEmpty()) items.add(s);

        String colorName = path.equals("shulker_box") ? "" : path.substring(0, path.length() - "_shulker_box".length());
        int tint = COLORS.getOrDefault(colorName, 0xFF8B5FBF);

        int pw = 9 * 18 + 8, ph = 3 * 18 + 8;
        int x = Math.min(mx + 8, hs.width - pw - 4);
        int y = my - ph - 8;
        if (y < 4) y = Math.min(my + 20, hs.height - ph - 4);
        x = Math.max(4, x);

        ctx.fill(x - 1, y - 1, x + pw + 1, y + ph + 1, tint);
        ctx.fill(x, y, x + pw, y + ph, 0xF0100E14);
        for (int i = 0; i < 27; i++) {
            int cx = x + 4 + (i % 9) * 18, cy = y + 4 + (i / 9) * 18;
            ctx.fill(cx, cy, cx + 18, cy + 18, 0xFF2A2A30);
            ctx.fill(cx + 1, cy + 1, cx + 17, cy + 17, 0xFF1A1A1F);
        }
        for (int i = 0; i < items.size() && i < 27; i++) {
            int cx = x + 4 + (i % 9) * 18 + 1, cy = y + 4 + (i / 9) * 18 + 1;
            ctx.drawItem(items.get(i), cx, cy);
            if (counts.get()) ctx.drawStackOverlay(mc.textRenderer, items.get(i), cx, cy);
        }
    }
}
