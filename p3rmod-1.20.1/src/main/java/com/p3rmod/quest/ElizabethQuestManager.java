package com.p3rmod.quest;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.p3rmod.P3RMod;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.item.ModItems;
import com.p3rmod.world.TartarusManager;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public final class ElizabethQuestManager {
    private ElizabethQuestManager() {}
    private static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains("p3r_elizabeth_quests")) root.put("p3r_elizabeth_quests", new CompoundTag());
        return root.getCompound("p3r_elizabeth_quests");
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide
                || !(event.player instanceof ServerPlayer player) || player.tickCount % 20 != 0
                || !TartarusManager.isInTartarus(player.level())) return;
        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(persona -> {
            CompoundTag q = data(player);
            int floor = persona.getCurrentTartarusFloor();
            q.putInt("max_floor", Math.max(q.getInt("max_floor"), floor));
            if (floor >= 263) q.putBoolean("reached_263", true);
        });
    }

    @SubscribeEvent
    public static void onShadowKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !TartarusManager.isInTartarus(event.getEntity().level())) return;
        CompoundTag q = data(player);
        q.putInt("shadow_kills", q.getInt("shadow_kills") + 1);
        if (event.getEntity() instanceof com.p3rmod.entity.BossShadowEntity) q.putBoolean("boss_killed", true);
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("p3r")
                .then(Commands.literal("mission")
                        .then(Commands.literal("status").executes(ctx -> {
                            if (!(ctx.getSource().getEntity() instanceof ServerPlayer player)) return 0;
                            CompoundTag q = data(player);
                            player.sendSystemMessage(Component.literal("§9[エリザベス依頼] 到達最高階: " + q.getInt("max_floor")
                                    + " / 263、シャドウ討伐: " + q.getInt("shadow_kills") + " / 50、ボス討伐: " + q.getBoolean("boss_killed")));
                            return 1;
                        }))
                        .then(Commands.literal("claim").then(Commands.argument("id", StringArgumentType.word())
                                .executes(ctx -> claim(ctx.getSource().getPlayerOrException(), StringArgumentType.getString(ctx, "id")))))));
    }

    private static int claim(ServerPlayer player, String id) {
        CompoundTag q = data(player);
        String completeKey = "claimed_" + id;
        if (q.getBoolean(completeKey)) {
            player.sendSystemMessage(Component.literal("§7この依頼報酬は受取済みです。"));
            return 0;
        }
        Item reward;
        String title;
        switch (id.toLowerCase()) {
            case "frost" -> {
                if (q.getInt("max_floor") < 20) return notReady(player, "第20階へ到達");
                reward = ModItems.GROWTH_INCENSE.get(); title = "成長の香";
            }
            case "shadow" -> {
                if (q.getInt("shadow_kills") < 50) return notReady(player, "シャドウ50体討伐");
                reward = ModItems.SOUL_FOOD.get(); title = "ソウルフード";
            }
            case "boss" -> {
                if (!q.getBoolean("boss_killed")) return notReady(player, "フロアボス討伐");
                reward = ModItems.BEAD_CHAIN.get(); title = "宝玉輪";
            }
            case "nyx" -> {
                if (!q.getBoolean("reached_263")) return notReady(player, "第263階へ到達");
                reward = ModItems.OMNIPOTENT_ORB.get(); title = "全能の真球";
            }
            default -> {
                player.sendSystemMessage(Component.literal("§c依頼ID: frost / shadow / boss / nyx"));
                return 0;
            }
        }
        q.putBoolean(completeKey, true);
        ItemStack stack = new ItemStack(reward);
        if (!player.getInventory().add(stack)) player.drop(stack, false);
        player.sendSystemMessage(Component.literal("§9[エリザベス] ご依頼達成です。報酬『" + title + "』をお受け取りください。"));
        return 1;
    }

    private static int notReady(ServerPlayer player, String requirement) {
        player.sendSystemMessage(Component.literal("§b[エリザベス依頼] 達成条件: " + requirement));
        return 0;
    }
}
