package com.example.breadvisuals;

import net.minecraft.util.Mth;

/** Sky color presets shown in the packs tab. */
public final class Sky {
    public static final String[][] LIST = {
            {"sky_red", "Красное небо"}, {"sky_orange", "Оранжевое небо"}, {"sky_yellow", "Жёлтое небо"},
            {"sky_green", "Зелёное небо"}, {"sky_mint", "Бирюзовое небо"}, {"sky_cyan", "Голубое небо"},
            {"sky_blue", "Синее небо"}, {"sky_purple", "Фиолетовое небо"}, {"sky_pink", "Розовое небо"},
            {"sky_black", "Чёрное небо"}, {"sky_white", "Белое небо"}, {"sky_bread", "Хлебное небо"},
            {"sky_rainbow", "Радужное небо"}, {"sky_custom", "Свой цвет"}};
    private static final int[] COLORS = {0xD93A3A, 0xF08030, 0xF2D22E, 0x3CB95A, 0x2EC4A6, 0x55C8F5,
            0x2A52D9, 0x7A3FD1, 0xF070B8, 0x05050A, 0xEDEFF5, 0xD99A4E};

    private Sky() {}

    public static int apply(int original) {
        for (int i = 0; i < LIST.length; i++) {
            if (!Config.get(LIST[i][0])) continue;
            int rgb;
            if (i < COLORS.length) rgb = COLORS[i];
            else if (LIST[i][0].equals("sky_rainbow")) rgb = Mth.hsvToRgb(System.currentTimeMillis() % 12000 / 12000f, 0.6f, 0.95f);
            else rgb = (int) Settings.get("sky_r") << 16 | (int) Settings.get("sky_g") << 8 | (int) Settings.get("sky_b");
            return (original & 0xFF000000) | (rgb & 0xFFFFFF);
        }
        return original;
    }
}
