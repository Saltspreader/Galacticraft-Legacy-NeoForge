/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.fx;

import java.util.LinkedList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.blocks.BlockGrating;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public abstract class EntityFXLaunchParticle extends AnimatedParticle
{

    protected EntityFXLaunchParticle(ClientLevel level, double x, double y, double z)
    {
        super(level, x, y, z, SMOKE_FRAMES);
    }

    @Override
    public void move(double x, double y, double z)
    {
        AABB box = this.getBoundingBox();
        List<VoxelShape> colliders = this.getCollidingShapes(box.expandTowards(x, y, z));
        double clippedY = Shapes.collide(Direction.Axis.Y, box, colliders, y);
        box = box.move(0, clippedY, 0);
        if (clippedY != y)
        {
            this.yd += (clippedY - y) * 1.15D;
            this.xd *= 0.7D;
            this.zd *= 0.7D;
        }
        this.yd -= 0.005D;

        box = box.move(Shapes.collide(Direction.Axis.X, box, colliders, x), 0, 0);
        box = box.move(0, 0, Shapes.collide(Direction.Axis.Z, box, colliders, z));

        this.setBoundingBox(box);
        this.setLocationFromBoundingbox();
        this.onGround = false;
    }

    /**
     * Simplified for performance: no colliding boxes for entities (most/all of
     * the entities will be other launch particles)
     */
    private List<VoxelShape> getCollidingShapes(AABB bb)
    {
        List<VoxelShape> list = new LinkedList<>();
        Level w = this.level;
        int xs = Mth.floor(bb.minX) - 1;
        int xe = Mth.ceil(bb.maxX);
        int ys = Mth.floor(bb.minY) - 1;
        int ye = Mth.ceil(bb.maxY);
        int zs = Mth.floor(bb.minZ) - 1;
        int ze = Mth.ceil(bb.maxZ);
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        BlockState iblockstate1;
        boolean xends, xzmiddle;

        for (int x = xs; x <= xe; ++x)
        {
            xends = (x == xs || x == xe);
            for (int z = zs; z <= ze; ++z)
            {
                if (xends)
                {
                    if (z == zs || z == ze)
                        continue;

                    xzmiddle = false;
                } else
                {
                    xzmiddle = z > zs && z < ze;
                }

                if (w.hasChunkAt(mutablePos.set(x, 64, z)))
                {
                    for (int y = ys; y <= ye; ++y)
                    {
                        if (y != ys && y != ye || xzmiddle)
                        {
                            mutablePos.set(x, y, z);
                            iblockstate1 = w.getBlockState(mutablePos);
                            if (!(iblockstate1.getBlock() instanceof AirBlock) && !(iblockstate1.getBlock() instanceof BlockGrating))
                            {
                                for (AABB localBox : iblockstate1.getCollisionShape(w, mutablePos).toAabbs())
                                {
                                    AABB worldBox = localBox.move(mutablePos);
                                    if (worldBox.intersects(bb))
                                    {
                                        list.add(Shapes.create(worldBox));
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return list;
    }
}
