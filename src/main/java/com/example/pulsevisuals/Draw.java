package com.example.pulsevisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Drawing helpers. Colors are ARGB. */
public final class Draw {
    public static final int PANEL = 0xF22A1A0F;
    public static final int ROW = 0x1AFFE2B0;
    public static final int TEXT = 0xFFFFF1D6;
    public static final int MUTED = 0xFFB99A73;
    public static final int[] ACCENTS = {0xFFE09A3E, 0xFFF2C14E, 0xFFC2652A, 0xFFA8743C, 0xFFD9534F};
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

    /** Rounded rectangle drawn in real screen pixels with anti-aliased corners. */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        int k = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
        int pw = w * k;
        int ph = h * k;
        int r = Math.min(8 * k, Math.min(pw, ph) / 2);
        int alpha = color >>> 24;
        int rgb = color & 0xFFFFFF;
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(1f / k, 1f / k);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            double exact = r - Math.sqrt(r * r - d * d);
            int inset = (int) Math.ceil(exact);
            int edge = (int) Math.round(alpha * (inset - exact)) << 24 | rgb;
            for (int row : new int[] {i, ph - 1 - i}) {
                g.fill(inset, row, pw - inset, row + 1, color);
                if (inset > 0) {
                    g.fill(inset - 1, row, inset, row + 1, edge);
                    g.fill(pw - inset, row, pw - inset + 1, row + 1, edge);
                }
            }
        }
        g.fill(0, r, pw, ph - r, color);
        g.pose().popMatrix();
    }

    private static final Identifier BREAD = Identifier.fromNamespaceAndPath("pulsevisuals", "textures/bread.png");
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath("pulsevisuals", "textures/glow.png");

    /** Smooth loaf icon, centered on cx, cy. */
    public static void bread(GuiGraphics g, int cx, int cy, int size) {
        g.blit(RenderPipelines.GUI_TEXTURED, BREAD, cx - size / 2, cy - size / 2, 0f, 0f,
                size, size, 128, 128, 128, 128);
    }

    public static void glow(GuiGraphics g, int cx, int cy, int radius, int alpha) {
        g.blit(RenderPipelines.GUI_TEXTURED, GLOW, cx - radius, cy - radius, 0f, 0f,
                radius * 2, radius * 2, 128, 128, 128, 128, alpha << 24 | (ACCENT & 0xFFFFFF));
    }
}
