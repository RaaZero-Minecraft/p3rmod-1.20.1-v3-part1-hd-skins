package com.p3rmod.capability;

import com.p3rmod.core.PersonaInstance;
import com.p3rmod.core.PersonaSkill;
import com.p3rmod.core.PersonaSpecies;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.List;

public class PlayerPersonaData {
    public static final int MAX_STOCK = 12;

    private final List<PersonaInstance> stock = new ArrayList<>();
    private int activeIndex = 0;
    private boolean summoned = false;
    private int currentSp = 100;
    private int maxSp = 100;
    private int theurgyGauge = 0;
    private int selectedSkillIndex = 0;
    private int cooldownTicks = 0;
    private int oneMoreTicks = 0;
    private int activePersonaEntityId = -1;

    // Tartarus Progression & Return Coordinates
    private int currentTartarusFloor = 1;
    private int savedTartarusFloor = 1;
    private String returnDimension = "minecraft:overworld";
    private double returnX = 0.5;
    private double returnY = 70.0;
    private double returnZ = 0.5;
    private long lastMidnightDoorDay = -1L;

    public PlayerPersonaData() {
        stock.add(new PersonaInstance(PersonaSpecies.ORPHEUS, 1));
    }

    public List<PersonaInstance> getStock() {
        if (stock.isEmpty()) {
            stock.add(new PersonaInstance(PersonaSpecies.ORPHEUS, 1));
        }
        return stock;
    }

    public PersonaInstance getActivePersona() {
        List<PersonaInstance> list = getStock();
        if (activeIndex < 0 || activeIndex >= list.size()) {
            activeIndex = 0;
        }
        return list.get(activeIndex);
    }

    public int getActiveIndex() { return activeIndex; }
    public void setActiveIndex(int idx) {
        if (!getStock().isEmpty()) {
            this.activeIndex = Math.floorMod(idx, getStock().size());
            this.selectedSkillIndex = 0;
        }
    }

    public void cyclePersona() {
        setActiveIndex(activeIndex + 1);
    }

    public boolean addOrFusePersona(PersonaInstance incoming) {
        List<PersonaInstance> list = getStock();
        for (PersonaInstance existing : list) {
            if (existing.getSpecies() == incoming.getSpecies()) {
                existing.addExp(200 + incoming.getLevel() * 40);
                return false;
            }
        }
        if (list.size() < MAX_STOCK) {
            list.add(incoming);
            return true;
        } else {
            getActivePersona().addExp(300 + incoming.getLevel() * 50);
            return false;
        }
    }

    public PersonaSkill getSelectedSkill() {
        List<PersonaSkill> skills = getActivePersona().getSkills();
        if (selectedSkillIndex < 0 || selectedSkillIndex >= skills.size()) {
            selectedSkillIndex = 0;
        }
        return skills.get(selectedSkillIndex);
    }

    public void cycleSkill() {
        List<PersonaSkill> skills = getActivePersona().getSkills();
        if (!skills.isEmpty()) {
            selectedSkillIndex = (selectedSkillIndex + 1) % skills.size();
        }
    }

    public boolean isSummoned() { return summoned; }
    public void setSummoned(boolean summoned) { this.summoned = summoned; }

    public int getCurrentSp() { return currentSp; }
    public void setCurrentSp(int currentSp) { this.currentSp = Math.max(0, Math.min(maxSp, currentSp)); }

    public int getMaxSp() { return maxSp; }
    public void setMaxSp(int maxSp) { this.maxSp = Math.max(20, maxSp); }

    public int getTheurgyGauge() { return theurgyGauge; }
    public void setTheurgyGauge(int val) { this.theurgyGauge = Math.max(0, Math.min(100, val)); }
    public void addTheurgy(int delta) { setTheurgyGauge(this.theurgyGauge + delta); }

    public int getSelectedSkillIndex() { return selectedSkillIndex; }
    public int getCooldownTicks() { return cooldownTicks; }
    public void setCooldownTicks(int ticks) { this.cooldownTicks = Math.max(0, ticks); }

    public int getOneMoreTicks() { return oneMoreTicks; }
    public void setOneMoreTicks(int ticks) { this.oneMoreTicks = Math.max(0, ticks); }

    public int getActivePersonaEntityId() { return activePersonaEntityId; }
    public void setActivePersonaEntityId(int id) { this.activePersonaEntityId = id; }

