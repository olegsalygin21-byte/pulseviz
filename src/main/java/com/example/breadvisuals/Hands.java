package com.example.breadvisuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;

/** First person position, size and animation of held items. */
public final class Hands {
    public static final String[][] LIST = {
            {"hand_custom", "Custom Hand", "Позиция и размер: кнопка ..."}, {"hand_small", "Small Items", "Маленькие предметы"},
            {"hand_low", "Low Hands", "Руки ниже"}, {"hand_spin", "Item Spin", "Предмет крутится"},
            {"hand_float", "Item Float", "Предмет плавно качается"}, {"hand_no_offhand", "Hide Offhand", "Прячет левую руку"}};

    private Hands() {}

    public static void apply(PoseStack pose, boolean mainHand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean right = (mc.player.getMainArm() == HumanoidArm.RIGHT) == mainHand;
        float side = right ? 1f : -1f;
        float time = System.currentTimeMillis() % 1000000 / 1000f;

        if (!mainHand && Config.get("hand_no_offhand")) {
            pose.translate(0f, -10f, 0f);
            return;
        }
        if (Config.get("hand_custom")) {
            pose.translate(side * Settings.get("hand_x"), Settings.get("hand_y"), Settings.get("hand_z"));
        }
        if (Config.get("hand_low")) pose.translate(0f, -0.2f, 0f);
        if (Config.get("hand_float")) pose.translate(0f, (float) Math.sin(time * 2.5f) * 0.03f, 0f);

        float scale = Config.get("hand_custom") ? Settings.get("hand_scale") : 1f;
        if (Config.get("hand_small")) scale *= 0.65f;
        boolean spin = Config.get("hand_spin");
        if (scale != 1f || spin) {
            // rotate and scale around the place where the item is held
            float px = side * 0.56f;
            pose.translate(px, -0.52f, -0.72f);
            if (spin) pose.mulPose(Axis.YP.rotationDegrees(time * 90f * Settings.get("spin_speed") % 360f));
            pose.scale(scale, scale, scale);
            pose.translate(-px, 0.52f, 0.72f);
        }
    }
}
