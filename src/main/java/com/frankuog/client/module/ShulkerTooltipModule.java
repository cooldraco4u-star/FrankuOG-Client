package com.frankuog.client.module;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.LinkedHashMap;
import java.util.Map;

/** Lists everything inside a shulker box in its tooltip. */
public class ShulkerTooltipModule extends Module {
    public ShulkerTooltipModule() {
        super("Shulker Tooltip", "Shows what is stored in shulker boxes.");
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!isEnabled()) return;
            if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof ShulkerBoxBlock)) return;
            ContainerComponent c = stack.get(DataComponentTypes.CONTAINER);
            if (c == null) return;
            Map<String, Integer> totals = new LinkedHashMap<>();
            for (ItemStack s : c.iterateNonEmpty()) totals.merge(s.getName().getString(), s.getCount(), Integer::sum);
            if (totals.isEmpty()) return;
            lines.add(Text.literal("Contents:").formatted(Formatting.GOLD));
            for (Map.Entry<String, Integer> e : totals.entrySet()) {
                lines.add(Text.literal(" " + e.getValue() + "x " + e.getKey()).formatted(Formatting.GRAY));
            }
        });
    }
    @Override public Item icon() { return Items.SHULKER_BOX; }
    @Override public Category category() { return Category.VISUAL; }
}
