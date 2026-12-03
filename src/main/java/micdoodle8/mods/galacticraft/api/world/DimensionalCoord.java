/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class DimensionalCoord
{

    public int posX, posY, posZ;
    public int dimId;

    public DimensionalCoord(int posX, int posY, int posZ, int dimId)
    {
        this.posX  = posX;
        this.posY  = posY;
        this.posZ  = posZ;
        this.dimId = dimId;
    }

    public DimensionalCoord(double posX, double posY, double posZ, int dimId)
    {
        this((int) Math.floor(posX), (int) Math.floor(posY), (int) Math.floor(posZ), dimId);
    }

    public DimensionalCoord(Entity entity)
    {
        this(entity.blockPosition(), entity.level());
    }

    public DimensionalCoord(BlockPos pos, Level world)
    {
        this(pos.getX(), pos.getY(), pos.getZ(), GCCoreUtil.getDimensionID(world));
    }

    public static DimensionalCoord toCoord(BlockEntity tileEntity)
    {
        return new DimensionalCoord(tileEntity.getBlockPos(), tileEntity.getLevel());
    }
}
