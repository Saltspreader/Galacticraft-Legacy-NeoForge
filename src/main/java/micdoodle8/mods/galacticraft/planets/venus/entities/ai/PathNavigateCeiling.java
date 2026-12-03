/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities.ai;

import micdoodle8.mods.galacticraft.planets.venus.entities.EntityJuicer;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class PathNavigateCeiling extends PathNavigation
{

    public PathNavigateCeiling(EntityJuicer entity, Level worldIn)
    {
        super(entity, worldIn);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes)
    {
        this.nodeEvaluator = new WalkNodeProcessorCeiling();
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    @Override
    protected boolean canUpdatePath()
    {
        return this.mob.onGround() || this.mob.isPassenger() && this.mob instanceof Zombie && this.mob.getVehicle() instanceof Chicken;
    }

    @Override
    protected Vec3 getTempMobPos()
    {
        return new Vec3(this.mob.getX(), (double) this.getPathablePosY(), this.mob.getZ());
    }

    private int getPathablePosY()
    {
        return (int) (this.mob.getBoundingBox().minY + 0.5D);
    }

    @Override
    public boolean canNavigateGround()
    {
        return true;
    }

    @Override
    protected boolean canMoveDirectly(Vec3 current, Vec3 target)
    {
        int width = Mth.ceil(this.mob.getBbWidth());
        return this.isDirectPathBetweenPoints(current, target, width, Mth.ceil(this.mob.getBbHeight()), width);
    }

    private boolean isDirectPathBetweenPoints(Vec3 current, Vec3 target, int sizeX, int sizeY, int sizeZ)
    {
        int i = Mth.floor(current.x);
        int j = Mth.floor(current.z);
        double d0 = target.x - current.x;
        double d1 = target.z - current.z;
        double d2 = d0 * d0 + d1 * d1;

        if (d2 < 1.0E-8D)
        {
            return false;
        } else
        {
            double d3 = 1.0D / Math.sqrt(d2);
            d0 = d0 * d3;
            d1 = d1 * d3;
            sizeX = sizeX + 2;
            sizeZ = sizeZ + 2;

            if (!this.isSafeToStandAt(i, (int) current.y, j, sizeX, sizeY, sizeZ, current, d0, d1))
            {
                return false;
            } else
            {
                sizeX = sizeX - 2;
                sizeZ = sizeZ - 2;
                double d4 = 1.0D / Math.abs(d0);
                double d5 = 1.0D / Math.abs(d1);
                double d6 = (double) (i) - current.x;
                double d7 = (double) (j) - current.z;

                if (d0 >= 0.0D)
                {
                    ++d6;
                }

                if (d1 >= 0.0D)
                {
                    ++d7;
                }

                d6 = d6 / d0;
                d7 = d7 / d1;
                int k = d0 < 0.0D ? -1 : 1;
                int l = d1 < 0.0D ? -1 : 1;
                int i1 = Mth.floor(target.x);
                int j1 = Mth.floor(target.z);
                int k1 = i1 - i;
                int l1 = j1 - j;

                while (k1 * k > 0 || l1 * l > 0)
                {
                    if (d6 < d7)
                    {
                        d6 += d4;
                        i += k;
                        k1 = i1 - i;
                    } else
                    {
                        d7 += d5;
                        j += l;
                        l1 = j1 - j;
                    }

                    if (!this.isSafeToStandAt(i, (int) current.y, j, sizeX, sizeY, sizeZ, current, d0, d1))
                    {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    private boolean isSafeToStandAt(int x, int y, int z, int sizeX, int sizeY, int sizeZ, Vec3 currentPos, double distanceX, double distanceZ)
    {
        int i = x - sizeX / 2;
        int j = z - sizeZ / 2;

        if (!this.isPositionClear(i, y, j, sizeX, sizeY, sizeZ, currentPos, distanceX, distanceZ))
        {
            return false;
        } else
        {
            for (int k = i; k < i + sizeX; ++k)
            {
                for (int l = j; l < j + sizeZ; ++l)
                {
                    double d0 = (double) k + 0.5D - currentPos.x;
                    double d1 = (double) l + 0.5D - currentPos.z;

                    if (d0 * distanceX + d1 * distanceZ >= 0.0D)
                    {
                        BlockState state = this.level.getBlockState(new BlockPos(k, y + 1, l));

                        if (state.isAir())
                        {
                            return false;
                        }

                        if (state.getFluidState().is(FluidTags.WATER) && !this.mob.isInWater())
                        {
                            return false;
                        }

                        if (state.getFluidState().is(FluidTags.LAVA))
                        {
                            return false;
                        }
                    }
                }
            }

            return true;
        }
    }

    private boolean isPositionClear(int minX, int minY, int minZ, int sizeX, int sizeY, int sizeZ, Vec3 currentPos, double distanceX, double distanceZ)
    {
        for (BlockPos blockpos : BlockPos.betweenClosed(new BlockPos(minX, minY, minZ), new BlockPos(minX + sizeX - 1, minY + sizeY - 1, minZ + sizeZ - 1)))
        {
            double d0 = (double) blockpos.getX() + 0.5D - currentPos.x;
            double d1 = (double) blockpos.getZ() + 0.5D - currentPos.z;

            if (d0 * distanceX + d1 * distanceZ >= 0.0D)
            {
                if (!this.level.getBlockState(blockpos).isPathfindable(PathComputationType.LAND))
                {
                    return false;
                }
            }
        }

        return true;
    }
}
