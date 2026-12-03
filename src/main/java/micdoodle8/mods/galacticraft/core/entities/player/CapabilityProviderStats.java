/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import java.lang.ref.WeakReference;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class CapabilityProviderStats implements ICapabilitySerializable<CompoundTag>
{
    private final GCPlayerStats stats = new StatsCapability();
    private LazyOptional<GCPlayerStats> capability = LazyOptional.of(() -> this.stats);

    public CapabilityProviderStats(ServerPlayer owner)
    {
        this.stats.setPlayer(new WeakReference<>(owner));
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> requested, Direction side)
    {
        if (requested != GCCapabilities.GC_STATS_CAPABILITY)
        {
            return LazyOptional.empty();
        }
        // Forge revives the same player and provider after a dimension change.
        if (!this.capability.isPresent())
        {
            this.capability = LazyOptional.of(() -> this.stats);
        }
        return this.capability.cast();
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider registries)
    {
        CompoundTag data = new CompoundTag();
        this.stats.saveNBTData(registries, data);
        return data;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag data)
    {
        this.stats.loadNBTData(registries, data);
    }

    public void invalidate()
    {
        this.capability.invalidate();
    }
}
