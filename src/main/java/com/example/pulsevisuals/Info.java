package com.example.pulsevisuals;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** One line information widgets. */
public final class Info {
    public static final String[][] LIST = {
            {"biome", "Biome", "Биом"}, {"light", "Light Level", "Освещение блока"},
            {"nether", "Nether Coords", "Координаты в другом мире"}, {"world_time", "World Time", "Время в мире"},
            {"day", "Day Counter", "Номер дня"}, {"server", "Server IP", "Адрес сервера"},
            {"online", "Online", "Игроков на сервере"}, {"xp", "XP", "Уровень и прогресс"},
            {"food", "Food", "Голод и насыщение"}, {"arrows", "Arrows", "Сколько стрел"},
            {"gapples", "Gapples", "Сколько золотых яблок"}, {"slots", "Free Slots", "Свободные слоты"},
            {"durability", "Durability", "Прочность предмета в руке"}, {"block", "Block Info", "На какой блок смотришь"},
            {"distance", "Distance", "Расстояние до блока"}, {"entities", "Entities", "Сущности вокруг"},
            {"air", "Air Timer", "Запас воздуха под водой"}, {"fall", "Fall Distance", "Высота падения"},
            {"waypoint", "Waypoint", "Клавиша B ставит точку"}, {"armor_warn", "Armor Warning", "Броня скоро сломается"},
            {"inv_full", "Inventory Full", "Инвентарь заполнен"},
            {"angle", "Angle", "Углы поворота камеры"},
            {"date", "Date", "Сегодняшняя дата"},
            {"pearls", "Pearls", "Сколько эндер-жемчуга"},
            {"crystals", "Crystals", "Сколько кристаллов"},
            {"obsidian", "Obsidian", "Сколько обсидиана"},
            {"cobwebs", "Cobwebs", "Сколько паутины"},
            {"xpbottles", "XP Bottles", "Пузырьки опыта"},
            {"bread_count", "Bread", "Сколько хлеба"},
            {"combo", "Combo", "Серия ударов"},
            {"hit_distance", "Hit Distance", "Расстояние до центра цели при ударе"},
            {"ping", "Ping", "Задержка до сервера"},
            {"height", "Height", "Высота над уровнем моря"}};

    static BlockPos waypoint;
    static int combo;
    static long lastHit;
    static double reach;

    private Info() {}

    static List<Hud.Widget> widgets() {
        List<Hud.Widget> out = new ArrayList<>();
        for (int i = 0; i < LIST.length; i++) {
            out.add(new Hud.Widget(LIST[i][0], 130, 17, 0.2f + 0.2f * (i % 4), 0.14f + 0.065f * (i / 4)));
        }
        return out;
    }

    private static int count(Minecraft mc, Item item) {
        int n = 0;
        var inventory = mc.player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).is(item)) n += inventory.getItem(i).getCount();
        }
        return n;
    }

    private static int freeSlots(Minecraft mc) {
        int n = 0;
        for (int i = 0; i < 36; i++) {
            if (mc.player.getInventory().getItem(i).isEmpty()) n++;
        }
        return n;
    }

    /** Null means there is nothing to show right now. */
    static String text(Minecraft mc, String id) {
        var p = mc.player;
        BlockPos pos = p.blockPosition();
        BlockHitResult hit = mc.hitResult instanceof BlockHitResult b && b.getType() != HitResult.Type.MISS ? b : null;
        switch (id) {
            case "biome": return mc.level.getBiome(pos).getRegisteredName().replace("minecraft:", "");
            case "light": return "Свет: " + mc.level.getMaxLocalRawBrightness(pos);
            case "nether": {
                boolean nether = mc.level.dimension() == net.minecraft.world.level.Level.NETHER;
                double f = nether ? 8 : 0.125;
                return (nether ? "Обычный: " : "Незер: ") + (int) (pos.getX() * f) + " " + (int) (pos.getZ() * f);
            }
            case "world_time": {
                long t = (mc.level.getDayTime() + 6000) % 24000;
                return String.format("В мире %02d:%02d", t / 1000, t % 1000 * 60 / 1000);
            }
            case "day": return "День " + mc.level.getDayTime() / 24000;
            case "server": return mc.getCurrentServer() == null ? "Одиночная игра" : mc.getCurrentServer().ip;
            case "online": return mc.getConnection() == null ? null : "Онлайн: " + mc.getConnection().getOnlinePlayers().size();
            case "xp": return "Уровень " + p.experienceLevel + " (" + (int) (p.experienceProgress * 100) + "%)";
            case "food": return "Еда " + p.getFoodData().getFoodLevel() + " | насыщ. " + (int) p.getFoodData().getSaturationLevel();
            case "arrows": return "Стрелы: " + count(mc, Items.ARROW);
            case "gapples": return "Гэпплы: " + count(mc, Items.GOLDEN_APPLE);
            case "slots": return "Свободно: " + freeSlots(mc);
            case "durability": {
                ItemStack s = p.getMainHandItem();
                return s.isDamageableItem() ? "Прочность: " + (s.getMaxDamage() - s.getDamageValue()) : null;
            }
            case "block": return hit == null ? null : mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
            case "distance": return hit == null ? null : String.format("До блока %.1f м", hit.getLocation().distanceTo(p.getEyePosition()));
            case "entities": {
                int n = 0;
                for (var e : mc.level.entitiesForRendering()) n++;
                return "Сущности: " + n;
            }
            case "air": return p.getAirSupply() < p.getMaxAirSupply() ? "Воздух: " + Math.max(0, p.getAirSupply() / 20) + " с" : null;
            case "fall": return p.fallDistance > 2 ? String.format("Падение %.0f м", (double) p.fallDistance) : null;
            case "waypoint": return waypoint == null ? null
                    : "Точка: " + (int) Math.sqrt(pos.distSqr(waypoint)) + " м";
            case "armor_warn": {
                for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack s = p.getItemBySlot(slot);
                    if (s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() < s.getMaxDamage() / 10) {
                        return "Броня ломается!";
                    }
                }
                return null;
            }
            case "inv_full": return freeSlots(mc) == 0 ? "Инвентарь полон!" : null;
            case "angle": return String.format("Yaw %.1f | Pitch %.1f", net.minecraft.util.Mth.wrapDegrees(p.getYRot()), p.getXRot());
            case "date": return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            case "pearls": return "Жемчуг: " + count(mc, Items.ENDER_PEARL);
            case "crystals": return "Кристаллы: " + count(mc, Items.END_CRYSTAL);
            case "obsidian": return "Обсидиан: " + count(mc, Items.OBSIDIAN);
            case "cobwebs": return "Паутина: " + count(mc, Items.COBWEB);
            case "xpbottles": return "Пузырьки: " + count(mc, Items.EXPERIENCE_BOTTLE);
            case "bread_count": return "Хлеб: " + count(mc, Items.BREAD);
            case "combo": return System.currentTimeMillis() - lastHit < 3000 ? "Комбо x" + combo : null;
            case "hit_distance": return System.currentTimeMillis() - lastHit < 3000 ? String.format("Удар с %.2f м", reach) : null;
            case "ping": {
                var info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(p.getUUID());
                return info == null ? null : "Пинг " + info.getLatency() + " мс";
            }
            case "height": return "Высота: " + (pos.getY() - 63);
            default: return null;
        }
    }
}
