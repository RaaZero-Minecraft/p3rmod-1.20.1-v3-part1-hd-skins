package com.p3rmod.item;

import com.p3rmod.capability.PlayerPersonaProvider;
import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaPlayerBuffManager;
import com.p3rmod.core.PersonaSkill;
import com.p3rmod.core.PersonaSpecies;
import com.p3rmod.network.ModNetwork;
import com.p3rmod.network.SyncPersonaDataS2CPacket;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.stream.Collectors;

public class PersonaMaskItem extends Item {
    public PersonaMaskItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createForSpecies(PersonaSpecies species, int level) {
        ItemStack stack = new ItemStack(ModItems.PERSONA_MASK.get());
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString("PersonaId", species.getId());
        tag.putInt("PersonaLevel", species == PersonaSpecies.ORPHEUS_TELOS ? 99 : Math.max(1, Math.min(99, level)));
        return stack;
    }

    public static PersonaSpecies getSpecies(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("PersonaId")) {
            return PersonaSpecies.byId(tag.getString("PersonaId"));
        }
        return PersonaSpecies.ORPHEUS;
    }

    public static int getLevel(ItemStack stack) {
        PersonaSpecies s = getSpecies(stack);
        if (s == PersonaSpecies.ORPHEUS_TELOS) return 99;
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("PersonaLevel")) {
            return tag.getInt("PersonaLevel");
        }
        return s.getBaseLevel();
    }

    @Override
    public Component getName(ItemStack stack) {
        PersonaSpecies s = getSpecies(stack);
        if (s == PersonaSpecies.ORPHEUS_TELOS) {
            return Component.literal("§6§l究極の仮面【" + s.getJapaneseName() + "】");
        }
        return Component.literal("§bアルカナの仮面【" + s.getJapaneseName() + "】");
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            PersonaSpecies species = getSpecies(stack);
            int pLevel = getLevel(stack);
            serverPlayer.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
                boolean added = data.addOrFusePersona(new PersonaInstance(species, pLevel));
                PersonaPlayerBuffManager.invalidateCache(serverPlayer);
                PersonaPlayerBuffManager.syncPlayerAttributes(serverPlayer);
                serverPlayer.level().playSound(null, serverPlayer.blockPosition(),
                        SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9f, 1.3f);
                if (added) {
                    serverPlayer.sendSystemMessage(Component.literal("§b[ペルソナ獲得] §f" + species.getJapaneseName()
                            + " §7(アルカナ:" + species.getArcana() + " / Lv." + pLevel + ") をストックに登録しました！"));
                } else {
                    serverPlayer.sendSystemMessage(Component.literal("§e[ペルソナ合体吸収] §f既に所持または上限のため、経験値に変換しました！"));
                }
                ModNetwork.sendToPlayer(new SyncPersonaDataS2CPacket(data.saveNBT()), serverPlayer);
            });
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        PersonaSpecies s = getSpecies(stack);
        int lvl = getLevel(stack);
        PersonaInstance preview = new PersonaInstance(s, lvl);
        tooltip.add(Component.literal("§3アルカナ: §f" + s.getArcana() + " §7| §eランク: ★" + s.getTier()));
        tooltip.add(Component.literal("§7初期レベル: §fLv." + lvl
                + " §7| §e力" + preview.getStr() + " 魔" + preview.getMag() + " 耐" + preview.getEnd() + " 速" + preview.getAgi() + " 運" + preview.getLuk()));
        if (s == PersonaSpecies.ORPHEUS_TELOS) {
            tooltip.add(Component.literal("§6§l★ ニュクス・アバター討伐報酬（全ステータス99・全属性耐性）"));
        } else {
            tooltip.add(Component.literal("§c弱点: " + s.getWeakness().getJapaneseName()
                    + " §7| §a耐性: " + s.getResistance().getJapaneseName()));
        }
        String skillNames = s.getSkillLearnMap().values().stream()
                .map(PersonaSkill::getJapaneseName)
                .collect(Collectors.joining("・"));
        tooltip.add(Component.literal("§b習得スキル: §f" + skillNames));
        tooltip.add(Component.literal("§6テウルギア: §e" + s.getTheurgySkill().getJapaneseName()));
        tooltip.add(Component.literal("§a右クリックで使用してペルソナを習得"));
    }
}
