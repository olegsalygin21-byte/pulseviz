package com.example.pulsevisuals;

import net.minecraft.client.gui.GuiGraphics;

/** Semi-transparent rounded panels. Colors are ARGB. */
public final class Draw {
    public static final int PANEL = 0x8C15141C;
    public static final int ROW = 0x28FFFFFF;
    public static final int ACCENT = 0xFF6C4CF1;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF9A98A8;

    private Draw() {}

    public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
