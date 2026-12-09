package com.p3rmod.event;

import com.p3rmod.P3RMod;
import com.p3rmod.block.ModBlocks;
import com.p3rmod.capability.PlayerPersonaData;
import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.MegidolaonEffectManager;
import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaPlayerBuffManager;
import com.p3rmod.core.PersonaSpecies;
import com.p3rmod.entity.*;
import com.p3rmod.item.EvokerItem;
import com.p3rmod.item.ModItems;
import com.p3rmod.item.PersonaMaskItem;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import com.p3rmod.world.TartarusManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = P3RMod.MODID)
public class ModEvents {

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerPersonaProvider.PLAYER_PERSONA).isPresent()) {
                event.addCapability(new ResourceLocation(P3RMod.MODID, "persona_data"), new PlayerPersonaProvider());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(oldStore -> {
            event.getEntity().getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(newStore -> {
                newStore.copyFrom(oldStore);
            });
        });
        event.getOriginal().invalidateCaps();
        if (event.getEntity() instanceof ServerPlayer sp) {
            PersonaPlayerBuffManager.invalidateCache(sp);
            PersonaPlayerBuffManager.syncPlayerAttributes(sp);
        }
    }

    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerPersonaData.class);
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                data.setSummoned(false);
                PersonaPlayerBuffManager.invalidateCache(sp);
                PersonaPlayerBuffManager.syncPlayerAttributes(sp);
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            PersonaPlayerBuffManager.invalidateCache(sp);
            PersonaPlayerBuffManager.syncPlayerAttributes(sp);
        }
    }

    // =========================================================================
    // 4-LAYER TARTARUS FOREIGN-ENTITY / OTHER-MOD MOB BLOCKER
    // =========================================================================

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (TartarusManager.isInTartarus(event.getLevel().getLevel())) {
            if (!TartarusManager.isAllowedInTartarus(event.getEntity())) {
                event.setResult(Event.Result.DENY);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (TartarusManager.isInTartarus(event.getLevel().getLevel())) {
            if (!TartarusManager.isAllowedInTartarus(event.getEntity())) {
                event.setSpawnCancelled(true);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (TartarusManager.isInTartarus(event.getLevel())) {
            Entity e = event.getEntity();
            if (!TartarusManager.isAllowedInTartarus(e)) {
                event.setCanceled(true);
                if (!event.getLevel().isClientSide) {
                    e.discard();
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        if (event.getDimension().equals(TartarusManager.TARTARUS_KEY)) {
            if (!(event.getEntity() instanceof Player)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.level.isClientSide && event.level instanceof ServerLevel sl) {
            MegidolaonEffectManager.tick(sl);
            if (TartarusManager.isInTartarus(sl) && (sl.getGameTime() % 5L == 0L)) {
                TartarusManager.purgeForeignEntities(sl);
            }
        }
    }

    // =========================================================================
    // DARK HOUR (00:00), PLAYER ATTRIBUTE SYNC & COMBAT / DROPS
    // =========================================================================

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide && event.player instanceof ServerPlayer sp) {
            ServerLevel sl = sp.serverLevel();

            // Keep active Persona stats reflected on the protagonist's attributes
            if (sp.tickCount % 5 == 0) {
                PersonaPlayerBuffManager.syncPlayerAttributes(sp);
            }

            if (sl.dimension().equals(Level.OVERWORLD) && EvokerItem.hasEvoker(sp)) {
                long dayTime = sl.getDayTime();
                long timeOfDay = dayTime % 24000L;
                long currentDay = dayTime / 24000L;
                if (timeOfDay >= 18000L && timeOfDay <= 18040L) {
                    sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                        if (data.getLastMidnightDoorDay() != currentDay) {
                            data.setLastMidnightDoorDay(currentDay);
                            spawnVelvetDoorNearPlayer(sl, sp, data.getSavedTartarusFloor());
                        }
                    });
                }
            }

            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                boolean dirty = false;
                if (data.isSummoned() && !EvokerItem.hasEvoker(sp)) {
                    data.setSummoned(false);
                    dirty = true;
                }
                if (data.getCooldownTicks() > 0) {
                    data.setCooldownTicks(data.getCooldownTicks() - 1);
                    dirty = true;
                }
                if (data.getOneMoreTicks() > 0) {
                    data.setOneMoreTicks(data.getOneMoreTicks() - 1);
                    dirty = true;
                }
                if (sp.tickCount % 60 == 0 && data.getCurrentSp() < data.getMaxSp()) {
                    data.setCurrentSp(data.getCurrentSp() + 2);
                    dirty = true;
                }
                if (dirty && sp.tickCount % 5 == 0) {
                    ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
                }
            });
        }
    }

    private static void spawnVelvetDoorNearPlayer(ServerLevel level, ServerPlayer player, int resumeFloor) {
        Vec3 look = player.getLookAngle();
        int tx = (int) Math.floor(player.getX() + look.x * 3.0);
        int tz = (int) Math.floor(player.getZ() + look.z * 3.0);
        int ty = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
        if (Math.abs(ty - player.getY()) > 5) {
            ty = player.blockPosition().getY();
        }
        BlockPos doorPos = new BlockPos(tx, ty, tz);
        level.setBlock(doorPos, ModBlocks.VELVET_DOOR.get().defaultBlockState(), 3);
        level.playSound(null, doorPos, SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, 1.2f, 0.7f);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, tx + 0.5, ty + 1.0, tz + 0.5, 45, 0.6, 1.0, 0.6, 0.05);
        level.sendParticles(ParticleTypes.END_ROD, tx + 0.5, ty + 1.2, tz + 0.5, 30, 0.6, 1.0, 0.6, 0.06);
        player.sendSystemMessage(Component.literal("§b§l【影時間 00:00 到来】 §f目の前に§9ベルベットルームの扉§fが現れた！扉を右クリックするとタルタロス（再開階層: §e第" + resumeFloor + "層§f）へ突入します。"));
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        // 1. Defensive reflection of active Persona's End (耐) on protagonist
        if (event.getEntity() instanceof ServerPlayer sp) {
            sp.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                int end = data.getActivePersona().getEnd();
                float reduction = Math.min(0.45f, end * 0.004f);
                event.setAmount(event.getAmount() * (1.0f - reduction));
                data.addTheurgy(6);
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), sp);
            });
        }

        // 2. Offensive reflection of active Persona's Mag (魔) & Luc (運) when protagonist deals damage
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && event.getEntity() != attacker) {
            attacker.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                PersonaInstance active = data.getActivePersona();
                int mag = active.getMag();
                int luc = active.getLuk();

                float dmg = event.getAmount();

                // Mag boosts magic, indirect/projectile, and elemental attacks strongly (+1.2% per Mag), plus minor arcane infusion on melee (+0.35% per Mag)
                boolean isMagicOrRanged = event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO)
                        || event.getSource().isIndirect()
                        || event.getSource().is(DamageTypeTags.IS_EXPLOSION)
                        || event.getSource().is(DamageTypeTags.IS_FIRE)
                        || event.getSource().is(DamageTypeTags.IS_LIGHTNING);

                if (isMagicOrRanged) {
                    dmg *= (1.0f + mag * 0.012f);
                } else {
                    dmg *= (1.0f + mag * 0.0035f);
                }

                // Luc grants Persona Critical Hit chance (up to 44.5% at Luc 99) for 1.35x damage
                float critChance = Math.min(0.50f, luc * 0.0045f);
                if (attacker.getRandom().nextFloat() < critChance) {
                    dmg *= 1.35f;
                    if (event.getEntity().level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.CRIT,
                                event.getEntity().getX(),
                                event.getEntity().getY() + event.getEntity().getBbHeight() * 0.6,
                                event.getEntity().getZ(),
                                14, 0.4, 0.4, 0.4, 0.15);
                    }
                }

                event.setAmount(dmg);
            });
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) return;

        if (event.getEntity() instanceof ShadowEntity shadow) {
            int tier = shadow.getTier();
            int floorBonus = shadow.getTartarusFloor() * 12;
            int baseExp = 90 + (tier * 35) + floorBonus;
            grantPersonaExp(killer, baseExp, "シャドウ討伐");
        } else if (event.getEntity() instanceof GoldenHandEntity hand) {
            int goldExp = hand.getPersonaExpReward();
            grantPersonaExp(killer, goldExp, "§6§l希少種「金色の手」討伐ボーナス！");
        } else if (event.getEntity() instanceof BossShadowEntity boss) {
            int massiveExp = boss.getBossType().personaExpReward;
            grantPersonaExp(killer, massiveExp, "§b§l大型シャドウ討伐報酬 (通常の5倍以上！)");
            if (boss.getBossType() == BossShadowEntity.BossType.NYX_AVATAR) {
                killer.sendSystemMessage(Component.literal("§6§l【祝・タルタロス100層制覇！】 §bニュクス・アバターを打ち倒し、究極のペルソナ『§eオルフェウス改（全ステータス99）§b』の仮面を確定ドロップした！！"));
                if (killer.level() instanceof ServerLevel sl) {
                    sl.playSound(null, boss.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.5f, 1.0f);
                    sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, boss.getX(), boss.getY() + 1.5, boss.getZ(), 90, 1.5, 1.5, 1.5, 0.25);
                }
            }
        }
    }

    private static void grantPersonaExp(ServerPlayer player, int expAmount, String sourceLabel) {
        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            PersonaInstance active = data.getActivePersona();
            int oldLvl = active.getLevel();
            int gained = active.addExp(expAmount);

            for (PersonaInstance p : data.getStock()) {
                if (p != active) {
                    p.addExp((int) (expAmount * 0.35));
                }
            }

            // Re-sync player attributes immediately on EXP/level gain
            PersonaPlayerBuffManager.invalidateCache(player);
            PersonaPlayerBuffManager.syncPlayerAttributes(player);

            if (expAmount >= 1000) {
                player.sendSystemMessage(Component.literal("§e[" + sourceLabel + "§e] ペルソナ経験値 +" + expAmount + " EXP"));
            }
            if (gained > 0) {
                player.sendSystemMessage(Component.literal("§e§l[LEVEL UP!] §b" + active.getSpecies().getJapaneseName()
                        + " §fLv." + oldLvl + " → §eLv." + active.getLevel() + " §7(主人公強化値更新)"));
            }
            ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), player);
        });
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        Entity victim = event.getEntity();

        if (victim instanceof BossShadowEntity boss) {
            event.getDrops().clear();
            if (boss.getBossType() == BossShadowEntity.BossType.NYX_AVATAR) {
                // Guaranteed 100% drop of Orpheus Telos (All Stats 99) ONLY from Nyx Avatar
                ItemStack telosMask = PersonaMaskItem.createForSpecies(PersonaSpecies.ORPHEUS_TELOS, 99);
                ItemEntity dropEntity = new ItemEntity(boss.level(), boss.getX(), boss.getY() + 0.6, boss.getZ(), telosMask);
                dropEntity.setGlowingTag(true);
                dropEntity.setUnlimitedLifetime();
                event.getDrops().add(dropEntity);
            } else {
                event.setCanceled(true);
            }
            return;
        }

        if (victim instanceof GoldenHandEntity) {
            event.getDrops().clear();
            event.setCanceled(true);
            return;
        }

        if (victim instanceof TakayaEntity takaya) {
            event.getDrops().clear();
            addDrop(event, new ItemStack(ModItems.TAKAYA_REVOLVER.get()));
            addDrop(event, new ItemStack(ModItems.REVERSION_ELIXIR.get(), 2));
            if (takaya.getRandom().nextFloat() < 0.15f) {
                addDrop(event, PersonaMaskItem.createForSpecies(PersonaSpecies.HYPNOS, PersonaSpecies.HYPNOS.getBaseLevel()));
            }
            return;
        }

        if (victim instanceof JinEntity jin) {
            event.getDrops().clear();
            addDrop(event, new ItemStack(ModItems.JIN_GRENADE.get(), 6));
            addDrop(event, new ItemStack(ModItems.STREGA_COAT.get()));
            if (jin.getRandom().nextFloat() < 0.15f) {
                addDrop(event, PersonaMaskItem.createForSpecies(PersonaSpecies.MOROS, PersonaSpecies.MOROS.getBaseLevel()));
            }
            return;
        }

        if (victim instanceof ChidoriEntity chidori) {
            event.getDrops().clear();
            addDrop(event, new ItemStack(ModItems.CHIDORI_SKETCHBOOK.get()));
            addDrop(event, new ItemStack(ModItems.REVERSION_ELIXIR.get(), 1));
            if (chidori.getRandom().nextFloat() < 0.15f) {
                addDrop(event, PersonaMaskItem.createForSpecies(PersonaSpecies.MEDEA, PersonaSpecies.MEDEA.getBaseLevel()));
            }
            return;
        }

        if (victim instanceof SeesMemberEntity sees) {
            event.getDrops().clear();
            if (sees.getRandom().nextFloat() < 0.15f) {
                PersonaSpecies p = sees.getRole().persona;
                addDrop(event, PersonaMaskItem.createForSpecies(p, p.getBaseLevel()));
            }
            return;
        }

        if (victim instanceof ShadowEntity shadow) {
            event.getDrops().clear();
            int tier = shadow.getTier();
            RandomSource rand = shadow.getRandom();
            if (rand.nextFloat() < (0.55f + tier * 0.02f)) {
                int minTier = Math.max(1, tier - 1);
                int maxTier = Math.min(13, tier + 1);
                List<PersonaSpecies> pool = PersonaSpecies.getDroppableByTierRange(minTier, maxTier);
                PersonaSpecies chosen = pool.get(rand.nextInt(pool.size()));
                int dropLevel = Math.max(1, chosen.getBaseLevel() + rand.nextInt(4));
                addDrop(event, PersonaMaskItem.createForSpecies(chosen, dropLevel));
            }
        }
    }

    private static void addDrop(LivingDropsEvent event, ItemStack stack) {
        Entity e = event.getEntity();
        event.getDrops().add(new ItemEntity(e.level(), e.getX(), e.getY() + 0.5, e.getZ(), stack));
    }
}
