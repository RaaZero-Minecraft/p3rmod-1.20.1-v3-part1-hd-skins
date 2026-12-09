package com.p3rmod.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerPersonaProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static final Capability<PlayerPersonaData> PLAYER_PERSONA =
            CapabilityManager.get(new CapabilityToken<>() {});

    private PlayerPersonaData data = null;
    private final LazyOptional<PlayerPersonaData> optional = LazyOptional.of(this::createData);

    private PlayerPersonaData createData() {
        if (this.data == null) {
            this.data = new PlayerPersonaData();
        }
        return this.data;
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == PLAYER_PERSONA) {
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return createData().saveNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        createData().loadNBT(nbt);
    }
}
