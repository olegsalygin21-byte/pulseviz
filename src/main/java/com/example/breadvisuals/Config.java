package com.example.breadvisuals;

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
    public static final String[] TABS = {"Visuals", "HUD", "Utilities", "Info", "Паки"};

    public record Module(String id, String name, int tab) {
        public String about() {
            for (String[] v : Hands.LIST) {
                if (v[0].equals(id)) return v[2];
            }
            if (id.equals("hit_square")) return "Квадрат на том, кого ударил";
            if (id.startsWith("pack_")) return "Цвет неба и все частицы сразу";
            if (id.startsWith("fx_")) return "Правый клик: другой стиль";
            if (id.startsWith("sky_")) return "Цвет неба в обычном мире";
            if (id.equals("friends")) return "Смотри на игрока и нажми G";
            if (id.equals("smooth_turn")) return "Плавный поворот камеры";
            for (String[] v : Visuals.LIST) {
                if (v[0].equals(id)) return v[2];
            }
            for (String[] info : Info.LIST) {
                if (info[0].equals(id)) return info[2];
            }
            return ABOUT.getOrDefault(id, name);
        }
    }

    private static final Map<String, String> ABOUT = Map.ofEntries(
            Map.entry("full_bright", "Ночное зрение на клиенте (клавиша K)"),
            Map.entry("crosshair", "Свой прицел"),
            Map.entry("jump_circles", "Круг из частиц при прыжке"),
            Map.entry("hit_particles", "Частицы при ударе"),
            Map.entry("hit_sound", "Правый клик: выбрать звук"),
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
            Map.entry("animations", "Плавные анимации"),
            Map.entry("stretch", "Сила растяга: кнопка ... справа"),
            Map.entry("hitboxes", "Правый клик: стиль"),
            Map.entry("trail", "След из частиц"),
            Map.entry("hit_bubble", "Сфера в месте удара"),
            Map.entry("smooth_camera", "Плавная камера"),
            Map.entry("no_hurt_cam", "Без тряски при уроне"),
            Map.entry("no_bobbing", "Без покачивания камеры"),
            Map.entry("static_fov", "FOV не меняется от бега"),
            Map.entry("low_hp", "Предупреждение о здоровье"),
            Map.entry("memory", "Память игры"),
            Map.entry("session", "Время в игре"),
            Map.entry("totems", "Сколько тотемов"),
            Map.entry("target_ring", "Кольцо вокруг цели под прицелом"),
            Map.entry("auto_jump", "Авто-прыжок"),
            Map.entry("no_clouds", "Без облаков"),
            Map.entry("subtitles", "Субтитры звуков"),
            Map.entry("no_shadows", "Без теней сущностей"),
            Map.entry("death_chat", "Координаты смерти в чат"),
            Map.entry("sprint", "Автобег"),
            Map.entry("auto_respawn", "Авто-возрождение"),
            Map.entry("zoom", "Приближение на C"));

    public static final List<Module> MODULES = new ArrayList<>();
    private static final Map<String, Boolean> VALUES = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("breadvisuals.properties");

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
        add("animations", "Плавность", 0, true);
        add("stretch", "Растяг экрана", 0, false);
        add("hitboxes", "Hitboxes", 0, false);
        add("trail", "Trail", 0, false);
        add("hit_bubble", "Hit Bubble", 0, false);
        add("smooth_camera", "Smooth Camera", 0, false);
        add("no_hurt_cam", "No Hurt Cam", 0, false);
        add("no_bobbing", "No Bobbing", 0, false);
        add("static_fov", "Static FOV", 0, false);
        add("low_hp", "Low HP Alert", 1, true);
        add("memory", "Memory", 1, false);
        add("session", "Session Time", 1, false);
        add("totems", "Totem Counter", 1, false);
        add("target_ring", "Target Ring", 0, true);
        add("auto_jump", "Auto Jump", 2, false);
        add("no_clouds", "No Clouds", 0, false);
        add("subtitles", "Subtitles", 2, false);
        add("no_shadows", "No Shadows", 0, false);
        add("death_chat", "Death Coords", 2, true);
        for (String[] info : Info.LIST) add(info[0], info[1], 3, false);
        add("hit_square", "Target Square", 0, true);
        for (String[] v : Hands.LIST) add(v[0], v[1], 0, false);
        for (String[] v : Visuals.LIST) add(v[0], v[1], 0, false);
        add("friends", "Friends", 0, true);
        add("smooth_turn", "Сглаживание камеры", 0, false);
        for (String[] set : Packs.SETS) add(set[0], set[1], 4, false);
        for (String[] fx : Packs.EFFECTS) add(fx[0], fx[1], 4, false);
        for (String[] sky : Sky.LIST) add(sky[0], sky[1], 4, false);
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

    public static final String[] SOUND_NAMES = {"Опыт", "Колокол", "Крит", "Наковальня", "Хруст хлеба", "Бульк"};
    public static final float[] STRETCH = {1.15f, 1.33f, 1.6f, 0.8f};
    private static final String[] HITBOX_NAMES = {"тонкие", "толстые", "с заливкой"};
    private static final Map<String, Integer> OPTIONS = new LinkedHashMap<>();
    private static final Map<String, Float> SCALES = new LinkedHashMap<>();
    /** Vanilla settings remembered while a module overrides them. */
    static final Map<String, String> SAVED = new LinkedHashMap<>();

    public static int option(String id) {
        return OPTIONS.getOrDefault(id, 0);
    }

    public static float stretch() {
        return Settings.get("stretch_x");
    }

    /** Right click on a module. Returns the label of the new setting. */
    public static String cycle(String id) {
        int count = switch (id) {
            case "hit_sound" -> SOUND_NAMES.length;
                        case "hitboxes" -> HITBOX_NAMES.length;
            default -> id.startsWith("fx_") ? Packs.STYLES.length : 0;
        };
        if (count == 0) return null;
        int next = (option(id) + 1) % count;
        OPTIONS.put(id, next);
        save();
        if (id.startsWith("fx_")) return "Стиль: " + Packs.STYLES[next];
        return switch (id) {
            case "hit_sound" -> "Звук: " + SOUND_NAMES[next];
                        default -> "Хитбоксы: " + HITBOX_NAMES[next];
        };
    }

    public static float scale(String id) {
        return SCALES.getOrDefault(id, 1f);
    }

    public static void setScale(String id, float scale) {
        SCALES.put(id, Math.clamp(scale, 0.5f, 2.0f));
        save();
    }

    private static final java.util.Set<String> FRIENDS = new java.util.LinkedHashSet<>();

    public static boolean isFriend(String name) {
        return FRIENDS.contains(name);
    }

    /** Returns true if the player is now a friend. */
    public static boolean toggleFriend(String name) {
        boolean added = !FRIENDS.remove(name);
        if (added) FRIENDS.add(name);
        save();
        return added;
    }

    private static void applyPack(String id, boolean on) {
        VALUES.replaceAll((k, v) -> k.startsWith("sky_") || k.startsWith("pack_") ? false : v);
        for (String[] set : Packs.SETS) {
            if (!set[0].equals(id)) continue;
            VALUES.put(id, on);
            VALUES.put(set[2], on);
            for (String[] fx : Packs.EFFECTS) {
                VALUES.put(fx[0], on);
                OPTIONS.put(fx[0], Integer.parseInt(set[3]));
            }
        }
    }

    public static void resetPositions() {
        SCALES.clear();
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
        boolean on = !get(id);
        if (on && id.startsWith("sky_")) VALUES.replaceAll((k, v) -> k.startsWith("sky_") ? false : v);
        VALUES.put(id, on);
        if (id.startsWith("pack_")) applyPack(id, on);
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
        for (String friend : props.getProperty("friends", "").split(",")) {
            if (!friend.isEmpty()) FRIENDS.add(friend);
        }
        try {
            accent = Math.floorMod(Integer.parseInt(props.getProperty("accent", "0")), Draw.ACCENTS.length);
            Draw.ACCENT = Draw.ACCENTS[accent];
        } catch (NumberFormatException e) {
            accent = 0;
        }
        for (String key : props.stringPropertyNames()) {
            String value = props.getProperty(key);
            try {
                if (key.startsWith("option.")) OPTIONS.put(key.substring(7), Math.max(0, Integer.parseInt(value)));
                if (key.startsWith("scale.")) SCALES.put(key.substring(6), Float.parseFloat(value));
                if (key.startsWith("set.")) Settings.load(key.substring(4), Float.parseFloat(value));
                if (key.startsWith("saved.")) SAVED.put(key.substring(6), value);
            } catch (NumberFormatException e) {
                System.err.println("Bread Visuals: bad value " + key);
            }
            if (!key.startsWith("pos.")) continue;
            String[] p = props.getProperty(key).split(",");
            try {
                setPos(key.substring(4), Float.parseFloat(p[0]), Float.parseFloat(p[1]));
            } catch (RuntimeException e) {
                System.err.println("Bread Visuals: bad position " + key);
            }
        }
    }

    public static void save() {
        Properties props = new Properties();
        VALUES.forEach((k, v) -> props.setProperty(k, v.toString()));
        POS.forEach((k, v) -> props.setProperty("pos." + k, v[0] + "," + v[1]));
        OPTIONS.forEach((k, v) -> props.setProperty("option." + k, v.toString()));
        SCALES.forEach((k, v) -> props.setProperty("scale." + k, v.toString()));
        SAVED.forEach((k, v) -> props.setProperty("saved." + k, v));
        Settings.values().forEach((k, v) -> props.setProperty("set." + k, v.toString()));
        props.setProperty("friends", String.join(",", FRIENDS));
        props.setProperty("accent", Integer.toString(accent));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            props.store(out, "Bread Visuals");
        } catch (IOException e) {
            System.err.println("Bread Visuals: " + e.getMessage());
        }
    }
}
