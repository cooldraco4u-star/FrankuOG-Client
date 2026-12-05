package com.frankuog.client.module;

import com.frankuog.client.mixin.HandledScreenAccessor;
import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Move items quickly in inventories and chests:
 *  - scroll over a slot: scroll DOWN sends items to the other inventory, scroll UP pulls the same item in.
 *  - Shift + scroll moves the whole stack, Ctrl + scroll moves every stack of that item.
 *  - hold Shift and drag across slots to move them all.
 */
public class ItemScrollerModule extends Module {
    private final NumberSetting perScroll = add(new NumberSetting("Items Per Scroll", 1, 1, 64, 1));
    private final BooleanSetting shiftStack = add(new BooleanSetting("Shift + Scroll = Whole Stack", true));
    private final BooleanSetting ctrlAll = add(new BooleanSetting("Ctrl + Scroll = All Of That Item", true));
    private final BooleanSetting shiftDrag = add(new BooleanSetting("Shift + Drag Moves Stacks", true));
    private final BooleanSetting invert = add(new BooleanSetting("Invert Scroll", false));

    private final Set<Integer> dragged = new HashSet<>();
    private boolean dragging;

    public ItemScrollerModule() { super("Item Scroller", "Scroll or drag to move items between inventories."); }
    @Override public Item icon() { return Items.HOPPER; }
    @Override public Category category() { return Category.MOVEMENT; }

    /** Called once from the main class: hooks the scroll wheel on every inventory-type screen. */
    public static void register(ModuleManager modules) {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof HandledScreen<?> hs)) return;
            ScreenMouseEvents.allowMouseScroll(screen).register((s, mx, my, hAmt, vAmt) ->
                    !modules.get(ItemScrollerModule.class).handleScroll(client, hs, vAmt));
        });
    }

    private static boolean key(MinecraftClient mc, int glfwKey) {
        return GLFW.glfwGetKey(mc.getWindow().getHandle(), glfwKey) == GLFW.GLFW_PRESS;
    }

    // ---- which slots count as "the other inventory" ----
    private static int group(Slot s) {
        if (!(s.inventory instanceof PlayerInventory)) return 2;      // chest, furnace, crafting grid, ...
        int i = s.getIndex();
        if (i >= 36) return -1;                                       // armor / offhand
        return i < 9 ? 0 : 1;                                         // hotbar / main inventory
    }

    private static List<Slot> otherSlots(ScreenHandler h, Slot hov) {
        List<Slot> out = new ArrayList<>();
        int g = group(hov);
        if (g < 0) return out;
        boolean playerScreen = h instanceof PlayerScreenHandler;
        for (Slot s : h.slots) {
            if (s == hov || !s.isEnabled()) continue;
            int sg = group(s);
            if (playerScreen) {
                if ((g == 0 && sg == 1) || (g == 1 && sg == 0)) out.add(s);
            } else if (g == 2) {
                if (sg == 0 || sg == 1) out.add(s);
            } else if (sg == 2) {
                out.add(s);
            }
        }
        return out;
    }

    private static void click(MinecraftClient mc, ScreenHandler h, int slotId, int button, SlotActionType type) {
        mc.interactionManager.clickSlot(h.syncId, slotId, button, type, mc.player);
    }

    private static void moveItems(MinecraftClient mc, ScreenHandler h, Slot from, Slot to, int count) {
        click(mc, h, from.id, 0, SlotActionType.PICKUP);
        for (int i = 0; i < count; i++) {
            ItemStack cursor = h.getCursorStack();
            if (cursor.isEmpty()) break;
            int before = cursor.getCount();
            click(mc, h, to.id, 1, SlotActionType.PICKUP);
            if (h.getCursorStack().getCount() == before) break;       // target refused
        }
        if (!h.getCursorStack().isEmpty()) click(mc, h, from.id, 0, SlotActionType.PICKUP);
    }

    /** Returns true if the scroll was used (so the game does not also use it). */
    public boolean handleScroll(MinecraftClient mc, HandledScreen<?> hs, double amount) {
        if (!isEnabled() || mc.player == null || mc.interactionManager == null || amount == 0) return false;
        ScreenHandler h = hs.getScreenHandler();
        if (!h.getCursorStack().isEmpty()) return false;
        Slot hov = ((HandledScreenAccessor) hs).frankuog$getFocusedSlot();
        if (hov == null || !hov.hasStack()) return false;

        boolean send = (amount < 0) != invert.get();                  // scroll down = send away
        boolean shift = key(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || key(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean ctrl = key(mc, GLFW.GLFW_KEY_LEFT_CONTROL) || key(mc, GLFW.GLFW_KEY_RIGHT_CONTROL);
        ItemStack stack = hov.getStack();
        List<Slot> others = otherSlots(h, hov);

        if (send) {
            if (ctrl && ctrlAll.get()) {
                for (Slot s : new ArrayList<>(h.slots)) {
                    if (s.isEnabled() && s.hasStack() && group(s) == group(hov)
                            && ItemStack.areItemsAndComponentsEqual(s.getStack(), stack)) {
                        click(mc, h, s.id, 0, SlotActionType.QUICK_MOVE);
                    }
                }
                return true;
            }
            if (shift && shiftStack.get()) {
                click(mc, h, hov.id, 0, SlotActionType.QUICK_MOVE);
                return true;
            }
            Slot target = null;
            for (Slot s : others) {                                   // same item with room first
                if (s.hasStack() && ItemStack.areItemsAndComponentsEqual(s.getStack(), stack)
                        && s.getStack().getCount() < s.getStack().getMaxCount()) { target = s; break; }
            }
            if (target == null) {
                for (Slot s : others) if (!s.hasStack() && s.canInsert(stack)) { target = s; break; }
            }
            if (target == null) return false;
            moveItems(mc, h, hov, target, perScroll.intValue());
            return true;
        }

        // scroll up: pull the same item in from the other inventory
        if (stack.getCount() >= stack.getMaxCount()) return false;
        Slot src = null;
        for (Slot s : others) {
            if (s.hasStack() && ItemStack.areItemsAndComponentsEqual(s.getStack(), stack)) { src = s; break; }
        }
        if (src == null) return false;
        int room = Math.min(perScroll.intValue(), stack.getMaxCount() - stack.getCount());
        moveItems(mc, h, src, hov, room);
        return true;
    }

    /** Shift + drag across slots to move each stack. */
    @Override
    public void onTick(MinecraftClient mc) {
        if (!(mc.currentScreen instanceof HandledScreen<?> hs) || !shiftDrag.get() || mc.interactionManager == null) {
            dragging = false;
            dragged.clear();
            return;
        }
        boolean shift = key(mc, GLFW.GLFW_KEY_LEFT_SHIFT) || key(mc, GLFW.GLFW_KEY_RIGHT_SHIFT);
        boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (!(shift && down)) { dragging = false; dragged.clear(); return; }

        Slot hov = ((HandledScreenAccessor) hs).frankuog$getFocusedSlot();
        if (hov == null) return;
        if (!dragging) {                       // the first slot was already shift-clicked by the game itself
            dragging = true;
            dragged.add(hov.id);
            return;
        }
        if (dragged.add(hov.id) && hov.hasStack() && hov.isEnabled()) {
            click(mc, hs.getScreenHandler(), hov.id, 0, SlotActionType.QUICK_MOVE);
        }
    }
}
