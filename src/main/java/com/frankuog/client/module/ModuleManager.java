package com.frankuog.client.module;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new WatermarkModule());
        modules.add(new ModuleListModule());
        modules.add(new ToggleSprintModule());
        modules.add(new ZoomModule());
        modules.add(new FullbrightModule());
        modules.add(new FreecamModule());
        modules.add(new NoHurtCamModule());
        modules.add(new PlayerTagsModule());
        modules.add(new InventoryPreviewModule());
        modules.add(new SpeedGraphModule());
        modules.add(new StatusTextModules.Saturation());
        modules.add(new StatusTextModules.ShieldStatus());
        modules.add(new StatusTextModules.ActionBar());
        modules.add(new RadarModule());
        modules.add(new PlayerHighlightModule());
        modules.add(new TargetEspModule());
        modules.add(new TrajectoriesModule());
        modules.add(new TntTimerModule());
        modules.add(new WaypointsModule());
        modules.add(new FlySpeedModule());
        modules.add(new HideHudModules.BossBar());
        modules.add(new HideHudModules.Scoreboard());
        modules.add(new BlockModules.Outline());
        modules.add(new BlockModules.Highlight());
        modules.add(new BlockModules.Place());
        modules.add(new ScreenModules.Ambience());
        modules.add(new ScreenModules.Fog());
        modules.add(new ScreenModules.GuiScale());
        modules.add(new ShulkerTooltipModule());
        modules.add(new CommandShortcutsModule());
        modules.add(new InventoryLayoutModule());
        modules.add(new WorldFeelModules.Time());
        modules.add(new WorldFeelModules.SmoothCamera());
        modules.add(new WorldFeelModules.PostProcessing());
        modules.add(new WorldFeelModules.DroppedItemPhysics());
        modules.add(new HitboxesModule());
        modules.add(new CrosshairModule());
        modules.add(new ScreenshotsModule());
        modules.add(new ResourcePacksModule());
        modules.add(new MenuModule());
        modules.add(new HealthIndicatorModule());
        modules.add(new ElytraIndicatorModule());
        modules.add(new ItemScrollerModule());
        modules.add(new ParticlesModule());
        modules.add(new CritColorModule());
        modules.add(new FreelookModule());
        modules.add(new SchematicModule());
        modules.add(new ToggleSneakModule());
        modules.add(new LowOverlayModule());
        modules.add(new TotemCounterModule());
        modules.add(new InfoModules.Fps());
        modules.add(new InfoModules.Coordinates());
        modules.add(new InfoModules.Direction());
        modules.add(new InfoModules.Ping());
        modules.add(new InfoModules.Speed());
        modules.add(new InfoModules.Clock());
        modules.add(new InfoModules.Biome());
        modules.add(new InfoModules.DayCounter());
        modules.add(new InfoModules.MemoryUsage());
        modules.add(new InfoModules.ServerAddress());
        modules.add(new KeystrokesModule());
        modules.add(new CpsModule());
        modules.add(new ArmorHudModule());
        modules.add(new PotionHudModule());
    }

    public List<Module> all() { return modules; }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        throw new IllegalArgumentException("No module of type " + type);
    }
}
