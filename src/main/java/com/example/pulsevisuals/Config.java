package com.example.pulsevisuals;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static final String[] TABS = {"Visuals", "HUD", "Utilities"};

    public record Module(String id, String name, int tab) {
        public String about() {
            return ABOUT.getOrDefault(id, name);
        }
    }

    private static final Map<String, String> ABOUT = Map.ofEntries(
            Map.entry("full_bright", "Ночное зрение на клиенте (клавиша K)"),
            Map.entry("crosshair", "Свой прицел"),
            Map.entry("jump_circles", "Круг из частиц при прыжке"),
            Map.entry("hit_particles", "Частицы при ударе"),
            Map.entry("hit_sound", "Звук при ударе"),
            Map.entry("no_weather", "Убирает дождь и грозу"),
            Map.entry("watermark", "Ник, пинг и FPS"),
            Map.entry("player_card", "Голова и здоровье"),
            Map.entry("armor", "Броня и предмет в руке"),
            Map.entry("potions", "Эффекты с таймерами"),
            Map.entry("keystrokes", "Нажатые клавиши"),
            Map.entry("death_marker", "Где ты умер"),
            Map.entry("coords", "Координаты и направление"),
            Map.entry("target", "Здоровье цели"),
            Map.entry("cps", "Клики в секунду"),
            Map.entry("speed", "Скорость движения"),
            Map.entry("clock", "Время"),
            Map.entry("pickups", "Что подобрано"),
            Map.entry("keybinds", "Список клавиш мода"),
            Map.entry("sprint", "Автобег"),
            Map.entry("auto_respawn", "Авто-возрождение"),
            Map.entry("zoom", "Приближение на C"));

    public static final List<Module> MODULES = new ArrayList<>();
    private static final Map<String, Boolean> VALUES = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pulsevisuals.properties");

    static {
        add("full_bright", "Full Bright", 0, false);
        add("crosshair", "Crosshair", 0, false);
        add("jump_circles", "Jump Circles", 0, false);
        add("hit_particles", "Hit Particles", 0, false);
        add("hit_sound", "Hit Sound", 0, false);
        add("no_weather", "No Weather", 0, false);
        add("watermark", "Watermark", 1, true);
        add("player_card", "Player Card", 1, true);
        add("armor", "Armor", 1, true);
        add("potions", "Potions", 1, true);
        add("keystrokes", "Keystrokes", 1, false);
        add("death_marker", "Метка смерти", 1, true);
        add("coords", "Coordinates", 1, true);
        add("target", "Target HUD", 1, true);
        add("cps", "CPS", 1, false);
        add("speed", "Speed", 1, false);
        add("clock", "Clock", 1, false);
        add("pickups", "Item Pickup Log", 1, true);
        add("keybinds", "Keybinds", 1, true);
        add("sprint", "Sprint", 2, false);
        add("auto_respawn", "Auto Respawn", 2, false);
        add("zoom", "Zoom (клавиша C)", 2, true);
    }

    private static final Map<String, float[]> POS = new LinkedHashMap<>();

    private Config() {}

    /** Position as a fraction of the free screen space, or null for the default one. */
    public static float[] pos(String id) {
        return POS.get(id);
    }

    public static void setPos(String id, float x, float y) {
        POS.put(id, new float[] {x, y});
    }

    private static int accent = 0;

    public static void nextAccent() {
        accent = (accent + 1) % Draw.ACCENTS.length;
        Draw.ACCENT = Draw.ACCENTS[accent];
        save();
    }

    public static void resetPositions() {
        POS.clear();
        save();
    }

    private static void add(String id, String name, int tab, boolean on) {
        MODULES.add(new Module(id, name, tab));
        VALUES.put(id, on);
    }

    public static boolean get(String id) {
        return VALUES.getOrDefault(id, false);
    }

    public static void toggle(String id) {
        VALUES.put(id, !get(id));
        save();
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties props = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            props.load(in);
        } catch (IOException e) {
            return;
        }
        VALUES.replaceAll((k, v) -> Boolean.parseBoolean(props.getProperty(k, v.toString())));
        try {
            accent = Math.floorMod(Integer.parseInt(props.getProperty("accent", "0")), Draw.ACCENTS.length);
            Draw.ACCENT = Draw.ACCENTS[accent];
        } catch (NumberFormatException e) {
            accent = 0;
        }
        for (String key : props.stringPropertyNames()) {
            if (!key.startsWith("pos.")) continue;
            String[] p = props.getProperty(key).split(",");
            try {
                setPos(key.substring(4), Float.parseFloat(p[0]), Float.parseFloat(p[1]));
            } catch (RuntimeException e) {
                System.err.println("Pulse Visuals: bad position " + key);
            }
        }
    }

    public static void save() {
        Properties props = new Properties();
        VALUES.forEach((k, v) -> props.setProperty(k, v.toString()));
        POS.forEach((k, v) -> props.setProperty("pos." + k, v[0] + "," + v[1]));
        props.setProperty("accent", Integer.toString(accent));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            props.store(out, "Pulse Visuals");
        } catch (IOException e) {
            System.err.println("Pulse Visuals: " + e.getMessage());
        }
    }
}