    public int getCurrentTartarusFloor() { return currentTartarusFloor; }
    public void setCurrentTartarusFloor(int floor) { this.currentTartarusFloor = Math.max(1, Math.min(100, floor)); }

    public int getSavedTartarusFloor() { return savedTartarusFloor; }
    public void setSavedTartarusFloor(int floor) { this.savedTartarusFloor = Math.max(1, Math.min(100, floor)); }

    public String getReturnDimension() { return returnDimension; }
    public double getReturnX() { return returnX; }
    public double getReturnY() { return returnY; }
    public double getReturnZ() { return returnZ; }

    public void setReturnLocation(String dim, double x, double y, double z) {
        this.returnDimension = dim;
        this.returnX = x;
        this.returnY = y;
        this.returnZ = z;
    }

    public long getLastMidnightDoorDay() { return lastMidnightDoorDay; }
    public void setLastMidnightDoorDay(long day) { this.lastMidnightDoorDay = day; }

    public void copyFrom(PlayerPersonaData source) {
        this.stock.clear();
        for (PersonaInstance p : source.getStock()) {
            this.stock.add(PersonaInstance.load(p.save()));
        }
        this.activeIndex = source.activeIndex;
        this.summoned = false;
        this.currentSp = source.currentSp;
        this.maxSp = source.maxSp;
        this.theurgyGauge = source.theurgyGauge;
        this.selectedSkillIndex = source.selectedSkillIndex;
        this.currentTartarusFloor = source.currentTartarusFloor;
        this.savedTartarusFloor = source.savedTartarusFloor;
        this.returnDimension = source.returnDimension;
        this.returnX = source.returnX;
        this.returnY = source.returnY;
        this.returnZ = source.returnZ;
        this.lastMidnightDoorDay = source.lastMidnightDoorDay;
    }

    public CompoundTag saveNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (PersonaInstance p : getStock()) {
            list.add(p.save());
        }
        tag.put("stock", list);
        tag.putInt("activeIndex", activeIndex);
        tag.putBoolean("summoned", summoned);
        tag.putInt("currentSp", currentSp);
        tag.putInt("maxSp", maxSp);
        tag.putInt("theurgyGauge", theurgyGauge);
        tag.putInt("selectedSkillIndex", selectedSkillIndex);

        tag.putInt("currentTartarusFloor", currentTartarusFloor);
        tag.putInt("savedTartarusFloor", savedTartarusFloor);
        tag.putString("returnDimension", returnDimension);
        tag.putDouble("returnX", returnX);
        tag.putDouble("returnY", returnY);
        tag.putDouble("returnZ", returnZ);
        tag.putLong("lastMidnightDoorDay", lastMidnightDoorDay);
        return tag;
    }

    public void loadNBT(CompoundTag tag) {
        stock.clear();
        if (tag.contains("stock", Tag.TAG_LIST)) {
            ListTag list = tag.getList("stock", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                stock.add(PersonaInstance.load(list.getCompound(i)));
            }
        }
        if (stock.isEmpty()) {
            stock.add(new PersonaInstance(PersonaSpecies.ORPHEUS, 1));
        }
        activeIndex = tag.getInt("activeIndex");
        summoned = tag.getBoolean("summoned");
        maxSp = tag.contains("maxSp") ? tag.getInt("maxSp") : 100;
        currentSp = tag.contains("currentSp") ? tag.getInt("currentSp") : maxSp;
        theurgyGauge = tag.getInt("theurgyGauge");
        selectedSkillIndex = tag.getInt("selectedSkillIndex");

        currentTartarusFloor = tag.contains("currentTartarusFloor") ? Math.max(1, Math.min(100, tag.getInt("currentTartarusFloor"))) : 1;
        savedTartarusFloor = tag.contains("savedTartarusFloor") ? Math.max(1, Math.min(100, tag.getInt("savedTartarusFloor"))) : 1;
        returnDimension = tag.contains("returnDimension") ? tag.getString("returnDimension") : "minecraft:overworld";
        returnX = tag.contains("returnX") ? tag.getDouble("returnX") : 0.5;
        returnY = tag.contains("returnY") ? tag.getDouble("returnY") : 70.0;
        returnZ = tag.contains("returnZ") ? tag.getDouble("returnZ") : 0.5;
        lastMidnightDoorDay = tag.contains("lastMidnightDoorDay") ? tag.getLong("lastMidnightDoorDay") : -1L;
    }
}
