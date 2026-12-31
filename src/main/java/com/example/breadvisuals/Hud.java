package com.example.breadvisuals;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.Items;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Hud() {}

    /** A movable HUD element. dx and dy are the default position as screen fractions. */
    public record Widget(String id, int w, int h, float dx, float dy) {
        public int x(int screenW) {
            float[] p = Config.pos(id);
            return Math.round((p == null ? dx : p[0]) * Math.max(0, screenW - width()));
        }

        public int y(int screenH) {
            float[] p = Config.pos(id);
            return Math.round((p == null ? dy : p[1]) * Math.max(0, screenH - height()));
        }

        public int width() {
            return Math.round(w * Config.scale(id));
        }

        public int height() {
            return Math.round(h * Config.scale(id));
        }
    }

    public static boolean visible = true;

    private static final List<Widget> BASE = List.of(
            new Widget("watermark", 180, 21, 0.95f, 0.1f),
            new Widget("player_card", 130, 34, 0.05f, 0.64f),
            new Widget("armor", 94, 20, 0.09f, 0.76f),
            new Widget("potions", 136, 80, 0.93f, 0.68f),
            new Widget("keystrokes", 64, 86, 0.01f, 0.05f),
            new Widget("death_marker", 120, 28, 0.34f, 0.07f),
            new Widget("keybinds", 96, 62, 0.07f, 0.13f),
            new Widget("coords", 160, 17, 0.01f, 0.98f),
            new Widget("target", 130, 34, 0.65f, 0.55f),
            new Widget("cps", 70, 17, 0.25f, 0.98f),
            new Widget("speed", 70, 17, 0.4f, 0.98f),
            new Widget("clock", 70, 17, 0.55f, 0.98f),
            new Widget("pickups", 130, 62, 0.99f, 0.95f),
            new Widget("memory", 90, 17, 0.99f, 0.02f),
            new Widget("session", 90, 17, 0.78f, 0.02f),
            new Widget("totems", 70, 17, 0.6f, 0.82f),
            new Widget("low_hp", 110, 17, 0.5f, 0.68f));

    public static final List<Widget> WIDGETS =
            java.util.stream.Stream.concat(BASE.stream(), Info.widgets().stream()).toList();

    private static LivingEntity lastTarget;

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || !visible) return;
        Features.countClicks(mc);
        if (mc.screen instanceof HudEditorScreen) return;
        Visuals.overlay(g, mc);
        for (Widget widget : WIDGETS) {
            if (!Config.get(widget.id())) {
                Anim.reset("show." + widget.id());
                continue;
            }
            drawScaled(g, mc, widget, false);
        }
    }

    private static final long START = System.currentTimeMillis();

    public static void drawScaled(GuiGraphics g, Minecraft mc, Widget widget, boolean preview) {
        float scale = Config.scale(widget.id());
        float show = preview ? 1f : Anim.get("show." + widget.id(), 1f, 0f);
        g.pose().pushMatrix();
        g.pose().translate(widget.x(g.guiWidth()), widget.y(g.guiHeight()) + (1f - show) * 8f);
        g.pose().scale(scale * (0.85f + 0.15f * show), scale * (0.85f + 0.15f * show));
        draw(g, mc, widget, 0, 0, preview);
        g.pose().popMatrix();
    }

    /** With preview set, empty elements still show a sample so they can be dragged. */
    public static void draw(GuiGraphics g, Minecraft mc, Widget widget, int x, int y, boolean preview) {
        String name = mc.player.getName().getString();
        switch (widget.id()) {
            case "watermark" -> {
                PlayerInfo info = mc.getConnection() == null ? null
                        : mc.getConnection().getPlayerInfo(mc.player.getUUID());
                Draw.panel(g, x, y, 180, 21);
                Draw.bread(g, x + 15, y + 10, 18);
                PlayerFaceRenderer.draw(g, mc.player.getSkin(), x + 30, y + 5, 11);
                Draw.text(g, Draw.trim(name, 62), x + 45, y + 7, Draw.TEXT);
                Draw.text(g, (info == null ? 0 : info.getLatency()) + " ms", x + 112, y + 7, Draw.MUTED);
                Draw.text(g, mc.getFps() + " FPS", x + 142, y + 7, Draw.TEXT);
            }
            case "keybinds" -> {
                String[][] rows = {{"Menu", "RAlt"}, {"HUD", "V"}, {"Brightness", "K"}, {"Zoom", "C"}};
                Draw.panel(g, x, y, 96, 62);
                Draw.text(g, "Keybinds", x + 8, y + 6, Draw.TEXT);
                for (int i = 0; i < rows.length; i++) {
                    Draw.text(g, rows[i][0], x + 8, y + 19 + i * 10, Draw.MUTED);
                    Draw.text(g, rows[i][1], x + 88 - Draw.width(rows[i][1]), y + 19 + i * 10, Draw.TEXT);
                }
            }
            case "player_card" -> card(g, mc, x, y, name, mc.player.getHealth(), mc.player.getMaxHealth());
            case "armor" -> {
                Draw.panel(g, x, y, 94, 20);
                int ix = x + 3;
                for (EquipmentSlot slot : SLOTS) {
                    ItemStack stack = mc.player.getItemBySlot(slot);
                    if (!stack.isEmpty()) {
                        g.renderItem(stack, ix, y + 2);
                        g.renderItemDecorations(mc.font, stack, ix, y + 2);
                    }
                    ix += 18;
                }
            }
            case "potions" -> potions(g, mc, x, y, preview);
            case "keystrokes" -> keystrokes(g, mc, x, y);
            case "death_marker" -> {
                BlockPos p = Features.deathPos;
                boolean here = p != null && mc.level.dimension() == Features.deathDimension;
                if (here || preview) {
                    int dist = here ? (int) Math.sqrt(mc.player.blockPosition().distSqr(p)) : 13;
                    Draw.panel(g, x, y, 120, 18);
                    Draw.text(g, "Метка смерти", x + 10, y + 5, Draw.TEXT);
                    Draw.text(g, dist + " м", x + 112 - Draw.width(dist + " м"), y + 5, Draw.ACCENT);
                    Draw.round(g, x + 57, y + 22, 6, 6, Draw.ACCENT);
                }
            }
            case "coords" -> {
                BlockPos p = mc.player.blockPosition();
                label(g, mc, widget, x, y, "XYZ " + p.getX() + " " + p.getY() + " " + p.getZ()
                        + " | " + mc.player.getDirection().getName());
            }
            case "target" -> {
                LivingEntity looked = mc.crosshairPickEntity instanceof LivingEntity t ? t : null;
                if (looked != null) lastTarget = looked;
                float in = Anim.get("target", looked != null || preview ? 1f : 0f, 0f);
                LivingEntity shown = preview && looked == null ? mc.player : lastTarget;
                if (shown != null && (in > 0.02f || preview)) {
                    g.pose().pushMatrix();
                    g.pose().translate(65f + (1f - in) * 30f, 17f);
                    g.pose().scale(in, in);
                    g.pose().translate(-65f, -17f);
                    card(g, mc, 0, 0, shown.getName().getString(), shown.getHealth(), shown.getMaxHealth());
                    if (shown.hurtTime > 0) Draw.round(g, 0, 0, 130, 34, shown.hurtTime * 12 << 24 | 0xFF3030);
                    g.pose().popMatrix();
                }
            }
            case "cps" -> label(g, mc, widget, x, y, Features.cps() + " CPS");
            case "speed" -> label(g, mc, widget, x, y, String.format("%.1f б/с", Features.speed));
            case "clock" -> label(g, mc, widget, x, y, LocalTime.now().format(CLOCK));
            case "pickups" -> {
                List<String> lines = Features.pickupLines();
                if (lines.isEmpty() && preview) lines = List.of("+1 Алмаз", "+16 Камень");
                int row = y;
                for (String line : lines) {
                    Draw.text(g, Draw.trim(line, 130), x, row, Draw.TEXT);
                    row += 12;
                }
            }
            case "memory" -> {
                Runtime r = Runtime.getRuntime();
                label(g, mc, widget, x, y, "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " МБ");
            }
            case "session" -> {
                long sec = (System.currentTimeMillis() - START) / 1000;
                label(g, mc, widget, x, y, String.format("%d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60));
            }
            case "totems" -> {
                int count = 0;
                var inventory = mc.player.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    if (inventory.getItem(i).is(Items.TOTEM_OF_UNDYING)) count += inventory.getItem(i).getCount();
                }
                label(g, mc, widget, x, y, "Тотемы: " + count);
            }
            case "low_hp" -> {
                if (preview || mc.player.getHealth() <= 6f && mc.player.isAlive()) {
                    int pulse = (int) (150 + 80 * Math.sin(System.currentTimeMillis() / 150.0));
                    Draw.round(g, x, y, 110, 17, pulse << 24 | 0xB91C1C);
                    Draw.text(g, "Мало здоровья!", x + (110 - Draw.width("Мало здоровья!")) / 2, y + 5, Draw.TEXT);
                }
            }
            default -> {
                String text = Info.text(mc, widget.id());
                if (text == null && preview) text = widget.id();
                if (text != null) label(g, mc, widget, x, y, text);
            }
        }
    }

    private static void label(GuiGraphics g, Minecraft mc, Widget widget, int x, int y, String text) {
        String cut = Draw.trim(text, widget.w() - 8);
        Draw.panel(g, x, y, widget.w(), 17);
        Draw.text(g, cut, x + (widget.w() - Draw.width(cut)) / 2, y + 5, Draw.TEXT);
    }

    private static void card(GuiGraphics g, Minecraft mc, int x, int y, String name, float hp, float maxHp) {
        int bar = (int) Anim.get("hp." + name, 90 * Math.min(1f, hp / Math.max(1f, maxHp)));
        Draw.panel(g, x, y, 130, 34);
        AbstractClientPlayer owner = mc.level.players().stream()
                .filter(pl -> pl.getName().getString().equals(name)).findFirst().orElse(null);
        boolean self = owner != null;
        if (self) PlayerFaceRenderer.draw(g, owner.getSkin(), x + 7, y + 6, 12);
        Draw.text(g, Draw.trim(name, 98), x + (self ? 24 : 8), y + 8, Draw.TEXT);
        Draw.round(g, x + 8, y + 24, 90, 4, 0x60000000);
        if (bar >= 4) Draw.round(g, x + 8, y + 24, bar, 4, Draw.ACCENT);
        Draw.text(g, Math.round(hp) + "hp", x + 104, y + 22, Draw.ACCENT);
    }

    private static void potions(GuiGraphics g, Minecraft mc, int x, int y, boolean preview) {
        var effects = mc.player.getActiveEffects().stream()
                .filter(e -> e != Features.ownNightVision).toList();
        if (effects.isEmpty() && !preview) return;
        Draw.panel(g, x, y, 136, Math.round(Anim.get("potions.h", 24 + effects.size() * 14)));
        Draw.bread(g, x + 13, y + 11, 18);
        Draw.text(g, "Potions", x + 24, y + 7, Draw.TEXT);
        int row = y + 22;
        for (MobEffectInstance effect : effects) {
            String title = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) title += " " + (effect.getAmplifier() + 1);
            int s = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : s / 60 + ":" + String.format("%02d", s % 60);
            g.fill(x + 6, row, x + 8, row + 10, 0xFF000000 | effect.getEffect().value().getColor());
            g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effect.getEffect()),
                    x + 11, row, 10, 10);
            Draw.text(g, Draw.trim(title, 76), x + 25, row + 1, Draw.TEXT);
            Draw.text(g, time, x + 130 - Draw.width(time), row + 1, Draw.MUTED);
            row += 14;
        }
    }

    private static void keystrokes(GuiGraphics g, Minecraft mc, int x, int y) {
        var o = mc.options;
        key(g, mc, o.keyUp, "W", x + 22, y, 20);
        key(g, mc, o.keyLeft, "A", x, y + 22, 20);
        key(g, mc, o.keyDown, "S", x + 22, y + 22, 20);
        key(g, mc, o.keyRight, "D", x + 44, y + 22, 20);
        key(g, mc, o.keyAttack, "LMB", x, y + 44, 31);
        key(g, mc, o.keyUse, "RMB", x + 33, y + 44, 31);
        key(g, mc, o.keyJump, "SPACE", x, y + 66, 64);
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        Draw.round(g, x, y, w, 20, Anim.mix(Draw.panelColor(), Draw.ACCENT, Anim.get("key." + label, k.isDown() ? 1f : 0f)));
        Draw.text(g, label, x + (w - Draw.width(label)) / 2, y + 6, Draw.TEXT);
    }

    /** Replaces the vanilla crosshair while the module is on. */
    public static void crosshair(GuiGraphics g) {
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;
        int len = (int) Settings.get("cross_len");
        int gap = (int) Settings.get("cross_gap");
        int t = (int) Settings.get("cross_width");
        int o = t / 2;
        g.fill(x - gap - len, y - o, x - gap, y - o + t, Draw.ACCENT);
        g.fill(x + gap + 1, y - o, x + gap + 1 + len, y - o + t, Draw.ACCENT);
        g.fill(x - o, y - gap - len, x - o + t, y - gap, Draw.ACCENT);
        g.fill(x - o, y + gap + 1, x - o + t, y + gap + 1 + len, Draw.ACCENT);
        if (Settings.get("cross_dot") > 0.5f) g.fill(x, y, x + 1, y + 1, Draw.ACCENT);
    }
}
