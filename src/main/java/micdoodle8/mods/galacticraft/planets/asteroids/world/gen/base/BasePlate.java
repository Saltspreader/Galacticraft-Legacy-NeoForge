/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base;

import java.util.Random;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class BasePlate extends SizedPiece
{

    public BasePlate()
    {
    }

    public BasePlate(BaseConfiguration configuration, int blockPosX, int yPos, int blockPosZ, int sizeX, int sizeZ, Direction dir)
    {
        super(configuration, sizeX, 1, sizeZ, dir);
        this.setCoordBaseMode(dir);
        this.boundingBox = new BoundingBox(blockPosX, yPos, blockPosZ, blockPosX + this.sizeX, yPos, blockPosZ + this.sizeZ);
    }

    @Override
    public boolean addComponentParts(ServerLevelAccessor worldIn, Random random, BoundingBox boundingBox)
    {
        BlockState blockWall = this.configuration.getWallBlock();
        boolean axisEW = getDirection().getAxis() == Direction.Axis.X;
        int maxX = axisEW ? this.sizeZ : this.sizeX;
        int maxZ = axisEW ? this.sizeX : this.sizeZ;
        for (int xx = 0; xx <= maxX; xx++)
        {
            for (int zz = 0; zz <= maxZ; zz++)
            {
                this.setBlockState(worldIn, blockWall, xx, 0, zz, boundingBox);
            }
        }

        return true;
    }

}
