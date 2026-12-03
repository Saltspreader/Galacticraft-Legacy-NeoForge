/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import micdoodle8.mods.galacticraft.core.world.gen.StructureLayoutPiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class Piece extends StructureLayoutPiece
{

    protected BaseConfiguration configuration;

    public Piece()
    {
    }

    public Piece(BaseConfiguration configuration)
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
        if (this.configuration == null)
        {
            this.configuration = new BaseConfiguration();
            this.configuration.readFromNBT(tagCompound);
        }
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
        return new BoundingBox(blockX, 1, blockZ, blockX + sizeX, 512, blockZ + sizeZ);
    }
}
