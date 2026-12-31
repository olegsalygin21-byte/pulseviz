package com.example.pulsevisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Transparent click GUI opened with Right Alt. */
public class MenuScreen extends Screen {
    private static final int W = 300;
    private static final int H = 170;
    private static int tab = 0;

    public MenuScreen() {
        super(Component.literal("Pulse Visuals"));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    /** No blur and only a light tint, so the world stays visible. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x30000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left();
        int y = top();
        Draw.round(g, x, y, W, H, Draw.PANEL);

        for (int i = 0; i < Config.TABS.length; i++) {
            g.drawString(font, Config.TABS[i], x + 14 + i * 70, y + 12,
                    i == tab ? Draw.TEXT : Draw.MUTED, false);
        }
        g.fill(x + 14 + tab * 70, y + 23, x + 14 + tab * 70 + font.width(Config.TABS[tab]), y + 24, Draw.ACCENT);

        int n = 0;
        for (Config.Module m : Config.MODULES) {
            if (m.tab() != tab) continue;
            int cx = x + 8 + (n % 2) * 144;
            int cy = y + 34 + (n / 2) * 26;
            boolean on = Config.get(m.id());
            boolean hover = inside(mouseX, mouseY, cx, cy, 140, 22);
            Draw.round(g, cx, cy, 140, 22, hover ? 0x45FFFFFF : Draw.ROW);
            g.drawString(font, m.name(), cx + 8, cy + 7, on ? Draw.TEXT : Draw.MUTED, false);
            Draw.round(g, cx + 110, cy + 6, 22, 10, on ? Draw.ACCENT : 0x80000000);
            Draw.round(g, cx + (on ? 123 : 111), cy + 7, 8, 8, Draw.TEXT);
            n++;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < Config.TABS.length; i++) {
            if (inside(mx, my, left() + 14 + i * 70, top() + 8, 60, 18)) {
                tab = i;
                return true;
            }
        }
        int n = 0;
        for (Config.Module m : Config.MODULES) {
            if (m.tab() != tab) continue;
            if (inside(mx, my, left() + 8 + (n % 2) * 144, top() + 34 + (n / 2) * 26, 140, 22)) {
                Config.toggle(m.id());
                return true;
            }
            n++;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
