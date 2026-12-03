/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import micdoodle8.mods.galacticraft.core.world.gen.dungeon.DungeonConfiguration;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

public class DungeonConfigurationVenus extends DungeonConfiguration
{

    private BlockState brickBlockFloor;

    public DungeonConfigurationVenus()
    {
    }

    public DungeonConfigurationVenus(BlockState brickBlock, BlockState brickBlockFloor, int yPosition, int hallwayLengthMin, int hallwayLengthMax, int hallwayHeight, int roomHeight, Class<?> bossRoom, Class<?> treasureRoom)
    {
        super(brickBlock, yPosition, hallwayLengthMin, hallwayLengthMax, hallwayHeight, roomHeight, bossRoom, treasureRoom);
        this.brickBlockFloor = brickBlockFloor;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tagCompound)
    {
        tagCompound.store("brickFloorState", BlockState.CODEC, this.brickBlockFloor);

        return super.writeToNBT(tagCompound);
    }

    @Override
    public void readFromNBT(CompoundTag tagCompound)
    {
        try
        {
            this.brickBlockFloor = readBrickState(tagCompound, "brickFloorState");
        } catch (Exception e)
        {
            System.err.println("Failed to read dungeon configuration from NBT");
            e.printStackTrace();
        }

        super.readFromNBT(tagCompound);
    }

    public BlockState getBrickBlockFloor()
    {
        return brickBlockFloor;
    }
}
