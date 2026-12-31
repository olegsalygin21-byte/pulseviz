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

    public record Module(String id, String name, int tab) {}

    public static final List<Module> MODULES = new ArrayList<>();
    private static final Map<String, Boolean> VALUES = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pulsevisuals.properties");

    static {
        add("full_bright", "Full Bright", 0, false);
        add("crosshair", "Crosshair", 0, false);
        add("watermark", "Watermark", 1, true);
        add("player_card", "Player Card", 1, true);
        add("armor", "Armor", 1, true);
        add("potions", "Potions", 1, true);
        add("keystrokes", "Keystrokes", 1, false);
        add("death_marker", "Метка смерти", 1, true);
        add("sprint", "Sprint", 2, false);
    }

    private Config() {}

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
    }

    private static void save() {
        Properties props = new Properties();
        VALUES.forEach((k, v) -> props.setProperty(k, v.toString()));
        try (Writer out = Files.newBufferedWriter(FILE)) {
            props.store(out, "Pulse Visuals");
        } catch (IOException e) {
            System.err.println("Pulse Visuals: " + e.getMessage());
        }
    }
}
