/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class EntranceCraterVenus extends SizedPieceVenus
{

    private final int range = 16;

    public EntranceCraterVenus()
    {
    }

    public EntranceCraterVenus(DungeonConfigurationVenus configuration, Random rand, int blockPosX, int blockPosZ)
    {
        super(configuration, rand.nextInt(4) + 6, 12, rand.nextInt(4) + 6, Direction.from2DDataValue(rand.nextInt(4) + 2));
        this.setCoordBaseMode(Direction.SOUTH);

        this.boundingBox = new BoundingBox(blockPosX - range, configuration.getYPosition() + 11, blockPosZ - range, blockPosX + range, 150, blockPosZ + range);
    }

    private int surfaceHeight = -1;

    void setSurfaceHeight(int height)
    {
        this.surfaceHeight = height;
        BoundingBox bounds = this.boundingBox;
        this.boundingBox = new BoundingBox(bounds.minX(), bounds.minY(), bounds.minZ(),
            bounds.maxX(), Math.max(bounds.maxY(), height + 2), bounds.maxZ());
    }

    @Override
    protected void writeStructureToNBT(CompoundTag tag)
    {
        super.writeStructureToNBT(tag);
        tag.putInt("SurfaceHeight", this.surfaceHeight);
    }

    @Override
    protected void readStructureFromNBT(CompoundTag tag, StructureTemplateManager manager)
    {
        super.readStructureFromNBT(tag, manager);
        this.surfaceHeight = tag.getIntOr("SurfaceHeight", -1);
    }

    @Override
    public boolean addComponentParts(ServerLevelAccessor world, Random random, BoundingBox bounds)
    {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int localX = -this.range; localX < this.range; localX++)
        {
            for (int localZ = -this.range; localZ < this.range; localZ++)
            {
                int x = this.getXWithOffset(localX + this.range, localZ + this.range);
                int z = this.getZWithOffset(localX + this.range, localZ + this.range);
                if (!bounds.intersects(x, z, x, z))
                {
                    continue;
                }

                int surface = this.surfaceHeight >= 0 ? this.surfaceHeight : world.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
                int top = surface + 2;
                double distance = (localX * localX + localZ * localZ) / 400.0;
                int depth = (int) (0.5 / (distance + 0.00001));
                int bottom = Math.max(this.getYWithOffset(2), top - depth);
                for (int y = Math.min(top, bounds.maxY()); y >= Math.max(bottom, bounds.minY()); y--)
                {
                    world.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
        return true;
    }

    @Override
    public PieceVenus getNextPiece(DungeonStartVenus startPiece, Random rand)
    {
        return new RoomEntranceVenus(this.configuration, rand, this.boundingBox.minX() + this.boundingBox.getXSpan() / 2, this.boundingBox.minZ() + this.boundingBox.getZSpan() / 2);
    }
}
