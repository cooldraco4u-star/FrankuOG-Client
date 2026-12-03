package com.frankuog.client;

import com.frankuog.client.gui.ClickGuiScreen;
import com.frankuog.client.gui.HudEditorScreen;
import com.frankuog.client.module.FreecamModule;
import com.frankuog.client.module.HideHudModules;
import com.frankuog.client.module.ScreenModules;
import com.frankuog.client.module.Module;
import com.frankuog.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FrankuOGClient implements ClientModInitializer {
    public static final String ID = "frankuog";
    public static final String NAME = "FrankuOG Client";
    public static final Logger LOGGER = LoggerFactory.getLogger(ID);
    public static final Identifier LOGO = Identifier.of(ID, "textures/gui/logo.png");
    public static final KeyBinding.Category CATEGORY = KeyBinding.Category.create(Identifier.of(ID, "main"));
    public static final ModuleManager MODULES = new ModuleManager();
    private static KeyBinding guiKey;

    @Override
    public void onInitializeClient() {
        Config.load(MODULES);

        guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.frankuog.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            ScrollHook.install(mc);
            if (mc.player == null) return;
            for (Module m : MODULES.all()) if (m.isEnabled()) m.onPreTick(mc);
        });

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.wasPressed()) {
                if (mc.player != null && mc.world != null && mc.currentScreen == null) {
                    mc.setScreen(new ClickGuiScreen());
                }
            }
            if (mc.player == null) return;
            for (Module m : MODULES.all()) {
                while (m.getToggleKey().wasPressed()) {
                    if (mc.currentScreen == null) m.toggle();
                }
                if (m.isEnabled()) m.onTick(mc);
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                MODULES.get(FreecamModule.class).reset());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save(MODULES));

        HudElementRegistry.replaceElement(VanillaHudElements.BOSS_BAR, parent -> (ctx, tc) -> {
            if (!MODULES.get(HideHudModules.BossBar.class).isEnabled()) parent.render(ctx, tc);
        });
        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, parent -> (ctx, tc) -> {
            if (MODULES.get(HideHudModules.Scoreboard.class).isEnabled()) return;
            ScreenModules.ScoreboardTweak t = MODULES.get(ScreenModules.ScoreboardTweak.class);
            if (!t.isEnabled()) { parent.render(ctx, tc); return; }
            float sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(0f, t.offset());
            ctx.getMatrices().translate(sw, sh / 2f);
            ctx.getMatrices().scale(t.scaleValue(), t.scaleValue());
            ctx.getMatrices().translate(-sw, -sh / 2f);
            parent.render(ctx, tc);
            ctx.getMatrices().popMatrix();
        });
        HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, parent -> (ctx, tc) -> {
            ScreenModules.GuiScale g = MODULES.get(ScreenModules.GuiScale.class);
            if (!g.isEnabled()) { parent.render(ctx, tc); return; }
            float sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(sw / 2f, sh);
            ctx.getMatrices().scale(g.hotbarScale(), g.hotbarScale());
            ctx.getMatrices().translate(-sw / 2f, -sh);
            parent.render(ctx, tc);
            ctx.getMatrices().popMatrix();
        });
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, parent -> (ctx, tc) -> {
            ScreenModules.GuiScale g = MODULES.get(ScreenModules.GuiScale.class);
            if (!g.isEnabled()) { parent.render(ctx, tc); return; }
            float sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(sw / 2f, sh / 2f);
            ctx.getMatrices().scale(g.crosshairScale(), g.crosshairScale());
            ctx.getMatrices().translate(-sw / 2f, -sh / 2f);
            parent.render(ctx, tc);
            ctx.getMatrices().popMatrix();
        });

        HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS,
                Identifier.of(ID, "hud"), FrankuOGClient::renderHud);
    }

    private static void renderHud(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        for (Module m : MODULES.all()) if (m.isEnabled()) m.onFrame(mc);

        if (mc.options.hudHidden || mc.currentScreen instanceof HudEditorScreen) return;

        float tickProgress = tickCounter.getTickProgress(false);
        for (Module m : MODULES.all()) if (m.isEnabled()) m.onOverlay(ctx, mc, tickProgress);

        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        for (Module m : MODULES.all()) {
            if (!m.isEnabled() || !m.hasHud()) continue;
            m.ensurePlaced(sw, sh);
            int w = m.getHudWidth(mc), h = m.getHudHeight(mc);
            if (w <= 0 || h <= 0) continue;
            m.renderHud(ctx, mc, m.clampX(sw, w), m.clampY(sh, h));
        }
    }
}
