package com.p3rmod.progression;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Persistent protagonist level, EXP and player-allocated P3R stats. */
public final class ProtagonistProgressionSystem {
    public static final int STAT_POINTS_PER_LEVEL = 3;
    public static final int MAX_STAT = 99;
    private static final String DATA_KEY = "p3r_protagonist_progress";
    private static final UUID STR_UUID = uuid("p3r_player_strength");
    private static final UUID END_HP_UUID = uuid("p3r_player_end_hp");
    private static final UUID END_ARMOR_UUID = uuid("p3r_player_end_armor");
    private static final UUID AGI_UUID = uuid("p3r_player_agility");
    private static final UUID LUCK_UUID = uuid("p3r_player_luck");

    private ProtagonistProgressionSystem() {}
    private static UUID uuid(String name) { return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)); }

    public static CompoundTag getData(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ServerPlayer.PERSISTED_NBT_TAG)) root.put(ServerPlayer.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag persisted = root.getCompound(ServerPlayer.PERSISTED_NBT_TAG);
        if (!persisted.contains(DATA_KEY)) {
            CompoundTag init = new CompoundTag();
            init.putInt("level", 1);
            init.putLong("exp", 0L);
            init.putInt("unspent", 0);
            init.putInt("st", 5); init.putInt("ma", 5); init.putInt("en", 5); init.putInt("ag", 5); init.putInt("lu", 5);
            persisted.put(DATA_KEY, init);
        }
        return persisted.getCompound(DATA_KEY);
    }

    public static int getStat(ServerPlayer player, String stat) { return getData(player).getInt(stat); }
    public static int getLevel(ServerPlayer player) { return getData(player).getInt("level"); }

    public static void grantBattleExp(ServerPlayer player, int amount, String source) {
        if (amount <= 0) return;
        CompoundTag data = getData(player);
        int level = Math.max(1, data.getInt("level"));
        int startLevel = level;
        long exp = data.getLong("exp") + amount;
        int points = data.getInt("unspent");
        while (level < P3RExperienceTable.MAX_LEVEL) {
            int required = P3RExperienceTable.getNextExp(level);
            if (required <= 0 || exp < required) break;
            exp -= required;
            level++;
            points += STAT_POINTS_PER_LEVEL;
        }
        if (level >= P3RExperienceTable.MAX_LEVEL) exp = 0;
        data.putInt("level", level);
        data.putLong("exp", exp);
        data.putInt("unspent", points);
        player.sendSystemMessage(Component.literal("§e[主人公EXP] " + source + " §f+" + amount + " EXP"));
        if (level > startLevel) {
            player.level().playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.15F);
            player.sendSystemMessage(Component.literal("§b§l[LEVEL UP] §f主人公 Lv." + startLevel + " → Lv." + level
                    + " §e(ステータスポイント +" + ((level - startLevel) * STAT_POINTS_PER_LEVEL) + ")"));
        }
        applyAttributes(player);
    }

    public static boolean allocate(ServerPlayer player, String stat, int amount) {
        String key = stat.toLowerCase(java.util.Locale.ROOT);
        if (!key.equals("st") && !key.equals("ma") && !key.equals("en") && !key.equals("ag") && !key.equals("lu")) {
            player.sendSystemMessage(Component.literal("§c指定可能: st / ma / en / ag / lu")); return false;
        }
        CompoundTag data = getData(player);
        int remaining = data.getInt("unspent");
        int value = data.getInt(key);
        if (amount <= 0 || remaining <= 0 || value >= MAX_STAT) {
            player.sendSystemMessage(Component.literal("§cポイント不足、またはステータス上限(99)です。")); return false;
        }
        int actual = Math.min(amount, Math.min(remaining, MAX_STAT - value));
        data.putInt(key, value + actual);
        data.putInt("unspent", remaining - actual);
        applyAttributes(player);
        player.sendSystemMessage(Component.literal("§a[能力成長] " + statName(key) + " " + value + " → " + (value + actual)
                + " §7(未使用 " + (remaining - actual) + "pt)"));
        return true;
    }

    public static void applyAttributes(ServerPlayer player) {
        CompoundTag data = getData(player);
        double strength = Math.max(0, data.getInt("st") - 5);
        double endurance = Math.max(0, data.getInt("en") - 5);
        double agility = Math.max(0, data.getInt("ag") - 5);
        double luck = Math.max(0, data.getInt("lu") - 5);
        float oldMax = player.getMaxHealth();
        modifier(player.getAttribute(Attributes.ATTACK_DAMAGE), STR_UUID, "P3R protagonist Strength", strength * 0.25);
        modifier(player.getAttribute(Attributes.MAX_HEALTH), END_HP_UUID, "P3R protagonist Endurance HP", endurance * 0.4);
        modifier(player.getAttribute(Attributes.ARMOR), END_ARMOR_UUID, "P3R protagonist Endurance Armor", endurance * 0.2);
        modifier(player.getAttribute(Attributes.MOVEMENT_SPEED), AGI_UUID, "P3R protagonist Agility", agility * 0.0012);
        modifier(player.getAttribute(Attributes.LUCK), LUCK_UUID, "P3R protagonist Luck", luck * 0.1);
        if (player.getMaxHealth() > oldMax) player.heal(player.getMaxHealth() - oldMax);
        else if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    private static void modifier(AttributeInstance instance, UUID id, String name, double value) {
        if (instance == null) return;
        instance.removeModifier(id);
        if (value != 0) instance.addTransientModifier(new AttributeModifier(id, name, value, AttributeModifier.Operation.ADDITION));
    }

    public static void sendStatus(ServerPlayer player) {
        CompoundTag data = getData(player);
        int level = data.getInt("level");
        int needed = P3RExperienceTable.getNextExp(level);
        int points = data.getInt("unspent");
        player.sendSystemMessage(Component.literal("§9===== 主人公ステータス ====="));
        player.sendSystemMessage(Component.literal("§fLv.§e" + level + "§7/250  EXP: §a" + data.getLong("exp") + "§7/" + (needed == 0 ? "MAX" : needed) + "  §6未使用pt: " + points));
        String[][] stats = {{"st","力"},{"ma","魔"},{"en","耐"},{"ag","速"},{"lu","運"}};
        for (String[] row : stats) {
            MutableComponent line = Component.literal("§f" + row[1] + ": §e" + data.getInt(row[0]) + "/99 ");
            if (points > 0 && data.getInt(row[0]) < MAX_STAT) {
                line.append(button("[+1]", "/p3r stat " + row[0] + " 1", ChatFormatting.GREEN));
                line.append(Component.literal(" "));
                line.append(button("[+5]", "/p3r stat " + row[0] + " 5", ChatFormatting.AQUA));
            }
            player.sendSystemMessage(line);
        }
        player.sendSystemMessage(Component.literal("§9============================"));
    }

    private static MutableComponent button(String label, String command, ChatFormatting color) {
        return Component.literal(label).withStyle(style -> style.withColor(color).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("クリックして能力ポイントを振り分け"))));
    }
    private static String statName(String key) { return switch (key) {
        case "st" -> "力"; case "ma" -> "魔"; case "en" -> "耐"; case "ag" -> "速"; case "lu" -> "運"; default -> key;
    }; }
}
