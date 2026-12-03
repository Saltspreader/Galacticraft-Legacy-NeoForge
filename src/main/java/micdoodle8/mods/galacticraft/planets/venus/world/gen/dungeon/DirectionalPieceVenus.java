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
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public abstract class DirectionalPieceVenus extends PieceVenus
{

    private Direction direction;

    public DirectionalPieceVenus()
    {
    }

    public DirectionalPieceVenus(DungeonConfigurationVenus configuration, Direction direction)
    {
        super(configuration);
        this.direction = direction;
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

        tagCompound.putInt("direction", this.direction.ordinal());
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tagCompound, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(tagCompound, manager);

        if (tagCompound.contains("direction"))
        {
            this.direction = Direction.from3DDataValue(tagCompound.getIntOr("direction", 0));
        } else
        {
            this.direction = Direction.NORTH;
        }
    }

    public PieceVenus getCorridor(Random rand, DungeonStartVenus startPiece, int maxAttempts, boolean small)
    {
        Direction randomDir;
        int blockX;
        int blockZ;
        int sizeX;
        int sizeZ;
        boolean valid;
        int attempts = maxAttempts;
        int randDir = rand.nextInt(3);
        do
        {
            randomDir = Direction.from2DDataValue((getDirection().getOpposite().get2DDataValue() + 1 + randDir) % 4);
            BoundingBox extension =
                getExtension(randomDir, this.configuration.getHallwayLengthMin() + rand.nextInt(this.configuration.getHallwayLengthMax() - this.configuration.getHallwayLengthMin()), 5);
            blockX = extension.minX();
            blockZ = extension.minZ();
            sizeX = extension.maxX() - extension.minX();
            sizeZ = extension.maxZ() - extension.minZ();
            valid = !startPiece.checkIntersection(extension);
            attempts--;
            randDir++;
        } while (!valid && attempts > 0);

        if (!valid)
        {
            return null;
        }

        return new CorridorVenus(this.configuration, rand, blockX, blockZ, sizeX, small ? 3 : this.configuration.getHallwayHeight(), sizeZ, randomDir);
    }
}
