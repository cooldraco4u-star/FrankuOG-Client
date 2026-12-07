package com.frankuog.client.gui;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.Updater;
import com.frankuog.client.util.Draw;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Shows the new version, what changed, and downloads it. */
public class UpdateScreen extends Screen {
    private static final int ORANGE = 0xFFE8890C;
    private final Screen parent;
    private ButtonWidget primary, close;
    private int px, py, pw, ph;

    public UpdateScreen(Screen parent) {
        super(Text.literal("Update"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        pw = Math.min(width - 40, 400);
        ph = Math.min(height - 40, 270);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        primary = addDrawableChild(ButtonWidget.builder(Text.literal("Update Now"), b -> {
            switch (Updater.state) {
                case AVAILABLE, ERROR -> Updater.download();
                case UP_TO_DATE, NO_RELEASE -> Updater.check();
                case READY -> close();
                default -> { }
            }
        }).dimensions(px + 16, py + ph - 30, 150, 20).build());
        close = addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
                .dimensions(px + pw - 166, py + ph - 30, 150, 20).build());
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Draw.panel(ctx, px, py, px + pw, py + ph);
        Updater.State st = Updater.state;
        primary.setMessage(Text.literal(switch (st) {
            case AVAILABLE -> "Update Now";
            case ERROR -> "Try Again";
            case READY -> "OK";
            case UP_TO_DATE, NO_RELEASE -> "Check Again";
            default -> "Please wait...";
        }));
        primary.active = st != Updater.State.CHECKING && st != Updater.State.DOWNLOADING;
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, FrankuOGClient.LOGO, px + 14, py + 12, 0f, 0f, 28, 28, 64, 64, 64, 64);
        ctx.drawTextWithShadow(textRenderer, "FRANKUOG CLIENT UPDATE", px + 50, py + 16, 0xFFFFA500);
        ctx.drawTextWithShadow(textRenderer, "Installed: v" + Updater.current(), px + 50, py + 28, 0xFF8A8FA0);

        int y = py + 52;
        switch (st) {
            case AVAILABLE -> {
                ctx.drawTextWithShadow(textRenderer, "New version available:  v" + Updater.latest, px + 16, y, 0xFF55FF55);
                y += 16;
                ctx.drawTextWithShadow(textRenderer, "WHAT'S NEW", px + 16, y, 0xFF9AA5B1);
                y += 12;
                for (String line : Updater.notes.split("\r?\n")) {
                    if (y > py + ph - 44) break;
                    String t = line.replaceFirst("^#+\\s*", "").replaceFirst("^[-*]\\s*", "- ").trim();
                    if (t.isEmpty()) continue;
                    ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(t, pw - 32), px + 16, y, 0xFFEAEAEA);
                    y += 11;
                }
            }
            case DOWNLOADING -> {
                ctx.drawTextWithShadow(textRenderer, "Downloading v" + Updater.latest + " ...", px + 16, y, 0xFFEAEAEA);
                ctx.fill(px + 16, y + 18, px + pw - 16, y + 30, 0xFF2C303C);
                ctx.fill(px + 17, y + 19, px + 17 + (int) ((pw - 34) * Updater.progress / 100.0), y + 29, ORANGE);
                String pct = Updater.progress + "%";
                ctx.drawTextWithShadow(textRenderer, pct, px + pw / 2 - textRenderer.getWidth(pct) / 2, y + 36, 0xFFAAAAAA);
            }
            case READY -> {
                ctx.drawTextWithShadow(textRenderer, "Update downloaded!", px + 16, y, 0xFF55FF55);
                ctx.drawTextWithShadow(textRenderer, "Close Minecraft and open it again to use v" + Updater.latest + ".", px + 16, y + 16, 0xFFEAEAEA);
                ctx.drawTextWithShadow(textRenderer, "The old version is removed automatically.", px + 16, y + 30, 0xFF8A8FA0);
            }
            case ERROR -> {
                ctx.drawTextWithShadow(textRenderer, "Something went wrong:", px + 16, y, 0xFFFF5555);
                ctx.drawTextWithShadow(textRenderer, Updater.error, px + 16, y + 14, 0xFFEAEAEA);
            }
            case CHECKING -> ctx.drawTextWithShadow(textRenderer, "Checking for updates...", px + 16, y, 0xFFEAEAEA);
            case NO_RELEASE -> {
                ctx.drawTextWithShadow(textRenderer, "No published version found yet.", px + 16, y, 0xFFEAEAEA);
                ctx.drawTextWithShadow(textRenderer, "You are on the newest build you have.", px + 16, y + 14, 0xFF8A8FA0);
            }
            default -> ctx.drawTextWithShadow(textRenderer, "You are up to date!  (v" + Updater.current() + ")", px + 16, y, 0xFF55FF55);
        }
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
