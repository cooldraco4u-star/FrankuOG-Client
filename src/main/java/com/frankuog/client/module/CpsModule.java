package com.frankuog.client.module;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Approximate clicks-per-second counter (sampled once per game tick). */
public class CpsModule extends TextHudModule {
    private final Deque<Long> left = new ArrayDeque<>();
    private final Deque<Long> right = new ArrayDeque<>();
    private boolean lastLeft, lastRight;

    public CpsModule() { super("CPS Counter", "Shows left/right clicks per second."); }

    @Override public int defaultY(int sw, int sh) { return 146; }

    @Override
    public void onTick(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed();
        boolean r = mc.options.useKey.isPressed();
        if (l && !lastLeft) left.add(now);
        if (r && !lastRight) right.add(now);
        lastLeft = l;
        lastRight = r;
    }

    @Override
    protected List<String> lines(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        prune(left, now);
        prune(right, now);
        return List.of("CPS: " + left.size() + " | " + right.size());
    }

    private void prune(Deque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > 1000) q.pollFirst();
    }

    @Override public Item icon() { return Items.IRON_SWORD; }
}
