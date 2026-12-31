package com.example.breadvisuals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numeric options edited with sliders. */
public final class Settings {
    public record Option(String key, String group, String name, float min, float max, float step, float def) {}

    public static final String[] GROUPS = {"Интерфейс", "Прицел", "Эффекты", "Удары", "Камера", "Друзья", "Небо", "Руки"};

    public static final List<Option> ALL = List.of(
            new Option("opacity", "Интерфейс", "Непрозрачность панелей", 0.2f, 1f, 0.05f, 0.95f),
            new Option("radius", "Интерфейс", "Скругление углов", 2f, 12f, 1f, 8f),
            new Option("border", "Интерфейс", "Яркость рамки", 0f, 1f, 0.05f, 0.3f),
            new Option("shadow", "Интерфейс", "Тень текста (0/1)", 0f, 1f, 1f, 0f),
            new Option("dark", "Интерфейс", "Затемнение фона", 0f, 1f, 0.05f, 0.7f),
            new Option("anim_speed", "Интерфейс", "Скорость анимаций", 4f, 30f, 1f, 14f),
            new Option("loaves", "Интерфейс", "Хлеб вокруг меню (0/1)", 0f, 1f, 1f, 1f),
            new Option("crumbs", "Интерфейс", "Количество крошек", 0f, 60f, 2f, 24f),
            new Option("steam", "Интерфейс", "Пар над меню (0/1)", 0f, 1f, 1f, 1f),
            new Option("cross_len", "Прицел", "Длина", 1f, 12f, 1f, 4f),
            new Option("cross_gap", "Прицел", "Отступ", 0f, 10f, 1f, 3f),
            new Option("cross_width", "Прицел", "Толщина", 1f, 4f, 1f, 1f),
            new Option("cross_dot", "Прицел", "Точка в центре (0/1)", 0f, 1f, 1f, 0f),
            new Option("ring_speed", "Эффекты", "Скорость кольца цели", 0.3f, 3f, 0.1f, 1f),
            new Option("ring_radius", "Эффекты", "Радиус кольца цели", 0.4f, 2f, 0.1f, 0.8f),
            new Option("jump_count", "Эффекты", "Частицы круга прыжка", 8f, 64f, 4f, 24f),
            new Option("jump_speed", "Эффекты", "Разлёт круга прыжка", 0.04f, 0.3f, 0.02f, 0.12f),
            new Option("box_width", "Эффекты", "Толщина хитбокса", 1f, 8f, 0.5f, 2f),
            new Option("hit_count", "Удары", "Частиц при ударе", 4f, 48f, 2f, 12f),
            new Option("volume", "Удары", "Громкость звука удара", 0f, 1f, 0.05f, 0.6f),
            new Option("pitch", "Удары", "Высота звука удара", 0.5f, 2f, 0.1f, 1.2f),
            new Option("zoom_fov", "Камера", "FOV при зуме", 30f, 70f, 1f, 30f),
            new Option("stretch_x", "Камера", "Сила растяга", 0.6f, 1.8f, 0.05f, 1.33f),
            new Option("turn_strength", "Камера", "Сила сглаживания поворота", 0.1f, 1f, 0.05f, 0.8f),
            new Option("friend_style", "Друзья", "Шапка (0) / нимб (1) / оба (2)", 0f, 2f, 1f, 0f),
            new Option("friend_glow", "Друзья", "Яркость свечения", 0f, 1f, 0.05f, 0.35f),
            new Option("friend_speed", "Друзья", "Скорость радуги", 0.2f, 3f, 0.2f, 0.6f),
            new Option("hand_x", "Руки", "Вправо / влево", -0.8f, 0.8f, 0.05f, 0f),
            new Option("hand_y", "Руки", "Вверх / вниз", -0.8f, 0.8f, 0.05f, 0f),
            new Option("hand_z", "Руки", "Дальше / ближе", -0.8f, 0.8f, 0.05f, 0f),
            new Option("hand_scale", "Руки", "Размер", 0.3f, 1.8f, 0.05f, 1f),
            new Option("spin_speed", "Руки", "Скорость вращения", 0.2f, 4f, 0.2f, 1f),
            new Option("square_size", "Удары", "Размер квадрата", 0.3f, 1.5f, 0.05f, 0.7f),
            new Option("square_time", "Удары", "Квадрат держится, сек", 0.5f, 5f, 0.5f, 2.5f),
            new Option("sky_r", "Небо", "Свой цвет: красный", 0f, 255f, 1f, 120f),
            new Option("sky_g", "Небо", "Свой цвет: зелёный", 0f, 255f, 1f, 60f),
            new Option("sky_b", "Небо", "Свой цвет: синий", 0f, 255f, 1f, 200f));

    private static final Map<String, Float> VALUES = new LinkedHashMap<>();

    private Settings() {}

    public static float get(String key) {
        Float v = VALUES.get(key);
        if (v != null) return v;
        for (Option o : ALL) {
            if (o.key().equals(key)) return o.def();
        }
        return 0f;
    }

    static void set(Option o, float value) {
        float snapped = o.min() + Math.round((value - o.min()) / o.step()) * o.step();
        VALUES.put(o.key(), Math.clamp(snapped, o.min(), o.max()));
    }

    static void load(String key, float value) {
        for (Option o : ALL) {
            if (o.key().equals(key)) set(o, value);
        }
    }

    static Map<String, Float> values() {
        return VALUES;
    }

    /** Group shown when "..." is pressed on a module, or null. */
    static String groupFor(String module) {
        return switch (module) {
            case "crosshair" -> "Прицел";
            case "target_ring", "jump_circles", "hitboxes" -> "Эффекты";
            case "hit_particles", "hit_sound" -> "Удары";
            case "zoom", "stretch" -> "Камера";
            case "animations" -> "Интерфейс";
            case "friends" -> "Друзья";
            case "smooth_turn" -> "Камера";
            case "sky_custom" -> "Небо";
            case "hand_custom", "hand_spin" -> "Руки";
            case "hit_square" -> "Удары";
            default -> null;
        };
    }
}
