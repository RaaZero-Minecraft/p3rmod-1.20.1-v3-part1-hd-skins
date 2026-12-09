package com.p3rmod.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class P3RWorldSavedData extends SavedData {
    private boolean nyxAvatarDefeated;

    public static P3RWorldSavedData load(CompoundTag tag) {
        P3RWorldSavedData data = new P3RWorldSavedData();
        data.nyxAvatarDefeated = tag.getBoolean("nyxAvatarDefeated");
        return data;
    }

    public static P3RWorldSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(P3RWorldSavedData::load,
                P3RWorldSavedData::new, "p3r_world");
    }

    public boolean isNyxAvatarDefeated() { return nyxAvatarDefeated; }

    public void sealDarkHour() {
        if (!nyxAvatarDefeated) {
            nyxAvatarDefeated = true;
            setDirty();
        }
    }

    public void resetForTesting() {
        nyxAvatarDefeated = false;
        setDirty();
    }

    public boolean isDarkHourAllowed(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        P3RWorldSavedData data = get(overworld);
        return !data.isNyxAvatarDefeated();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("nyxAvatarDefeated", nyxAvatarDefeated);
        return tag;
    }
}
