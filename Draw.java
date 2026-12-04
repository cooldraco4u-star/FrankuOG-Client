package com.frankuog.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class Draw {
    private Draw() {}

    public static void outline(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        ctx.fill(x1, y1, x2, y1 + 1, color);
        ctx.fill(x1, y2 - 1, x2, y2, color);
        ctx.fill(x1, y1, x1 + 1, y2, color);
        ctx.fill(x2 - 1, y1, x2, y2, color);
    }

    /** Text centered on cx with a dark box behind it. */
    public static void label(DrawContext ctx, MinecraftClient mc, String text, int cx, int y, int color) {
        int w = mc.textRenderer.getWidth(text);
        ctx.fill(cx - w / 2 - 2, y - 1, cx + w / 2 + 2, y + 10, 0x90000000);
        ctx.drawTextWithShadow(mc.textRenderer, text, cx - w / 2, y, color);
    }

    public static void line(DrawContext ctx, float fx1, float fy1, float fx2, float fy2, int color, int thick) {
        int x1 = (int) fx1, y1 = (int) fy1, dx = (int) fx2 - x1, dy = (int) fy2 - y1;
        int n = Math.max(Math.abs(dx), Math.abs(dy));
        if (n == 0 || n > 1500) return;
        for (int i = 0; i <= n; i++) {
            int x = x1 + dx * i / n, y = y1 + dy * i / n;
            ctx.fill(x, y, x + thick, y + thick, color);
        }
    }

    /** Draws the 12 edges of a world-space box as lines on screen. */
    public static void box3D(DrawContext ctx, WorldToScreen w, Box b, int color, int thick) {
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                if ((i & bit) != 0) continue;
                Vec3d a = corner(b, i), c = corner(b, i | bit);
                float[] prev = null;
                for (int k = 0; k <= 10; k++) {
                    float[] s = w.project(a.lerp(c, k / 10.0));
                    if (prev != null && s != null) line(ctx, prev[0], prev[1], s[0], s[1], color, thick);
                    prev = s;
                }
            }
        }
    }

    private static Vec3d corner(Box b, int i) {
        return new Vec3d((i & 1) == 0 ? b.minX : b.maxX, (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
    }

    /** Dark panel with a thin border and an orange top accent. */
    public static void panel(DrawContext ctx, int x1, int y1, int x2, int y2) {
        ctx.fill(x1, y1, x2, y2, 0xFF2A2A2A);
        ctx.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, 0xFF111111);
        ctx.fill(x1 + 1, y1 + 1, x2 - 1, y1 + 2, 0xFFE8890C);
    }

    /** Fills a convex quad given 4 screen points (each {x, y}). */
    public static void fillQuad(DrawContext ctx, float[][] p, int color) {
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (float[] q : p) { minY = Math.min(minY, q[1]); maxY = Math.max(maxY, q[1]); }
        if (maxY - minY > 2000) return;
        for (int y = (int) Math.floor(minY); y <= (int) Math.ceil(maxY); y++) {
            float yc = y + 0.5f, xmin = Float.MAX_VALUE, xmax = -Float.MAX_VALUE;
            boolean any = false;
            for (int i = 0; i < 4; i++) {
                float[] a = p[i], b = p[(i + 1) % 4];
                if ((a[1] <= yc && b[1] > yc) || (b[1] <= yc && a[1] > yc)) {
                    float x = a[0] + (yc - a[1]) / (b[1] - a[1]) * (b[0] - a[0]);
                    xmin = Math.min(xmin, x); xmax = Math.max(xmax, x); any = true;
                }
            }
            if (any) ctx.fill((int) xmin, y, (int) Math.ceil(xmax), y + 1, color);
        }
    }
}
