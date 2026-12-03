/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base;

import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class SizedPiece extends Piece
{

    protected Direction direction;
    protected int sizeX;
    protected int sizeY;
    protected int sizeZ;

    public SizedPiece()
    {
    }

    public SizedPiece(BaseConfiguration configuration, int sizeX, int sizeY, int sizeZ, Direction direction)
    {
        super(configuration);
        this.direction = direction;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
    }

    public Direction getDirection()
    {
        return direction;
    }

    public void setDirection(Direction direction)
    {
        this.direction = direction;
    }

    @Override
    protected void writeStructureToNBT(CompoundTag tagCompound)
    {
        super.writeStructureToNBT(tagCompound);

        tagCompound.putInt("dir", this.direction.ordinal());
        tagCompound.putInt("sX", this.sizeX);
        tagCompound.putInt("sY", this.sizeY);
        tagCompound.putInt("sZ", this.sizeZ);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tagCompound, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(tagCompound, manager);

        this.sizeX = tagCompound.getIntOr("sX", 0);
        this.sizeY = tagCompound.getIntOr("sY", 0);
        this.sizeZ = tagCompound.getIntOr("sZ", 0);

        if (tagCompound.contains("dir"))
        {
            this.direction = Direction.from3DDataValue(tagCompound.getIntOr("dir", 0));
        } else
        {
            this.direction = Direction.NORTH;
        }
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

    @Override
    protected int getXWithOffset(int x, int z)
    {
        if (this.getCoordBaseMode() == null)
        {
            return x;
        } else
        {
            switch (this.getCoordBaseMode())
            {
                case NORTH:
                    return this.boundingBox.minX() + x;
                case SOUTH:
                    return this.boundingBox.maxX() - x;
                case WEST:
                    return this.boundingBox.maxX() - z;
                case EAST:
                    return this.boundingBox.minX() + z;
                default:
                    return x;
            }
        }
    }

    @Override
    protected int getZWithOffset(int x, int z)
    {
        if (this.getCoordBaseMode() == null)
        {
            return z;
        } else
        {
            switch (this.getCoordBaseMode())
            {
                case NORTH:
                    return this.boundingBox.minZ() + z;
                case SOUTH:
                    return this.boundingBox.maxZ() - z;
                case WEST:
                    return this.boundingBox.minZ() + x;
                case EAST:
                    return this.boundingBox.maxZ() - x;
                default:
                    return z;
            }
        }
    }

    // Unused currently
    public Piece getDoorway(Random rand, BaseStart startPiece, int maxAttempts, boolean small)
    {
        Direction randomDir;
        int blockX;
        int blockZ;
        int sizeX;
        int sizeZ;
        boolean valid;
        int attempts = maxAttempts;
        do
        {
            int randDir = rand.nextInt(4);
            randomDir = Direction.from2DDataValue((randDir == getDirection().getOpposite().get2DDataValue() ? randDir + 1 : randDir) % 4);
            BoundingBox extension = getExtension(randomDir, 1, 3);
            blockX = extension.minX();
            blockZ = extension.minZ();
            sizeX = extension.maxX() - extension.minX();
            sizeZ = extension.maxZ() - extension.minZ();
            valid = true;
            attempts--;
        } while (!valid && attempts > 0);

        if (!valid)
        {
            return null;
        }

        return new BaseLinking(this.configuration, rand, blockX, this.boundingBox.minY(), blockZ, sizeX, 3, sizeZ, randomDir);
    }
}
