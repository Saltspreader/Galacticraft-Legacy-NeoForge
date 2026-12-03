/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import micdoodle8.mods.galacticraft.core.world.gen.StructureLayoutPiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class PieceVenus extends StructureLayoutPiece
{

    protected DungeonConfigurationVenus configuration;

    public PieceVenus()
    {
    }

    public PieceVenus(DungeonConfigurationVenus configuration)
    {
        this.configuration = configuration;
    }

    void setPlacementBounds(BoundingBox bounds)
    {
        this.boundingBox = bounds;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag tagCompound)
    {
        this.configuration.writeToNBT(tagCompound);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tagCompound, StructureTemplateManager manager)
    {
        this.configuration = new DungeonConfigurationVenus();
        this.configuration.readFromNBT(tagCompound);
    }

    protected BoundingBox getExtension(Direction direction, int length, int width)
    {
        int blockX, blockZ, sizeX, sizeZ;
        switch (direction)
        {
            case NORTH:
                sizeX = width;
                sizeZ = length;
                blockX = this.boundingBox.minX() + (this.boundingBox.maxX() - this.boundingBox.minX()) / 2 - sizeX / 2;
                blockZ = this.boundingBox.minZ() - sizeZ;
                break;
            case EAST:
                sizeX = length;
                sizeZ = width;
                blockX = this.boundingBox.maxX();
                blockZ = this.boundingBox.minZ() + (this.boundingBox.maxZ() - this.boundingBox.minZ()) / 2 - sizeZ / 2;
                break;
            case SOUTH:
                sizeX = width;
                sizeZ = length;
                blockX = this.boundingBox.minX() + (this.boundingBox.maxX() - this.boundingBox.minX()) / 2 - sizeX / 2;
                blockZ = this.boundingBox.maxZ();
                break;
            case WEST:
            default:
                sizeX = length;
                sizeZ = width;
                blockX = this.boundingBox.minX() - sizeX;
                blockZ = this.boundingBox.minZ() + (this.boundingBox.maxZ() - this.boundingBox.minZ()) / 2 - sizeZ / 2;
                break;
        }
        return new BoundingBox(blockX, this.configuration.getYPosition(), blockZ, blockX + sizeX, this.configuration.getYPosition() + this.configuration.getHallwayHeight(), blockZ + sizeZ);
    }

    public PieceVenus getNextPiece(DungeonStartVenus startPiece, Random rand)
    {
        return null;
    }
}
