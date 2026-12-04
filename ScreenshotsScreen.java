package com.frankuog.client.gui;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.util.Draw;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/** Lists the screenshots in your screenshots folder; open one or the whole folder. */
public class ScreenshotsScreen extends Screen {
    private static final int ROW = 22;
    private final Screen parent;
    private final List<File> files = new ArrayList<>();
    private int sel = -1;
    private double scroll;
    private int lx, lw;

    public ScreenshotsScreen(Screen parent) {
        super(Text.literal("Screenshots"));
        this.parent = parent;
    }

    private File dir() { return new File(client.runDirectory, "screenshots"); }

    private void reload() {
        files.clear();
        File[] list = dir().listFiles((d, n) -> n.toLowerCase().endsWith(".png"));
        if (list != null) {
            Arrays.sort(list, Comparator.comparingLong(File::lastModified).reversed());
            files.addAll(Arrays.asList(list));
        }
        sel = files.isEmpty() ? -1 : Math.min(Math.max(sel, 0), files.size() - 1);
    }

    @Override
    protected void init() {
        lw = Math.min(width - 40, 520);
        lx = (width - lw) / 2;
        reload();
        int by = height - 36, bw = (lw - 18) / 4;
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Selected"), b -> {
            if (sel >= 0 && sel < files.size()) open(files.get(sel));
        }).dimensions(lx, by, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Open Folder"), b -> {
            dir().mkdirs();
            open(dir());
        }).dimensions(lx + bw + 6, by, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Refresh"), b -> reload())
                .dimensions(lx + (bw + 6) * 2, by, bw, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(lx + (bw + 6) * 3, by, bw, 20).build());
    }

    private static void open(File f) {
        String os = System.getProperty("os.name", "").toLowerCase();
        try {
            if (os.contains("win")) new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", f.getAbsolutePath()).start();
            else if (os.contains("mac")) new ProcessBuilder("open", f.getAbsolutePath()).start();
            else new ProcessBuilder("xdg-open", f.getAbsolutePath()).start();
        } catch (Exception e) {
            FrankuOGClient.LOGGER.warn("Could not open {}", f, e);
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, lx - 8, 30, lx + lw + 8, height - 44);
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, lx - 8, 4, 0f, 0f, 22, 22, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG SCREENSHOTS", lx + 20, 11, 0xFFFFA500);
        String count = files.size() + " screenshots";
        ctx.drawTextWithShadow(textRenderer, count, lx + lw - textRenderer.getWidth(count), 11, 0xFF888888);

        if (files.isEmpty()) {
            ctx.drawTextWithShadow(textRenderer, "No screenshots yet. Press F2 in game to take one.", lx + 6, 46, 0xFF888888);
            return;
        }
        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy  HH:mm");
        ctx.enableScissor(lx - 6, 38, lx + lw + 6, height - 46);
        for (int i = 0; i < files.size(); i++) {
            int y = 40 + i * ROW - (int) scroll;
            if (y + ROW < 38 || y > height - 46) continue;
            File f = files.get(i);
            boolean s = i == sel;
            ctx.fill(lx, y, lx + lw, y + ROW - 2, s ? 0xFFE8890C : 0xFF2A2A2A);
            ctx.fill(lx + 1, y + 1, lx + lw - 1, y + ROW - 3, s ? 0xFF2A1A08 : 0xFF181818);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(f.getName(), lw - 190), lx + 8, y + 6, 0xFFFFFFFF);
            String info = fmt.format(new Date(f.lastModified())) + "   " + (f.length() / 1024) + " KB";
            ctx.drawTextWithShadow(textRenderer, info, lx + lw - 8 - textRenderer.getWidth(info), y + 6, 0xFF9AA5B1);
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() != 0 || click.x() < lx || click.x() >= lx + lw || click.y() < 38 || click.y() >= height - 46) return false;
        int i = (int) ((click.y() - 40 + scroll) / ROW);
        if (i >= 0 && i < files.size()) {
            sel = i;
            if (doubled) open(files.get(i));
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        double max = Math.max(0, files.size() * ROW - (height - 46 - 40));
        scroll = Math.max(0, Math.min(scroll - v * 24, max));
        return true;
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
