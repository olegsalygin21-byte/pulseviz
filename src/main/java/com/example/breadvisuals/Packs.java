package com.example.breadvisuals;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Particle styles for totem, hit, kill and trail, plus ready made sets. */
public final class Packs {
    public static final String[] STYLES = {"Хлеб", "Сердца", "Огонь", "Души", "Снег", "Сакура",
            "Молнии", "Ноты", "Звёзды", "Изумруды"};

    public static final String[][] EFFECTS = {
            {"fx_totem", "Тотем"}, {"fx_hit", "Удар"}, {"fx_kill", "Килл"}, {"fx_trail", "След"}};

    /** id, name, sky module, particle style */
    public static final String[][] SETS = {
            {"pack_bread", "Пак: Хлебный", "sky_bread", "0"}, {"pack_love", "Пак: Любовь", "sky_pink", "1"},
            {"pack_hell", "Пак: Адский", "sky_red", "2"}, {"pack_soul", "Пак: Призрак", "sky_mint", "3"},
            {"pack_winter", "Пак: Зимний", "sky_white", "4"}, {"pack_sakura", "Пак: Сакура", "sky_purple", "5"},
            {"pack_storm", "Пак: Гроза", "sky_blue", "6"}, {"pack_party", "Пак: Вечеринка", "sky_rainbow", "7"},
            {"pack_space", "Пак: Космос", "sky_black", "8"}, {"pack_nature", "Пак: Природа", "sky_green", "9"}};

    private Packs() {}

    public static String style(String id) {
        return STYLES[Config.option(id) % STYLES.length];
    }

    static ParticleOptions particle(String id) {
        return switch (Config.option(id) % STYLES.length) {
            case 1 -> ParticleTypes.HEART;
            case 2 -> ParticleTypes.FLAME;
            case 3 -> ParticleTypes.SOUL_FIRE_FLAME;
            case 4 -> ParticleTypes.SNOWFLAKE;
            case 5 -> ParticleTypes.CHERRY_LEAVES;
            case 6 -> ParticleTypes.ELECTRIC_SPARK;
            case 7 -> ParticleTypes.NOTE;
            case 8 -> ParticleTypes.END_ROD;
            case 9 -> ParticleTypes.HAPPY_VILLAGER;
            default -> new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BREAD));
        };
    }

    public static ParticleOptions totem(ParticleOptions vanilla) {
        return Config.get("fx_totem") ? particle("fx_totem") : vanilla;
    }

    static void burst(Minecraft mc, String id, double x, double y, double z, int count, double speed) {
        ParticleOptions type = particle(id);
        for (int i = 0; i < count; i++) {
            mc.level.addParticle(type, x + Math.random() - 0.5, y + Math.random() - 0.5, z + Math.random() - 0.5,
                    (Math.random() - 0.5) * speed, Math.random() * speed, (Math.random() - 0.5) * speed);
        }
    }
}
