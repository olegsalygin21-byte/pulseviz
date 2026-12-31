package com.example.breadvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Drawing helpers. Colors are ARGB. */
public final class Draw {
    public static final int PANEL_BASE = 0xF22A1A0F;
    public static final int ROW = 0x1AFFE2B0;
    public static final int TEXT = 0xFFFFF1D6;
    public static final int MUTED = 0xFFB99A73;
    public static final int[] ACCENTS = {0xFFE09A3E, 0xFFF2C14E, 0xFFC2652A, 0xFFA8743C, 0xFFD9534F};
    public static int ACCENT = ACCENTS[0];

    private static final Style FONT = Style.EMPTY.withFont(new FontDescription.Resource(
            Identifier.fromNamespaceAndPath("breadvisuals", "ui")));

    public static int panelColor() {
        return (int) (255 * Settings.get("opacity")) << 24 | (PANEL_BASE & 0xFFFFFF);
    }

    /** Panel with a soft drop shadow and an accent border. */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        round(g, x - 2, y, w + 4, h + 4, 0x30000000);
        int border = (int) (255 * Settings.get("border"));
        if (border > 0) round(g, x - 1, y - 1, w + 2, h + 2, border << 24 | (ACCENT & 0xFFFFFF));
        round(g, x, y, w, h, panelColor());
    }

    private Draw() {}

    private static Component ui(String s) {
        return Component.literal(s).withStyle(FONT);
    }

    public static void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(Minecraft.getInstance().font, ui(s), x, y, color, Settings.get("shadow") > 0.5f);
    }

    public static int width(String s) {
        return Minecraft.getInstance().font.width(ui(s));
    }

    public static String trim(String s, int max) {
        while (!s.isEmpty() && width(s) > max) s = s.substring(0, s.length() - 1);
        return s;
    }

    private static final Identifier CIRCLE = Identifier.fromNamespaceAndPath("breadvisuals", "textures/circle.png");
    private static final Identifier GLOW = Identifier.fromNamespaceAndPath("breadvisuals", "textures/glow.png");

    /** Smooth corners from one texture: only seven draw calls per rectangle. */
    public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        int r = Math.min(Math.round(Settings.get("radius")), Math.min(w, h) / 2);
        corner(g, x, y, r, 0, 0, color);
        corner(g, x + w - r, y, r, 64, 0, color);
        corner(g, x, y + h - r, r, 0, 64, color);
        corner(g, x + w - r, y + h - r, r, 64, 64, color);
        g.fill(x + r, y, x + w - r, y + r, color);
        g.fill(x, y + r, x + w, y + h - r, color);
        g.fill(x + r, y + h - r, x + w - r, y + h, color);
    }

    private static void corner(GuiGraphics g, int x, int y, int r, int u, int v, int color) {
        g.blit(RenderPipelines.GUI_TEXTURED, CIRCLE, x, y, u, v, r, r, 64, 64, 128, 128, color);
    }

    private static ItemStack loaf;

    /** Vanilla bread, centered on cx, cy. */
    public static void bread(GuiGraphics g, int cx, int cy, int size) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(size / 16f, size / 16f);
        if (loaf == null) loaf = new ItemStack(Items.BREAD);
        g.renderItem(loaf, -8, -8);
        g.pose().popMatrix();
    }

    public static void glow(GuiGraphics g, int cx, int cy, int radius, int alpha) {
        g.blit(RenderPipelines.GUI_TEXTURED, GLOW, cx - radius, cy - radius, 0f, 0f,
                radius * 2, radius * 2, 128, 128, 128, 128, alpha << 24 | (ACCENT & 0xFFFFFF));
    }
}
