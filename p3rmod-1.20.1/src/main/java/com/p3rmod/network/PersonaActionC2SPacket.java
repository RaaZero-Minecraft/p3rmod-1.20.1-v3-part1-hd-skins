package com.p3rmod.network;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaPlayerBuffManager;
import com.p3rmod.core.PersonaSkill;
import com.p3rmod.entity.PersonaEntity;
import com.p3rmod.item.EvokerItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

public class PersonaActionC2SPacket {
    public enum Action {
        TOGGLE_SUMMON,
        CAST_SKILL,
        CYCLE_SKILL,
        CYCLE_PERSONA,
        CAST_THEURGY
    }

    private final Action action;

    public PersonaActionC2SPacket(Action action) {
        this.action = action;
    }

    public static void encode(PersonaActionC2SPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.action);
    }

    public static PersonaActionC2SPacket decode(FriendlyByteBuf buf) {
        return new PersonaActionC2SPacket(buf.readEnum(Action.class));
    }

    public static void handle(PersonaActionC2SPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            if (!EvokerItem.hasEvoker(player)) {
                player.displayClientMessage(Component.literal("§c[ロック中] 召喚器を所持していないためペルソナ操作・召喚ができません！"), true);
                return;
            }

            if (msg.action == Action.TOGGLE_SUMMON) {
                EvokerItem.togglePersonaSummon(player);
                return;
            }

            player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                switch (msg.action) {
                    case CYCLE_SKILL -> {
                        data.cycleSkill();
                        PersonaSkill sk = data.getSelectedSkill();
                        player.displayClientMessage(Component.literal("§bスキル選択: §f" + sk.getJapaneseName()
                                + " §7[" + sk.getElement().getJapaneseName() + "]"), true);
                    }
                    case CYCLE_PERSONA -> {
                        data.cyclePersona();
                        PersonaPlayerBuffManager.invalidateCache(player);
                        PersonaPlayerBuffManager.syncPlayerAttributes(player);
                        PersonaInstance active = data.getActivePersona();
                        player.displayClientMessage(Component.literal("§bペルソナ切替: §e" + active.getSpecies().getJapaneseName()
                                + " §7(Lv." + active.getLevel() + " | 力" + active.getStr() + " 魔" + active.getMag()
                                + " 耐" + active.getEnd() + " 速" + active.getAgi() + " 運" + active.getLuk() + ")"), true);
                    }
                    case CAST_SKILL -> {
                        if (!data.isSummoned()) {
                            EvokerItem.togglePersonaSummon(player);
                        }
                        if (data.getCooldownTicks() > 0 && data.getOneMoreTicks() <= 0) {
                            return;
                        }
                        PersonaInstance active = data.getActivePersona();
                        PersonaSkill skill = data.getSelectedSkill();
                        if (skill.isPhysical()) {
                            float hpCost = player.getMaxHealth() * (skill.getCost() / 100.0f);
                            if (player.getHealth() <= hpCost + 1.0f) {
                                player.displayClientMessage(Component.literal("§cHPが足りません！"), true);
                                return;
                            }
                            player.setHealth(player.getHealth() - hpCost);
                        } else {
                            if (data.getCurrentSp() < skill.getCost()) {
                                player.displayClientMessage(Component.literal("§cSPが足りません！"), true);
                                return;
                            }
                            data.setCurrentSp(data.getCurrentSp() - skill.getCost());
                        }

                        triggerPersonaEntityAnim(player.serverLevel(), data.getActivePersonaEntityId());
                        LivingEntity target = findLookTarget(player, 16.0);
                        boolean oneMore = skill.execute(player.serverLevel(), player, active, target);

                        data.addTheurgy(oneMore ? 22 : 12);
                        if (oneMore) {
                            data.setCooldownTicks(0);
                            data.setOneMoreTicks(80);
                            player.displayClientMessage(Component.literal("§e§l1 MORE!! §b弱点を突いた！連続行動可能！"), true);
                        } else {
                            data.setOneMoreTicks(0);
                            data.setCooldownTicks(20);
                        }
                    }
                    case CAST_THEURGY -> {
                        if (data.getTheurgyGauge() < 100) {
                            player.displayClientMessage(Component.literal("§7テウルギアゲージが100%に達していません (" + data.getTheurgyGauge() + "%)"), true);
                            return;
                        }
                        if (!data.isSummoned()) {
                            EvokerItem.togglePersonaSummon(player);
                        }
                        data.setTheurgyGauge(0);
                        PersonaInstance active = data.getActivePersona();
                        PersonaSkill theurgy = active.getSpecies().getTheurgySkill();
                        triggerPersonaEntityAnim(player.serverLevel(), data.getActivePersonaEntityId());
                        player.displayClientMessage(Component.literal("§b§l【THEURGY】 " + theurgy.getJapaneseName() + "！！"), true);
                        theurgy.execute(player.serverLevel(), player, active, findLookTarget(player, 20.0));
                    }
                    default -> {}
                }
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
            });
        });
        ctx.get().setPacketHandled(true);
    }

    private static void triggerPersonaEntityAnim(ServerLevel level, int entityId) {
        if (entityId >= 0) {
            Entity e = level.getEntity(entityId);
            if (e instanceof PersonaEntity pe) {
                pe.triggerAttackAnimation();
            }
        }
    }

    private static LivingEntity findLookTarget(ServerPlayer player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(range)).inflate(2.5);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class, searchBox, e -> e != player && e.isAlive());
        return candidates.stream()
                .min(Comparator.comparingDouble(e -> e.position().distanceToSqr(eye.add(look.scale(Math.min(range, e.distanceTo(player)))))))
                .orElse(null);
    }
}
