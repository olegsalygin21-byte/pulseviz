package com.example.pulsevisuals;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class Hud {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Hud() {}

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        int w = g.guiWidth();
        int h = g.guiHeight();
        String name = mc.player.getName().getString();

        if (Config.get("watermark")) {
            PlayerInfo info = mc.getConnection() == null ? null
                    : mc.getConnection().getPlayerInfo(mc.player.getUUID());
            String text = name + "  |  " + (info == null ? 0 : info.getLatency()) + " ms  |  " + mc.getFps() + " FPS";
            int tw = mc.font.width(text) + 12;
            Draw.round(g, w - tw - 4, 4, tw, 17, Draw.PANEL);
            g.drawString(mc.font, text, w - tw + 2, 9, Draw.TEXT, false);
        }

        if (Config.get("player_card")) {
            int y = h / 2 + 30;
            float max = Math.max(1f, mc.player.getMaxHealth());
            int bar = (int) (80 * Math.min(1f, mc.player.getHealth() / max));
            Draw.round(g, 4, y, 120, 30, Draw.PANEL);
            g.drawString(mc.font, name, 10, y + 6, Draw.TEXT, false);
            Draw.round(g, 10, y + 20, 80, 4, 0x60000000);
            if (bar >= 4) Draw.round(g, 10, y + 20, bar, 4, Draw.ACCENT);
            g.drawString(mc.font, Math.round(mc.player.getHealth()) + "hp", 96, y + 18, Draw.ACCENT, false);
        }

        if (Config.get("armor")) {
            int y = h / 2 + 63;
            Draw.round(g, 4, y, 94, 20, Draw.PANEL);
            int x = 7;
            for (EquipmentSlot slot : SLOTS) {
                ItemStack stack = mc.player.getItemBySlot(slot);
                if (!stack.isEmpty()) {
                    g.renderItem(stack, x, y + 2);
                    g.renderItemDecorations(mc.font, stack, x, y + 2);
                }
                x += 18;
            }
        }

        if (Config.get("potions")) potions(g, mc, w, h);
        if (Config.get("keystrokes")) keystrokes(g, mc);

        if (Config.get("death_marker") && Features.deathPos != null
                && mc.level.dimension() == Features.deathDimension) {
            var p = Features.deathPos;
            int dist = (int) Math.sqrt(mc.player.blockPosition().distSqr(p));
            String text = "Метка смерти  " + dist + " м  [" + p.getX() + " " + p.getY() + " " + p.getZ() + "]";
            int tw = mc.font.width(text) + 12;
            Draw.round(g, (w - tw) / 2, 16, tw, 17, Draw.PANEL);
            g.drawString(mc.font, text, (w - tw) / 2 + 6, 21, Draw.TEXT, false);
        }
    }

    private static void potions(GuiGraphics g, Minecraft mc, int w, int h) {
        var effects = mc.player.getActiveEffects().stream()
                .filter(e -> e != Features.ownNightVision).toList();
        if (effects.isEmpty()) return;
        int x = w - 134;
        int y = h / 2;
        Draw.round(g, x, y, 130, 20 + effects.size() * 12, Draw.PANEL);
        g.drawString(mc.font, "Potions", x + 8, y + 6, Draw.ACCENT, false);
        int row = y + 19;
        for (MobEffectInstance effect : effects) {
            String title = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) title += " " + (effect.getAmplifier() + 1);
            int s = effect.getDuration() / 20;
            String time = effect.isInfiniteDuration() ? "∞" : s / 60 + ":" + String.format("%02d", s % 60);
            g.drawString(mc.font, mc.font.plainSubstrByWidth(title, 82), x + 8, row, Draw.TEXT, false);
            g.drawString(mc.font, time, x + 122 - mc.font.width(time), row, Draw.MUTED, false);
            row += 12;
        }
    }

    private static void keystrokes(GuiGraphics g, Minecraft mc) {
        var o = mc.options;
        key(g, mc, o.keyUp, "W", 26, 26, 20);
        key(g, mc, o.keyLeft, "A", 4, 48, 20);
        key(g, mc, o.keyDown, "S", 26, 48, 20);
        key(g, mc, o.keyRight, "D", 48, 48, 20);
        key(g, mc, o.keyAttack, "LMB", 4, 70, 31);
        key(g, mc, o.keyUse, "RMB", 37, 70, 31);
        key(g, mc, o.keyJump, "SPACE", 4, 92, 64);
    }

    private static void key(GuiGraphics g, Minecraft mc, KeyMapping k, String label, int x, int y, int w) {
        Draw.round(g, x, y, w, 20, k.isDown() ? Draw.ACCENT : Draw.PANEL);
        g.drawString(mc.font, label, x + (w - mc.font.width(label)) / 2, y + 6, Draw.TEXT, false);
    }

    /** Replaces the vanilla crosshair while the module is on. */
    public static void crosshair(GuiGraphics g) {
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;
        g.fill(x - 6, y, x - 2, y + 1, Draw.ACCENT);
        g.fill(x + 3, y, x + 7, y + 1, Draw.ACCENT);
        g.fill(x, y - 6, x + 1, y - 2, Draw.ACCENT);
        g.fill(x, y + 3, x + 1, y + 7, Draw.ACCENT);
    }
}
