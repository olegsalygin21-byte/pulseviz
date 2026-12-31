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
        g.fill(0, 0, width, height, 0x90000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        if (minecraft.player == null) return;
        for (Hud.Widget w : Hud.WIDGETS) {
            if (!Config.get(w.id())) continue;
            int x = w.x(width);
            int y = w.y(height);
            Hud.drawScaled(g, minecraft, w, true);
            int color = Anim.mix(0x50FFFFFF, Draw.ACCENT,
                    Anim.get("edit." + w.id(), w == dragged || over(w, mouseX, mouseY) ? 1f : 0f));
            g.fill(x - 1, y - 1, x + w.width() + 1, y, color);
            g.fill(x - 1, y + w.height(), x + w.width() + 1, y + w.height() + 1, color);
            g.fill(x - 1, y, x, y + w.height(), color);
            g.fill(x + w.width(), y, x + w.width() + 1, y + w.height(), color);
        }
        String help = "Тяни мышью  •  Колёсико: размер  •  R: сброс  •  Esc";
        Draw.text(g, help, (width - Draw.width(help)) / 2, height / 2 - 20, Draw.TEXT);
    }

    private boolean over(Hud.Widget w, double mx, double my) {
        int x = w.x(width);
        int y = w.y(height);
        return mx >= x && mx < x + w.width() && my >= y && my < y + w.height();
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
        double freeW = Math.max(1, width - dragged.width());
        double freeH = Math.max(1, height - dragged.height());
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
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (Hud.Widget w : Hud.WIDGETS.reversed()) {
            if (Config.get(w.id()) && over(w, mouseX, mouseY)) {
                Config.setScale(w.id(), Config.scale(w.id()) + (float) Math.signum(scrollY) * 0.1f);
                return true;
            }
        }
        return false;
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
