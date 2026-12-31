package com.example.pulsevisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Drawing helpers. Colors are ARGB. */
public final class Draw {
    public static final int PANEL = 0xEE0E0D14;
    public static final int ROW = 0x12FFFFFF;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF8E8C9C;
    public static final int[] ACCENTS = {0xFF6C4CF1, 0xFF3B82F6, 0xFF14B8A6, 0xFFEC4899, 0xFFF59E0B};
    public static int ACCENT = ACCENTS[0];

    private static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("pulsevisuals", "ui")));

    private Draw() {}

    private static Component ui(String s) {
        return Component.literal(s).withStyle(FONT);
    }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, ui(s), x, y, color, false);
    }

    public static int width(String s) {
        return Minecraft.getInstance().font.width(ui(s));
    }

    public static String trim(String s, int max) {
        while (!s.isEmpty() && width(s) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        int r = Math.min(6, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    /** The heartbeat logo, 16x12. */
    public static void pulse(GuiGraphics g, int x, int y) {
        int[][] points = {{0, 6}, {3, 6}, {6, 0}, {10, 11}, {12, 6}, {15, 6}};
        for (int i = 1; i < points.length; i++) {
            int[] a = points[i - 1];
            int[] b = points[i];
            int steps = Math.max(Math.abs(b[0] - a[0]), Math.abs(b[1] - a[1]));
            for (int s = 0; s <= steps; s++) {
                int px = x + a[0] + (b[0] - a[0]) * s / steps;
                int py = y + a[1] + (b[1] - a[1]) * s / steps;
                g.fill(px, py, px + 2, py + 1, ACCENT);
            }
        }
    }

    public static void glow(GuiGraphics g, int cx, int cy, int radius) {
        for (int r = radius; r > 2; r -= 3) {
            int color = 0x07000000 | (ACCENT & 0xFFFFFF);
            for (int dy = -r; dy < r; dy++) {
                int half = (int) Math.sqrt(r * r - dy * dy);
                g.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
            }
        }
    }
}
