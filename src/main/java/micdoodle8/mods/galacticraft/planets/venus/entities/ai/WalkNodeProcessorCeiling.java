/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.entities.ai;

import com.google.common.collect.Sets;
import java.util.EnumSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Target;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

public class WalkNodeProcessorCeiling extends NodeEvaluator
{

    private float avoidsWater;

    @Override
    public void prepare(PathNavigationRegion region, Mob mob)
    {
        super.prepare(region, mob);
        this.avoidsWater = mob.getPathfindingMalus(PathType.WATER);
    }

    @Override
    public void done()
    {
        this.mob.setPathfindingMalus(PathType.WATER, this.avoidsWater);
        super.done();
    }

    @Override
    public Node getStart()
    {
        int i;

        if (this.canFloat() && this.mob.isInWater())
        {
            i = (int) this.mob.getBoundingBox().minY;
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos(Mth.floor(this.mob.getX()), i, Mth.floor(this.mob.getZ()));

            while (this.currentContext.level().getFluidState(blockpos$mutableblockpos).is(FluidTags.WATER))
            {
                ++i;
                blockpos$mutableblockpos.move(Direction.UP);
            }
        } else if (this.mob.onGround())
        {
            i = Mth.floor(this.mob.getBoundingBox().minY + 0.5D);
        } else
        {
            BlockPos blockpos;

            for (blockpos = this.mob.blockPosition();
                 blockpos.getY() > this.currentContext.level().getMinY()
                     && this.currentContext.getBlockState(blockpos).isPathfindable(PathComputationType.LAND);
                 blockpos = blockpos.below())
            {
            }

            i = blockpos.above().getY();
        }

        BlockPos blockpos2 = this.mob.blockPosition();
        PathType pathnodetype1 = this.getMobPathType(this.mob, blockpos2.getX(), i, blockpos2.getZ());

        if (this.mob.getPathfindingMalus(pathnodetype1) < 0.0F)
        {
            Set<BlockPos> set = Sets.<BlockPos>newHashSet();
            set.add(BlockPos.containing(this.mob.getBoundingBox().minX, i, this.mob.getBoundingBox().minZ));
            set.add(BlockPos.containing(this.mob.getBoundingBox().minX, i, this.mob.getBoundingBox().maxZ));
            set.add(BlockPos.containing(this.mob.getBoundingBox().maxX, i, this.mob.getBoundingBox().minZ));
            set.add(BlockPos.containing(this.mob.getBoundingBox().maxX, i, this.mob.getBoundingBox().maxZ));

            for (BlockPos blockpos1 : set)
            {
                PathType pathnodetype = this.getMobPathType(this.mob, blockpos1);

                if (this.mob.getPathfindingMalus(pathnodetype) >= 0.0F)
                {
                    return this.getNode(blockpos1.getX(), blockpos1.getY(), blockpos1.getZ());
                }
            }
        }

        return this.getNode(blockpos2.getX(), i, blockpos2.getZ());
    }

    @Override
    public Target getTarget(double x, double y, double z)
    {
        return this.getTargetNodeAt(x - this.mob.getBbWidth() / 2.0F, y, z - this.mob.getBbWidth() / 2.0F);
    }

