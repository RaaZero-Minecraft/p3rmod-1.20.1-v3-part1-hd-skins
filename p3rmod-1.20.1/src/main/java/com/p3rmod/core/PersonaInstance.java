package com.p3rmod.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PersonaInstance {
    private final PersonaSpecies species;
    private int level;
    private int exp;
    private int str;
    private int mag;
    private int end;
    private int agi;
    private int luk;
    private final List<PersonaSkill> skills = new ArrayList<>();

    public PersonaInstance(PersonaSpecies species) {
        this(species, species.getBaseLevel());
    }

    public PersonaInstance(PersonaSpecies species, int startLevel) {
        this.species = species;
        if (species == PersonaSpecies.ORPHEUS_TELOS) {
            this.level = 99;
            this.exp = 0;
            this.str = 99;
            this.mag = 99;
            this.end = 99;
            this.agi = 99;
            this.luk = 99;
        } else {
            this.level = Math.max(1, Math.min(99, startLevel));
            this.exp = 0;
            int extraLevels = Math.max(0, this.level - species.getBaseLevel());
            this.str = Math.min(99, species.getBaseStr() + extraLevels);
            this.mag = Math.min(99, species.getBaseMag() + extraLevels);
            this.end = Math.min(99, species.getBaseEnd() + extraLevels);
            this.agi = Math.min(99, species.getBaseAgi() + extraLevels);
            this.luk = Math.min(99, species.getBaseLuk() + extraLevels);
        }
        recalculateSkills();
    }

    private void recalculateSkills() {
        List<Integer> sortedLevels = new ArrayList<>(species.getSkillLearnMap().keySet());
        sortedLevels.sort(Integer::compareTo);
        for (Integer reqLvl : sortedLevels) {
            PersonaSkill sk = species.getSkillLearnMap().get(reqLvl);
            if (this.level >= reqLvl && !skills.contains(sk)) {
                if (skills.size() >= 8) {
                    skills.remove(0);
                }
                skills.add(sk);
            }
        }
        if (skills.isEmpty()) {
            skills.add(PersonaSkill.AGI);
        }
    }

    public int getExpForNextLevel() {
        return 80 + (level * level * 12);
    }

    /**
     * Adds EXP and returns the number of levels gained.
     */
    public int addExp(int amount) {
        if (species == PersonaSpecies.ORPHEUS_TELOS) {
            this.level = 99;
            this.exp = 0;
            this.str = 99;
            this.mag = 99;
            this.end = 99;
            this.agi = 99;
            this.luk = 99;
            return 0;
        }
        if (level >= 99 || amount <= 0) return 0;
        int levelsGained = 0;
        this.exp += amount;
        while (this.level < 99 && this.exp >= getExpForNextLevel()) {
            this.exp -= getExpForNextLevel();
            this.level++;
            levelsGained++;
            this.str = Math.min(99, this.str + 1 + (species.getBaseStr() > species.getBaseMag() ? 1 : 0));
            this.mag = Math.min(99, this.mag + 1 + (species.getBaseMag() >= species.getBaseStr() ? 1 : 0));
            this.end = Math.min(99, this.end + 1);
            this.agi = Math.min(99, this.agi + 1);
            this.luk = Math.min(99, this.luk + 1);
            recalculateSkills();
        }
        if (this.level >= 99) {
            this.exp = 0;
        }
        return levelsGained;
    }

    public PersonaSpecies getSpecies() { return species; }
    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getStr() { return str; }
    public int getMag() { return mag; }
    public int getEnd() { return end; }
    public int getAgi() { return agi; }
    public int getLuk() { return luk; }
    public List<PersonaSkill> getSkills() { return skills; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("species", species.getId());
        tag.putInt("level", level);
        tag.putInt("exp", exp);
        tag.putInt("str", str);
        tag.putInt("mag", mag);
        tag.putInt("end", end);
        tag.putInt("agi", agi);
        tag.putInt("luk", luk);
        ListTag skillList = new ListTag();
        for (PersonaSkill skill : skills) {
            skillList.add(StringTag.valueOf(skill.getId()));
        }
        tag.put("skills", skillList);
        return tag;
    }

    public static PersonaInstance load(CompoundTag tag) {
        PersonaSpecies species = PersonaSpecies.byId(tag.getString("species"));
        PersonaInstance inst = new PersonaInstance(species, tag.getInt("level"));
        if (species == PersonaSpecies.ORPHEUS_TELOS) {
            inst.level = 99;
            inst.exp = 0;
            inst.str = 99;
            inst.mag = 99;
            inst.end = 99;
            inst.agi = 99;
            inst.luk = 99;
        } else {
            inst.exp = tag.getInt("exp");
            if (tag.contains("str")) inst.str = Math.max(1, Math.min(99, tag.getInt("str")));
            if (tag.contains("mag")) inst.mag = Math.max(1, Math.min(99, tag.getInt("mag")));
            if (tag.contains("end")) inst.end = Math.max(1, Math.min(99, tag.getInt("end")));
            if (tag.contains("agi")) inst.agi = Math.max(1, Math.min(99, tag.getInt("agi")));
            if (tag.contains("luk")) inst.luk = Math.max(1, Math.min(99, tag.getInt("luk")));
        }
        if (tag.contains("skills", Tag.TAG_LIST)) {
            ListTag list = tag.getList("skills", Tag.TAG_STRING);
            if (!list.isEmpty()) {
                inst.skills.clear();
                for (int i = 0; i < list.size(); i++) {
                    inst.skills.add(PersonaSkill.byId(list.getString(i)));
                }
            }
        }
        return inst;
    }
}
