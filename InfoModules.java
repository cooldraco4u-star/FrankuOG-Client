package com.frankuog.client.module;

import com.frankuog.client.setting.BooleanSetting;
import com.frankuog.client.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Small info-text modules. Each one is its own card, with its own position and settings. */
public final class InfoModules {
    private InfoModules() {}

    private static String pretty(String s) {
        StringBuilder out = new StringBuilder();
        for (String w : s.split("[_ ]")) {
            if (w.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return out.toString();
    }

    public static class Fps extends TextHudModule {
        private final BooleanSetting label = add(new BooleanSetting("Show Label", true));
        public Fps() { super("FPS", "Shows your frames per second."); }
        @Override public int defaultY(int sw, int sh) { return 26; }
        @Override public Item icon() { return Items.REDSTONE_TORCH; }
        @Override protected List<String> lines(MinecraftClient mc) {
            return List.of((label.get() ? "FPS: " : "") + mc.getCurrentFps());
        }
    }

    public static class Coordinates extends TextHudModule {
        private final NumberSetting decimals = add(new NumberSetting("Decimals", 1, 0, 2, 1));
        private final BooleanSetting nether = add(new BooleanSetting("Nether Conversion", false));
        public Coordinates() { super("Coordinates", "Shows your XYZ position."); }
        @Override public int defaultY(int sw, int sh) { return 38; }
        @Override public Item icon() { return Items.MAP; }
        @Override protected List<String> lines(MinecraftClient mc) {
            List<String> out = new ArrayList<>();
            if (mc.player == null) return out;
            String f = "%." + decimals.intValue() + "f";
            out.add(String.format("XYZ: " + f + " " + f + " " + f,
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            if (nether.get() && mc.world != null) {
                boolean inNether = mc.world.getRegistryKey() == World.NETHER;
                double k = inNether ? 8.0 : 1.0 / 8.0;
                out.add(String.format((inNether ? "Overworld: " : "Nether: ") + f + " " + f,
                        mc.player.getX() * k, mc.player.getZ() * k));
            }
            return out;
        }
    }

    public static class Direction extends TextHudModule {
        private final BooleanSetting degrees = add(new BooleanSetting("Show Degrees", true));
        public Direction() { super("Direction", "Shows which way you are facing."); }
        @Override public int defaultY(int sw, int sh) { return 50; }
        @Override public Item icon() { return Items.COMPASS; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.player == null) return List.of();
            String s = "Facing: " + pretty(mc.player.getHorizontalFacing().asString());
            if (degrees.get()) s += String.format(" (%.0f)", MathHelper.wrapDegrees(mc.player.getYaw()));
            return List.of(s);
        }
    }

    public static class Ping extends TextHudModule {
        public Ping() { super("Ping", "Shows your latency to the server."); }
        @Override public int defaultY(int sw, int sh) { return 62; }
        @Override public Item icon() { return Items.LEAD; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.player == null || mc.getNetworkHandler() == null) return List.of();
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return List.of("Ping: " + (e == null ? "--" : e.getLatency() + " ms"));
        }
    }

    public static class Speed extends TextHudModule {
        private double lastX, lastZ, shown;
        private boolean hasLast;
        public Speed() { super("Speed", "Shows how fast you are moving (blocks per second)."); }
        @Override public int defaultY(int sw, int sh) { return 74; }
        @Override public Item icon() { return Items.SUGAR; }
        @Override public void onTick(MinecraftClient mc) {
            double x = mc.player.getX(), z = mc.player.getZ();
            if (hasLast) {
                double v = Math.sqrt((x - lastX) * (x - lastX) + (z - lastZ) * (z - lastZ)) * 20.0;
                shown += (v - shown) * 0.3;
            }
            lastX = x; lastZ = z; hasLast = true;
        }
        @Override protected List<String> lines(MinecraftClient mc) {
            return List.of(String.format("Speed: %.1f b/s", shown));
        }
    }

    public static class Clock extends TextHudModule {
        private final BooleanSetting h24 = add(new BooleanSetting("24 Hour", true));
        private final BooleanSetting seconds = add(new BooleanSetting("Show Seconds", false));
        public Clock() { super("Clock", "Shows your real-world time."); }
        @Override public int defaultY(int sw, int sh) { return 86; }
        @Override public Item icon() { return Items.CLOCK; }
        @Override protected List<String> lines(MinecraftClient mc) {
            String pattern = (h24.get() ? "HH:mm" : "hh:mm") + (seconds.get() ? ":ss" : "") + (h24.get() ? "" : " a");
            return List.of(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern)));
        }
    }

    public static class Biome extends TextHudModule {
        public Biome() { super("Biome", "Shows the biome you are in."); }
        @Override public int defaultY(int sw, int sh) { return 98; }
        @Override public Item icon() { return Items.OAK_SAPLING; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.player == null || mc.world == null) return List.of();
            String id = mc.world.getBiome(mc.player.getBlockPos()).getKey()
                    .map(k -> k.getValue().getPath()).orElse("unknown");
            return List.of("Biome: " + pretty(id));
        }
    }

    public static class DayCounter extends TextHudModule {
        public DayCounter() { super("Day Counter", "Shows how many in-game days have passed."); }
        @Override public int defaultY(int sw, int sh) { return 110; }
        @Override public Item icon() { return Items.DAYLIGHT_DETECTOR; }
        @Override protected List<String> lines(MinecraftClient mc) {
            if (mc.world == null) return List.of();
            return List.of("Day: " + (mc.world.getTimeOfDay() / 24000L));
        }
    }

    public static class MemoryUsage extends TextHudModule {
        private final BooleanSetting percent = add(new BooleanSetting("Show Percent", false));
        public MemoryUsage() { super("Memory Usage", "Shows how much memory the game is using."); }
        @Override public int defaultY(int sw, int sh) { return 122; }
        @Override public Item icon() { return Items.COMPARATOR; }
        @Override protected List<String> lines(MinecraftClient mc) {
            Runtime r = Runtime.getRuntime();
            long used = (r.totalMemory() - r.freeMemory()) / 1048576L;
            long max = r.maxMemory() / 1048576L;
            String s = "Memory: " + used + "/" + max + " MB";
            if (percent.get()) s += " (" + (used * 100 / Math.max(1, max)) + "%)";
            return List.of(s);
        }
    }

    public static class ServerAddress extends TextHudModule {
        public ServerAddress() { super("Server Address", "Shows the server you are connected to."); }
        @Override public int defaultY(int sw, int sh) { return 134; }
        @Override public Item icon() { return Items.ENDER_PEARL; }
        @Override protected List<String> lines(MinecraftClient mc) {
            ServerInfo si = mc.getCurrentServerEntry();
            return List.of(si == null ? "Singleplayer" : si.address);
        }
    }
}