    @Override
    public int getNeighbors(Node[] pathOptions, Node currentPoint)
    {
        int i = 0;
        int j = 0;
        PathType pathnodetype = this.getMobPathType(this.mob, currentPoint.x, currentPoint.y + 1, currentPoint.z);

        if (this.mob.getPathfindingMalus(pathnodetype) >= 0.0F)
        {
            j = Mth.floor(Math.max(1.0F, this.mob.maxUpStep()));
        }

        BlockPos blockpos = (new BlockPos(currentPoint.x, currentPoint.y, currentPoint.z)).below();
        double d0 = (double) currentPoint.y - (1.0D - this.getShapeHeight(blockpos));
        Node pathpoint = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z + 1, j, d0, Direction.SOUTH);
        Node pathpoint1 = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z, j, d0, Direction.WEST);
        Node pathpoint2 = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z, j, d0, Direction.EAST);
        Node pathpoint3 = this.getSafePoint(currentPoint.x, currentPoint.y, currentPoint.z - 1, j, d0, Direction.NORTH);

        if (pathpoint != null && !pathpoint.closed)
        {
            pathOptions[i++] = pathpoint;
        }

        if (pathpoint1 != null && !pathpoint1.closed)
        {
            pathOptions[i++] = pathpoint1;
        }

        if (pathpoint2 != null && !pathpoint2.closed)
        {
            pathOptions[i++] = pathpoint2;
        }

        if (pathpoint3 != null && !pathpoint3.closed)
        {
            pathOptions[i++] = pathpoint3;
        }

        boolean flag = pathpoint3 == null || pathpoint3.type == PathType.OPEN || pathpoint3.costMalus != 0.0F;
        boolean flag1 = pathpoint == null || pathpoint.type == PathType.OPEN || pathpoint.costMalus != 0.0F;
        boolean flag2 = pathpoint2 == null || pathpoint2.type == PathType.OPEN || pathpoint2.costMalus != 0.0F;
        boolean flag3 = pathpoint1 == null || pathpoint1.type == PathType.OPEN || pathpoint1.costMalus != 0.0F;

        if (flag && flag3)
        {
            Node pathpoint4 = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z - 1, j, d0, Direction.NORTH);

            if (pathpoint4 != null && !pathpoint4.closed)
            {
                pathOptions[i++] = pathpoint4;
            }
        }

        if (flag && flag2)
        {
            Node pathpoint5 = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z - 1, j, d0, Direction.NORTH);

            if (pathpoint5 != null && !pathpoint5.closed)
            {
                pathOptions[i++] = pathpoint5;
            }
        }

        if (flag1 && flag3)
        {
            Node pathpoint6 = this.getSafePoint(currentPoint.x - 1, currentPoint.y, currentPoint.z + 1, j, d0, Direction.SOUTH);

            if (pathpoint6 != null && !pathpoint6.closed)
            {
                pathOptions[i++] = pathpoint6;
            }
        }

        if (flag1 && flag2)
        {
            Node pathpoint7 = this.getSafePoint(currentPoint.x + 1, currentPoint.y, currentPoint.z + 1, j, d0, Direction.SOUTH);

            if (pathpoint7 != null && !pathpoint7.closed)
            {
                pathOptions[i++] = pathpoint7;
            }
        }

        return i;
    }

    @Nullable
    private Node getSafePoint(int x, int y, int z, int p_186332_4_, double p_186332_5_, Direction facing)
    {
        Node pathpoint = null;
        BlockPos blockpos = new BlockPos(x, y, z);
        BlockPos blockpos1 = blockpos.below();
        double d0 = (double) y - (1.0D - this.getShapeHeight(blockpos1));

        if (d0 - p_186332_5_ > 1.125D)
        {
            return null;
        } else
        {
            PathType pathnodetype = this.getMobPathType(this.mob, x, y, z);
            float f = this.mob.getPathfindingMalus(pathnodetype);
            double d1 = (double) this.mob.getBbWidth() / 2.0D;

            if (f >= 0.0F)
            {
                pathpoint = this.getNode(x, y, z);
                pathpoint.type = pathnodetype;
                pathpoint.costMalus = Math.max(pathpoint.costMalus, f);
            }

            if (pathnodetype == PathType.WALKABLE)
            {
                return pathpoint;
            } else
            {
                if (pathpoint == null && p_186332_4_ > 0 && pathnodetype != PathType.FENCE && pathnodetype != PathType.TRAPDOOR)
                {
                    pathpoint = this.getSafePoint(x, y + 1, z, p_186332_4_ - 1, p_186332_5_, facing);

                    if (pathpoint != null && (pathpoint.type == PathType.OPEN || pathpoint.type == PathType.WALKABLE) && this.mob.getBbWidth() < 1.0F)
                    {
                        double d2 = (double) (x - facing.getStepX()) + 0.5D;
                        double d3 = (double) (z - facing.getStepZ()) + 0.5D;
                        AABB axisalignedbb = new AABB(d2 - d1, (double) y + 0.001D, d3 - d1, d2 + d1, (double) ((float) y + this.mob.getBbHeight()), d3 + d1);
                        AABB axisalignedbb2 = axisalignedbb.expandTowards(0.0D, this.getShapeHeight(blockpos) - 0.002D, 0.0D);

                        if (this.currentContext.level().getBlockCollisions(this.mob, axisalignedbb2).iterator().hasNext())
                        {
                            pathpoint = null;
                        }
                    }
                }

                if (pathnodetype == PathType.OPEN)
                {
                    AABB axisalignedbb3 = new AABB((double) x - d1 + 0.5D, (double) y + 0.001D, (double) z - d1 + 0.5D, (double) x + d1 + 0.5D,
                        (double) ((float) y + this.mob.getBbHeight()), (double) z + d1 + 0.5D);

                    if (this.currentContext.level().getBlockCollisions(this.mob, axisalignedbb3).iterator().hasNext())
                    {
                        return null;
                    }

                    if (this.mob.getBbWidth() >= 1.0F)
                    {
                        PathType pathnodetype1 = this.getMobPathType(this.mob, x, y - 1, z);

                        if (pathnodetype1 == PathType.BLOCKED)
                        {
                            pathpoint = this.getNode(x, y, z);
                            pathpoint.type = PathType.WALKABLE;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, f);
                            return pathpoint;
                        }
                    }

                    int i = 0;

                    while (y > this.currentContext.level().getMinY() && pathnodetype == PathType.OPEN)
                    {
                        --y;

                        if (i++ >= this.mob.getMaxFallDistance())
                        {
                            return null;
                        }

                        pathnodetype = this.getMobPathType(this.mob, x, y, z);
                        f = this.mob.getPathfindingMalus(pathnodetype);

                        if (pathnodetype != PathType.OPEN && f >= 0.0F)
                        {
                            pathpoint = this.getNode(x, y, z);
                            pathpoint.type = pathnodetype;
                            pathpoint.costMalus = Math.max(pathpoint.costMalus, f);
                            break;
                        }

                        if (f < 0.0F)
                        {
                            return null;
                        }
                    }
                }

                return pathpoint;
            }
        }
    }

    @Override
    public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob entitylivingIn)
    {
        EnumSet<PathType> enumset = EnumSet.<PathType>noneOf(PathType.class);
        PathType pathnodetype = PathType.BLOCKED;
        BlockPos blockpos = entitylivingIn.blockPosition();

        for (int i = 0; i < this.entityWidth; ++i)
        {
            for (int j = 0; j < this.entityHeight; ++j)
            {
                for (int k = 0; k < this.entityDepth; ++k)
                {
                    int l = i + x;
                    int i1 = j + y;
                    int j1 = k + z;
                    PathType pathnodetype1 = this.getPathType(context, l, i1, j1);

                    if (pathnodetype1 == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && this.canPassDoors())
                    {
                        pathnodetype1 = PathType.WALKABLE;
                    }

                    if (pathnodetype1 == PathType.DOOR_OPEN && !this.canPassDoors())
                    {
                        pathnodetype1 = PathType.BLOCKED;
                    }

                    if (pathnodetype1 == PathType.RAIL && !(context.getBlockState(blockpos).getBlock() instanceof BaseRailBlock)
                        && !(context.getBlockState(blockpos.below()).getBlock() instanceof BaseRailBlock))
                    {
                        pathnodetype1 = PathType.FENCE;
                    }

                    if (i == 0 && j == 0 && k == 0)
                    {
                        pathnodetype = pathnodetype1;
                    }

                    enumset.add(pathnodetype1);
                }
            }
        }

        if (enumset.contains(PathType.FENCE))
        {
            return PathType.FENCE;
        } else
        {
            PathType pathnodetype2 = PathType.BLOCKED;

            for (PathType pathnodetype3 : enumset)
            {
                if (entitylivingIn.getPathfindingMalus(pathnodetype3) < 0.0F)
                {
                    return pathnodetype3;
                }

                if (entitylivingIn.getPathfindingMalus(pathnodetype3) >= entitylivingIn.getPathfindingMalus(pathnodetype2))
                {
                    pathnodetype2 = pathnodetype3;
                }
            }

            if (pathnodetype == PathType.OPEN && entitylivingIn.getPathfindingMalus(pathnodetype2) == 0.0F)
            {
                return PathType.OPEN;
            } else
            {
                return pathnodetype2;
            }
        }
    }

    private PathType getMobPathType(Mob entitylivingIn, BlockPos pos)
    {
        return this.getMobPathType(entitylivingIn, pos.getX(), pos.getY(), pos.getZ());
    }

    private PathType getMobPathType(Mob entitylivingIn, int x, int y, int z)
    {
        return this.getPathTypeOfMob(this.currentContext, x, y, z, entitylivingIn);
    }

    @Override
    public PathType getPathType(PathfindingContext context, int x, int y, int z)
    {
        PathType pathnodetype = context.getPathTypeFromState(x, y, z);

        if (pathnodetype == PathType.OPEN && y > context.level().getMinY())
        {
            Block block = context.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
            PathType pathnodetype1 = context.getPathTypeFromState(x, y - 1, z);
            pathnodetype = pathnodetype1 != PathType.WALKABLE && pathnodetype1 != PathType.OPEN && pathnodetype1 != PathType.WATER && pathnodetype1 != PathType.LAVA
                ? PathType.WALKABLE : PathType.OPEN;

            if (pathnodetype1 == PathType.FIRE || block == Blocks.MAGMA_BLOCK)
            {
                pathnodetype = PathType.FIRE;
            }

            if (pathnodetype1 == PathType.DAMAGING)
            {
                pathnodetype = PathType.DAMAGING;
            }
        }

        BlockPos.MutableBlockPos neighbor = new BlockPos.MutableBlockPos();

        if (pathnodetype == PathType.WALKABLE)
        {
            for (int j = -1; j <= 1; ++j)
            {
                for (int i = -1; i <= 1; ++i)
                {
                    if (j != 0 || i != 0)
                    {
                        var neighborState = context.getBlockState(neighbor.set(j + x, y, i + z));

                        if (neighborState.is(Blocks.CACTUS))
                        {
                            pathnodetype = PathType.DAMAGING_IN_NEIGHBOR;
                        } else if (neighborState.is(BlockTags.FIRE))
                        {
                            pathnodetype = PathType.FIRE_IN_NEIGHBOR;
                        }
                    }
                }
            }
        }

        return pathnodetype;
    }

    private double getShapeHeight(BlockPos pos)
    {
        var shape = this.currentContext.level().getBlockState(pos).getShape(this.currentContext.level(), pos);
        return shape.isEmpty() ? 0.0D : shape.max(Direction.Axis.Y);
    }

}
