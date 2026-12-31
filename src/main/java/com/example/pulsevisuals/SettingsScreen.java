package com.example.pulsevisuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Sliders for all detailed options. Right click resets one. */
public class SettingsScreen extends Screen {
    private static final int W = 344;
    private static final int H = 216;
    private String group;
    private Settings.Option dragged;
    private final Screen parent;

    public SettingsScreen(Screen parent, String group) {
        super(Component.literal("Pulse Settings"));
        this.parent = parent;
        this.group = group;
        Anim.reset("settings");
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, (int) (255 * Settings.get("dark")) << 24);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left();
        int y = top();
        float open = Anim.get("settings", 1f, 0f);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f);
        g.pose().scale(0.9f + 0.1f * open, 0.9f + 0.1f * open);
        g.pose().translate(-width / 2f, -height / 2f);
        Draw.panel(g, x, y, W, H);
        Draw.bread(g, x + 16, y + 15, 16);
        Draw.text(g, "Настройки: " + group, x + 30, y + 11, Draw.TEXT);
        int selected = java.util.Arrays.asList(Settings.GROUPS).indexOf(group);
        Draw.round(g, x + 8, Math.round(Anim.get("settings.tab", y + 32 + selected * 22)), 80, 18, Draw.ACCENT);
        for (int i = 0; i < Settings.GROUPS.length; i++) {
            boolean active = Settings.GROUPS[i].equals(group);
            Draw.round(g, x + 8, y + 32 + i * 22, 80, 18, Anim.mix(Draw.ROW, 0x30FFE2B0,
                    Anim.get("group." + i, !active && mouseX >= x + 8 && mouseX < x + 88
                            && mouseY >= y + 32 + i * 22 && mouseY < y + 50 + i * 22 ? 1f : 0f)));
            Draw.text(g, Settings.GROUPS[i], x + 14, y + 37 + i * 22, Draw.TEXT);
        }
        int row = y + 30;
        for (Settings.Option o : Settings.ALL) {
            if (!o.group().equals(group)) continue;
            float value = Settings.get(o.key());
            float part = (value - o.min()) / (o.max() - o.min());
            float shown = Anim.get("slider." + o.key(), part);
            String number = o.step() < 1 ? String.format("%.2f", value) : Integer.toString(Math.round(value));
            Draw.text(g, o.name(), x + 98, row, Draw.MUTED);
            Draw.text(g, number, x + W - 10 - Draw.width(number), row, Draw.TEXT);
            Draw.round(g, x + 98, row + 11, W - 108, 4, 0x80000000);
            int knob = Math.round(shown * (W - 116));
            if (knob > 2) Draw.round(g, x + 98, row + 11, knob + 4, 4, Draw.ACCENT);
            Draw.round(g, x + 98 + knob, row + 9, 8, 8, Draw.TEXT);
            row += 20;
        }
        Draw.text(g, "Правый клик по ползунку: сброс  •  Esc: назад", x + 10, y + H - 12, Draw.MUTED);
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < Settings.GROUPS.length; i++) {
            int gy = top() + 32 + i * 22;
            if (mx >= left() + 8 && mx < left() + 88 && my >= gy && my < gy + 18) {
                group = Settings.GROUPS[i];
                return true;
            }
        }
        int row = top() + 30;
        for (Settings.Option o : Settings.ALL) {
            if (!o.group().equals(group)) continue;
            if (mx >= left() + 98 && mx < left() + W - 8 && my >= row + 6 && my < row + 19) {
                if (event.button() == 1) {
                    Settings.set(o, o.def());
                    Config.save();
                } else {
                    dragged = o;
                    drag(mx);
                }
                return true;
            }
            row += 20;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void drag(double mx) {
        float part = (float) Math.clamp((mx - left() - 102) / (W - 116), 0.0, 1.0);
        Settings.set(dragged, dragged.min() + part * (dragged.max() - dragged.min()));
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        drag(event.x());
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
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
