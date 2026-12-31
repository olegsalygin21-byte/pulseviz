package com.example.pulsevisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag enabled HUD elements with the mouse. R resets, Esc saves and closes. */
public class HudEditorScreen extends Screen {
    private Hud.Widget dragged;
    private double grabX;
    private double grabY;

    public HudEditorScreen() {
        super(Component.literal("HUD Editor"));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x40000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.player == null) return;
        for (Hud.Widget w : Hud.WIDGETS) {
            if (!Config.get(w.id())) continue;
            int x = w.x(width);
            int y = w.y(height);
            Hud.draw(g, minecraft, w, x, y, true);
            int color = w == dragged || over(w, mouseX, mouseY) ? Draw.ACCENT : 0x60FFFFFF;
            g.fill(x - 1, y - 1, x + w.w() + 1, y, color);
            g.fill(x - 1, y + w.h(), x + w.w() + 1, y + w.h() + 1, color);
            g.fill(x - 1, y, x, y + w.h(), color);
            g.fill(x + w.w(), y, x + w.w() + 1, y + w.h(), color);
        }
        String help = "Тяни мышью  •  R: сброс  •  Esc: сохранить";
        Draw.text(g, help, (width - Draw.width(help)) / 2, height / 2 - 20, Draw.TEXT);
    }

    private boolean over(Hud.Widget w, double mx, double my) {
        int x = w.x(width);
        int y = w.y(height);
        return mx >= x && mx < x + w.w() && my >= y && my < y + w.h();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Hud.Widget w : Hud.WIDGETS.reversed()) {
                if (Config.get(w.id()) && over(w, event.x(), event.y())) {
                    dragged = w;
                    grabX = event.x() - w.x(width);
                    grabY = event.y() - w.y(height);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        double freeW = Math.max(1, width - dragged.w());
        double freeH = Math.max(1, height - dragged.h());
        Config.setPos(dragged.id(),
                (float) Math.clamp((event.x() - grabX) / freeW, 0.0, 1.0),
                (float) Math.clamp((event.y() - grabY) / freeH, 0.0, 1.0));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged != null) {
            dragged = null;
            Config.save();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 82) { // R
            Config.resetPositions();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
