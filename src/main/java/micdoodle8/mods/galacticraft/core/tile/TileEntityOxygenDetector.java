/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenDetector;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TileEntityOxygenDetector extends BlockEntity
{
    private final AABB oxygenSearch;
    private int ticksUntilCheck = 1;

    public TileEntityOxygenDetector(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.OXYGEN_DETECTOR.get(), pos, state);
        this.oxygenSearch = new AABB(pos).inflate(0.6D);
    }

    public void tick(Level level, BlockPos pos, BlockState state)
    {
        if (--this.ticksUntilCheck > 0)
        {
            return;
        }
        this.ticksUntilCheck = 50;

        CelestialBody body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(level));
        boolean ambientOxygen = level.dimension().equals(Level.OVERWORLD) || body == null || body.atmosphere.isBreathable();
        boolean active = ambientOxygen ? hasExposedFace(level, pos)
            : OxygenUtil.isAABBInBreathableAirBlock(level, this.oxygenSearch, false);
        if (state.getValue(BlockOxygenDetector.ACTIVE) != active)
        {
            level.setBlock(pos, state.setValue(BlockOxygenDetector.ACTIVE, active), Block.UPDATE_ALL);
        }
    }

    private static boolean hasExposedFace(Level level, BlockPos pos)
    {
        for (Direction direction : Direction.values())
        {
            BlockPos neighbor = pos.relative(direction);
            if (level.hasChunkAt(neighbor)
                && !IBlockFaceSupport.isSturdy(level.getBlockState(neighbor), level, neighbor, direction.getOpposite()))
            {
                return true;
            }
        }
        return false;
    }
}
