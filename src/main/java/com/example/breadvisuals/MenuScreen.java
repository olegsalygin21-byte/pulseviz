package com.example.breadvisuals;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Click GUI opened with Right Alt. */
public class MenuScreen extends Screen {
    private static final int W = 344;
    private static final int H = 180;
    private static final int COL = 162;
    private static final int ROWS = 5;
    private static int tab = 0;
    private int scroll = 0;
    private String search = "";
    private String info = "";
    private boolean closing;

    public MenuScreen() {
        super(Component.literal("Bread Visuals"));
        Anim.reset("menu");
        Anim.reset("scroll");
        Config.MODULES.forEach(m -> Anim.reset("row." + m.id()));
    }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2 - 8; }

    /** Typing searches across all tabs. */
    private List<Config.Module> shown() {
        return Config.MODULES.stream()
                .filter(m -> search.isEmpty() ? m.tab() == tab
                        : m.name().toLowerCase().contains(search.toLowerCase()))
                .toList();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, (int) (255 * Settings.get("dark")) << 24);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        int x = left();
        int y = top();
        crumbs(g);
        float open = Anim.get("menu", closing ? 0f : 1f, 0f);
        g.pose().pushMatrix();
        g.pose().translate(width / 2f, height / 2f + (1f - open) * 20f);
        g.pose().scale(0.9f + 0.1f * open, 0.9f + 0.1f * open);
        g.pose().translate(-width / 2f, -height / 2f);
        if (Settings.get("steam") > 0.5f) steam(g, x, y);
        Draw.round(g, x - 2, y - 2, W + 4, H + 4, 0xFF8A5426);
        Draw.panel(g, x, y, W, H);
        int line = Math.round(Anim.get("tab", x + 40 + tab * 46));
        g.fill(line, y + 23, line + 30, y + 25, Draw.ACCENT);

        Draw.bread(g, x + 20, y + 15, 22);
        for (int i = 0; i < Config.TABS.length; i++) {
            Draw.text(g, Config.TABS[i], x + 40 + i * 46, y + 12, i == tab ? Draw.TEXT : Draw.MUTED);
            if (i > 0) g.fill(x + 34 + i * 46, y + 12, x + 35 + i * 46, y + 20, 0x30FFFFFF);
        }
        if (!search.isEmpty()) Draw.text(g, Draw.trim(search + "_", 56), x + W - 86, y + 12, Draw.MUTED);
        if (minecraft.player != null) {
            PlayerFaceRenderer.draw(g, minecraft.player.getSkin(), x + W - 24, y + 8, 16);
        }
        g.fill(x + 8, y + 29, x + W - 8, y + 30, 0x18FFFFFF);

        List<Config.Module> list = shown();
        float smooth = Anim.get("scroll", scroll);
        g.enableScissor(x, y + 34, x + W, y + H - 2);
        for (int n = 0; n < list.size(); n++) {
            Config.Module m = list.get(n);
            float in = Anim.get("row." + m.id(), 1f, -n * 0.25f);
            int cx = x + 8 + (n % 2) * (COL + 4) + Math.round((1f - in) * 40);
            float exact = (n / 2 - smooth) * 28;
            int cy = y + 36 + (int) Math.floor(exact);
            if (cy < y + 8 || cy > y + H) continue;
            boolean hover = inside(mouseX, mouseY, cx, cy, COL, 24);
            float h = Anim.get("hover." + m.id(), hover ? 1f : 0f);
            float t = Anim.get("on." + m.id(), Config.get(m.id()) ? 1f : 0f);
            g.pose().pushMatrix();
            g.pose().translate(0f, exact - (float) Math.floor(exact));
            Draw.round(g, cx, cy, COL, 24, Anim.mix(Draw.ROW, 0x30FFFFFF, h));
            Draw.text(g, Draw.trim(m.id().startsWith("fx_") ? m.name() + ": " + Packs.style(m.id()) : m.name(), 100), cx + 10 + Math.round(h * 3), cy + 8,
                    Anim.mix(Draw.MUTED, Draw.TEXT, Math.max(t, h)));
            Draw.text(g, "...", cx + COL - 48, cy + 5, Anim.mix(Draw.MUTED, Draw.TEXT, h));
            Draw.round(g, cx + COL - 30, cy + 7, 20, 10, Anim.mix(0x40FFFFFF, Draw.ACCENT, t));
            g.pose().translate(10 * t, 0f);
            Draw.round(g, cx + COL - 29, cy + 8, 8, 8, Anim.mix(0xFFB5B3C0, Draw.TEXT, t));
            g.pose().popMatrix();
        }
        g.disableScissor();
        if (!info.isEmpty()) {
            int tw = Draw.width(info) + 16;
            Draw.panel(g, (width - tw) / 2, y - 20, tw, 17);
            Draw.text(g, info, (width - tw) / 2 + 8, y - 15, Draw.TEXT);
        }

        dock(g, mouseX, mouseY);
        if (Settings.get("loaves") > 0.5f) {
            loaf(g, x - 26, y + 68, 52, -0.2f);
            loaf(g, x + W - 8, y - 14, 44, 0.5f);
            loaf(g, x + W + 22, y + 112, 40, -0.4f);
            loaf(g, x + 72, y + H + 18, 46, 0.2f);
        }
        g.pose().popMatrix();
    }

    private void loaf(GuiGraphics g, int cx, int cy, int size, float angle) {
        double time = System.currentTimeMillis() / 700.0 + cx;
        Draw.glow(g, cx, cy, size, 90);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy + (float) Math.sin(time) * 4f);
        g.pose().rotate(angle + (float) Math.sin(time * 0.7) * 0.15f);
        Draw.bread(g, 0, 0, size);
        g.pose().popMatrix();
    }

    /** Falling crumbs behind the panel. */
    private void crumbs(GuiGraphics g) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < (int) Settings.get("crumbs"); i++) {
            int x = (int) ((i * 97L + 13) % Math.max(1, width) + Math.sin(now / 900.0 + i) * 6);
            int y = (int) ((now / (28 + i % 7 * 6) + i * 61L) % (height + 10)) - 5;
            Draw.round(g, x, y, 2 + i % 2, 2 + i % 2, 0x90E8B060);
        }
    }

    /** Warm steam rising from the panel. */
    private void steam(GuiGraphics g, int x, int y) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < 9; i++) {
            float t = (now / 2600f + i / 9f) % 1f;
            int sx = x + 20 + i * (W - 40) / 8 + (int) (Math.sin(t * 6 + i) * 7);
            Draw.glow(g, sx, y - (int) (t * 36), 6 + (int) (t * 10), (int) (70 * Math.sin(t * Math.PI)));
        }
    }

    /** Bottom bar: modules, HUD editor, accent color. */
    private void dock(GuiGraphics g, int mouseX, int mouseY) {
        int x = width / 2 - 63;
        int y = top() + H + 8;
        Draw.panel(g, x, y, 126, 28);
        for (int i = 0; i < 4; i++) {
            int bx = x + 6 + i * 30;
            boolean hover = inside(mouseX, mouseY, bx, y + 4, 24, 20);
            float h = Anim.get("dock." + i, hover ? 1f : 0f);
            int grow = Math.round(h * 2);
            if (i == 0 || h > 0.02f) {
                Draw.round(g, bx - grow, y + 4 - grow, 24 + grow * 2, 20 + grow * 2,
                        i == 0 ? Draw.ACCENT : Anim.mix(0x00FFE2B0, 0x40FFE2B0, h));
            }
        }
        for (int i = 0; i < 2; i++) {
            g.fill(x + 12, y + 11 + i * 6, x + 24, y + 12 + i * 6, Draw.TEXT);
            g.fill(x + 15 + i * 4, y + 9 + i * 6, x + 18 + i * 4, y + 14 + i * 6, Draw.TEXT);
        }
        for (int i = 0; i < 4; i++) {
            g.fill(x + 42 + i * 4, y + 9 + (i % 2) * 2, x + 43 + i * 4, y + 18 + (i % 2) * 2, Draw.TEXT);
        }
        Draw.round(g, x + 72, y + 8, 12, 12, Draw.ACCENT);
        g.fill(x + 100, y + 9, x + 104, y + 19, Draw.TEXT);
        g.fill(x + 97, y + 12, x + 107, y + 16, Draw.TEXT);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() > 1) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < Config.TABS.length; i++) {
            if (inside(mx, my, left() + 36 + i * 46, top() + 6, 44, 20)) {
                tab = i;
                scroll = 0;
                search = "";
                info = "";
                return true;
            }
        }
        int dockX = width / 2 - 63;
        int dockY = top() + H + 8;
        if (inside(mx, my, dockX + 36, dockY + 4, 24, 20)) {
            minecraft.setScreen(new HudEditorScreen());
            return true;
        }
        if (inside(mx, my, dockX + 66, dockY + 4, 24, 20)) {
            Config.nextAccent();
            return true;
        }
        if (inside(mx, my, dockX + 96, dockY + 4, 24, 20)) {
            minecraft.setScreen(new SettingsScreen(this, Settings.GROUPS[0]));
            return true;
        }
        List<Config.Module> list = shown();
        for (int n = scroll * 2; n < Math.min(list.size(), (scroll + ROWS) * 2); n++) {
            int cx = left() + 8 + (n % 2) * (COL + 4);
            int cy = top() + 36 + (n / 2 - scroll) * 28;
            if (!inside(mx, my, cx, cy, COL, 24)) continue;
            Config.Module m = list.get(n);
            boolean dots = mx >= cx + COL - 52 && mx < cx + COL - 34;
            if (dots && Settings.groupFor(m.id()) != null) {
                minecraft.setScreen(new SettingsScreen(this, Settings.groupFor(m.id())));
            } else if (event.button() == 1 || dots) {
                String changed = Config.cycle(m.id());
                info = changed == null ? m.about() : changed;
                if (m.id().equals("hit_sound")) Features.playHitSound(minecraft);
            } else {
                Config.toggle(m.id());
            }
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int max = Math.max(0, (shown().size() + 1) / 2 - ROWS);
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (search.length() < 20) search += Character.toString(event.codepoint());
        scroll = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 259 && !search.isEmpty()) { // Backspace
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(event);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void onClose() {
        closing = true;
    }

    @Override
    public void tick() {
        if (closing && (!Config.get("animations") || Anim.get("menu", 0f) < 0.08f)) minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
