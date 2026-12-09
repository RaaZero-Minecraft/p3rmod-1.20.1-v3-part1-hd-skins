package com.p3rmod.core;

import com.p3rmod.capability.PlayerPersonaProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Synchronizes the currently selected Persona's 5 stats (Str, Mag, End, Agi, Luc)
 * directly onto the Minecraft protagonist (ServerPlayer) as AttributeModifiers & combat bonuses:
 * - Str (力): Attack Damage (+0.25 per point -> up to +24.75) & Attack Knockback
 * - Mag (魔): Magic/Skill Damage Multiplier (+1.2% per point -> up to +118.8%) & Max SP bonus
 * - End (耐): Max Health (+0.40 HP per point, rounded to full hearts -> up to +40 HP / +20 hearts),
 *             Armor (+0.16/pt), Armor Toughness (+0.08/pt), Knockback Resistance (+0.8%/pt), Damage Reduction
 * - Agi (速): Movement Speed (+0.55%/pt -> up to +54.45%) & Attack Speed (+0.65%/pt -> up to +64.35%)
 * - Luc (運): Luck (+0.10/pt -> up to +9.9 Luck) & Critical Hit Chance (up to +44.5% for 1.35x crit damage)
 */
public class PersonaPlayerBuffManager {

    private static final UUID STR_DAMAGE_UUID = uuid("p3rmod_persona_str_damage");
    private static final UUID STR_KNOCKBACK_UUID = uuid("p3rmod_persona_str_knockback");
    private static final UUID END_HEALTH_UUID = uuid("p3rmod_persona_end_health");
    private static final UUID END_ARMOR_UUID = uuid("p3rmod_persona_end_armor");
    private static final UUID END_TOUGHNESS_UUID = uuid("p3rmod_persona_end_toughness");
    private static final UUID END_KB_RES_UUID = uuid("p3rmod_persona_end_kb_res");
    private static final UUID AGI_SPEED_UUID = uuid("p3rmod_persona_agi_speed");
    private static final UUID AGI_ATK_SPEED_UUID = uuid("p3rmod_persona_agi_atk_speed");
    private static final UUID LUC_LUCK_UUID = uuid("p3rmod_persona_luc_luck");

    private static final Map<UUID, Long> LAST_APPLIED_SIGNATURE = new ConcurrentHashMap<>();

    private static UUID uuid(String name) {
        return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
    }

    public static void invalidateCache(ServerPlayer player) {
        if (player != null) {
            LAST_APPLIED_SIGNATURE.remove(player.getUUID());
        }
    }

    public static void syncPlayerAttributes(ServerPlayer player) {
        if (player == null || !player.isAlive()) return;

        player.getCapability(PlayerPersonaProvider.PLAYER_PERSONA).ifPresent(data -> {
            PersonaInstance active = data.getActivePersona();
            int str = active.getStr();
            int mag = active.getMag();
            int end = active.getEnd();
            int agi = active.getAgi();
            int luc = active.getLuk();
            int lvl = active.getLevel();

            // Update Max SP scaled by both Level and Mag
            int targetMaxSp = 100 + (lvl * 3) + (mag * 2);
            if (data.getMaxSp() != targetMaxSp) {
                boolean wasFull = data.getCurrentSp() >= data.getMaxSp();
                data.setMaxSp(targetMaxSp);
                if (wasFull) {
                    data.setCurrentSp(targetMaxSp);
                }
            }

            long signature = ((long) active.getSpecies().ordinal() << 48)
                    ^ ((long) lvl << 40)
                    ^ ((long) str << 32)
                    ^ ((long) mag << 24)
                    ^ ((long) end << 16)
                    ^ ((long) agi << 8)
                    ^ (long) luc;

            Long prevSig = LAST_APPLIED_SIGNATURE.get(player.getUUID());
            AttributeInstance maxHpAttr = player.getAttribute(Attributes.MAX_HEALTH);
            if (prevSig != null && prevSig == signature && maxHpAttr != null && maxHpAttr.getModifier(END_HEALTH_UUID) != null) {
                return;
            }
            LAST_APPLIED_SIGNATURE.put(player.getUUID(), signature);

            float oldMaxHealth = player.getMaxHealth();

            // Str -> Attack Damage & Knockback
            applyModifier(player, Attributes.ATTACK_DAMAGE, STR_DAMAGE_UUID,
                    "P3R Persona Str Damage", str * 0.25D, AttributeModifier.Operation.ADDITION);
            applyModifier(player, Attributes.ATTACK_KNOCKBACK, STR_KNOCKBACK_UUID,
                    "P3R Persona Str Knockback", str * 0.015D, AttributeModifier.Operation.ADDITION);

            // End -> Max Health (even integer HP so hearts align cleanly, up to +40 HP at End 99), Armor, Toughness, Knockback Resistance
            double bonusHp = Math.floor((end * 0.40D) / 2.0D) * 2.0D;
            if (end >= 99) bonusHp = 40.0D;
            applyModifier(player, Attributes.MAX_HEALTH, END_HEALTH_UUID,
                    "P3R Persona End Health", bonusHp, AttributeModifier.Operation.ADDITION);
            applyModifier(player, Attributes.ARMOR, END_ARMOR_UUID,
                    "P3R Persona End Armor", end * 0.16D, AttributeModifier.Operation.ADDITION);
            applyModifier(player, Attributes.ARMOR_TOUGHNESS, END_TOUGHNESS_UUID,
                    "P3R Persona End Toughness", end * 0.08D, AttributeModifier.Operation.ADDITION);
            applyModifier(player, Attributes.KNOCKBACK_RESISTANCE, END_KB_RES_UUID,
                    "P3R Persona End KB Resist", Math.min(0.80D, end * 0.008D), AttributeModifier.Operation.ADDITION);

            // Agi -> Movement Speed & Attack Speed
            applyModifier(player, Attributes.MOVEMENT_SPEED, AGI_SPEED_UUID,
                    "P3R Persona Agi Speed", agi * 0.0055D, AttributeModifier.Operation.MULTIPLY_BASE);
            applyModifier(player, Attributes.ATTACK_SPEED, AGI_ATK_SPEED_UUID,
                    "P3R Persona Agi Attack Speed", agi * 0.0065D, AttributeModifier.Operation.MULTIPLY_BASE);

            // Luc -> Luck
            applyModifier(player, Attributes.LUCK, LUC_LUCK_UUID,
                    "P3R Persona Luc Luck", luc * 0.10D, AttributeModifier.Operation.ADDITION);

            float newMaxHealth = player.getMaxHealth();
            if (newMaxHealth > oldMaxHealth) {
                player.heal(newMaxHealth - oldMaxHealth);
            } else if (player.getHealth() > newMaxHealth) {
                player.setHealth(newMaxHealth);
            }
        });
    }

    private static void applyModifier(ServerPlayer player, Attribute attribute, UUID uuid,
                                      String name, double amount, AttributeModifier.Operation op) {
        AttributeInstance inst = player.getAttribute(attribute);
        if (inst == null) return;
        inst.removeModifier(uuid);
        if (amount != 0.0D) {
            inst.addTransientModifier(new AttributeModifier(uuid, name, amount, op));
        }
    }
}
