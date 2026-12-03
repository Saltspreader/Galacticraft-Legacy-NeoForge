/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.dungeon;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

public class DungeonConfiguration
{

    private BlockState brickBlock;
    private int yPosition;
    private int hallwayLengthMin;
    private int hallwayLengthMax;
    private int hallwayHeight;
    private int roomHeight;
    private Class<?> bossRoom;
    private Class<?> treasureRoom;

    public DungeonConfiguration()
    {
    }

    public DungeonConfiguration(BlockState brickBlock, int yPosition, int hallwayLengthMin, int hallwayLengthMax, int hallwayHeight, int roomHeight, Class<?> bossRoom, Class<?> treasureRoom)
    {
        this.brickBlock = brickBlock;
        this.yPosition = yPosition;
        this.hallwayLengthMin = hallwayLengthMin;
        this.hallwayLengthMax = hallwayLengthMax;
        this.hallwayHeight = hallwayHeight;
        this.roomHeight = roomHeight;
        this.bossRoom = bossRoom;
        this.treasureRoom = treasureRoom;
    }

    public CompoundTag writeToNBT(CompoundTag tagCompound)
    {
        tagCompound.store("brickState", BlockState.CODEC, this.brickBlock);
        tagCompound.putInt("yPosition", this.yPosition);
        tagCompound.putInt("hallwayLengthMin", this.hallwayLengthMin);
        tagCompound.putInt("hallwayLengthMax", this.hallwayLengthMax);
        tagCompound.putInt("hallwayHeight", this.hallwayHeight);
        tagCompound.putInt("roomHeight", this.roomHeight);
        tagCompound.putString("bossRoom", this.bossRoom.getName());
        tagCompound.putString("treasureRoom", this.treasureRoom.getName());
        return tagCompound;
    }

    public void readFromNBT(CompoundTag tagCompound)
    {
        try
        {
            this.brickBlock = readBrickState(tagCompound, "brickState");
            this.yPosition = tagCompound.getIntOr("yPosition", 0);
            this.hallwayLengthMin = tagCompound.getIntOr("hallwayLengthMin", 0);
            this.hallwayLengthMax = tagCompound.getIntOr("hallwayLengthMax", 0);
            this.hallwayHeight = tagCompound.getIntOr("hallwayHeight", 0);
            this.roomHeight = tagCompound.getIntOr("roomHeight", 0);
            this.bossRoom = Class.forName(tagCompound.getStringOr("bossRoom", ""));
            this.treasureRoom = Class.forName(tagCompound.getStringOr("treasureRoom", ""));
        } catch (Exception e)
        {
            System.err.println("Failed to read dungeon configuration from NBT");
            e.printStackTrace();
        }
    }

    protected static BlockState readBrickState(CompoundTag tag, String key)
    {
        return tag.read(key, BlockState.CODEC).orElseGet(() -> tag.getString("brickBlock")
            .map(Identifier::tryParse)
            .flatMap(BuiltInRegistries.BLOCK::getOptional)
            .map(block -> LegacyBlockMetadata.stateFor(block, tag.getIntOr("brickBlockMeta", 0)))
            .orElseGet(Blocks.STONE::defaultBlockState));
    }

    public BlockState getBrickBlock()
    {
        return brickBlock;
    }

    public int getYPosition()
    {
        return yPosition;
    }

    public int getHallwayLengthMin()
    {
        return hallwayLengthMin;
    }

    public int getHallwayLengthMax()
    {
        return hallwayLengthMax;
    }

    public int getHallwayHeight()
    {
        return hallwayHeight;
    }

    public int getRoomHeight()
    {
        return roomHeight;
    }

    public Class<?> getBossRoom()
    {
        return bossRoom;
    }

    public Class<?> getTreasureRoom()
    {
        return treasureRoom;
    }
}
