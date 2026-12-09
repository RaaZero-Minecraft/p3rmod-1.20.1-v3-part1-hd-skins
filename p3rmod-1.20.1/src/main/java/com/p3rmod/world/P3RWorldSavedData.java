package com.p3rmod.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

import java.util.HashSet;
import java.util.Set;

public class P3RWorldSavedData extends net.minecraft.world.level.saveddata.SavedData {
    private boolean nyxAvatarDefeated;
    private final Set<Integer> defeatedBossFloors = new HashSet<>();

    public static P3RWorldSavedData load(CompoundTag tag) {
        P3RWorldSavedData data = new P3RWorldSavedData();
        data.nyxAvatarDefeated = tag.getBoolean("nyxAvatarDefeated");
        int[] floors = tag.getIntArray("defeatedBossFloors");
        for (int floor : floors) data.defeatedBossFloors.add(floor);
        return data;
    }

    public static P3RWorldSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(P3RWorldSavedData::load,
                P3RWorldSavedData::new, "p3r_world");
    }

    public boolean isNyxAvatarDefeated() { return nyxAvatarDefeated; }

    public void sealDarkHour() {
        nyxAvatarDefeated = true;
        setDirty();
    }

    public boolean isBossFloorDefeated(int floor) {
        return defeatedBossFloors.contains(floor);
    }

    public void markBossFloorDefeated(int floor) {
        defeatedBossFloors.add(floor);
        setDirty();
    }

    public void resetForTesting() {
        nyxAvatarDefeated = false;
        defeatedBossFloors.clear();
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("nyxAvatarDefeated", nyxAvatarDefeated);
        int[] floors = defeatedBossFloors.stream().mapToInt(Integer::intValue).sorted().toArray();
        tag.putIntArray("defeatedBossFloors", floors);
        return tag;
    }
}
