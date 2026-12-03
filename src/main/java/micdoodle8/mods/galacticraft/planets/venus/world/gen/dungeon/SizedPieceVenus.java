/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class SizedPieceVenus extends DirectionalPieceVenus
{

    protected int sizeX;
    protected int sizeY;
    protected int sizeZ;

    public SizedPieceVenus()
    {
    }

    public SizedPieceVenus(DungeonConfigurationVenus configuration, int sizeX, int sizeY, int sizeZ, Direction direction)
    {
        super(configuration, direction);
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag tagCompound)
    {
        super.writeStructureToNBT(tagCompound);

        tagCompound.putInt("sizeX", this.sizeX);
        tagCompound.putInt("sizeY", this.sizeY);
        tagCompound.putInt("sizeZ", this.sizeZ);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tagCompound, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(tagCompound, manager);

        this.sizeX = tagCompound.getIntOr("sizeX", 0);
        this.sizeY = tagCompound.getIntOr("sizeY", 0);
        this.sizeZ = tagCompound.getIntOr("sizeZ", 0);
    }

    public int getSizeX()
    {
        return sizeX;
    }

    public int getSizeY()
    {
        return sizeY;
    }

    public int getSizeZ()
    {
        return sizeZ;
    }
}
