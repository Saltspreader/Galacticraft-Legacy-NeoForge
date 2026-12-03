/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy.grid;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConductor;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

public class NetworkFinder
{

    public Level worldObj;
    public BlockVec3 start;
    private int theDim;
    private BlockVec3 toIgnore;

    private Set<BlockVec3> iterated = new HashSet<BlockVec3>();
    public List<IConductor> found = new LinkedList<IConductor>();

    public NetworkFinder(Level world, BlockVec3 location, BlockVec3 ignore)
    {
        worldObj = world;
        start = location;

        toIgnore = ignore;
    }

    private void loopAll(int x, int y, int z, int dirIn)
    {
        BlockVec3 origin = new BlockVec3(x, y, z);
        for (int dir = 0; dir < 6; dir++)
        {
            if (dir == dirIn)
            {
                continue;
            }
            Direction direction = Direction.from3DDataValue(dir);
            BlockVec3 obj = new BlockVec3(x + direction.getStepX(), y + direction.getStepY(), z + direction.getStepZ());
            if (!iterated.contains(obj))
            {
                iterated.add(obj);

                BlockEntity tileEntity = origin.getTileEntityOnSide(worldObj, direction);

                if (tileEntity instanceof IConductor && ((IConductor) tileEntity).canConnect(Direction.from3DDataValue(dir ^ 1), NetworkType.POWER))
                {
                    found.add((IConductor) tileEntity);
                    loopAll(obj.x, obj.y, obj.z, dir ^ 1);
                }
            }
        }
    }

    public List<IConductor> exploreNetwork()
    {
        if (worldObj.hasChunkAt(start.toBlockPos()) && start.getTileEntity(worldObj) instanceof IConductor conductor)
        {
            iterated.add(start);
            iterated.add(toIgnore);
            found.add(conductor);
            loopAll(start.x, start.y, start.z, 6);
        }

        return found;
    }
}
