/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen.dungeon;

import java.util.Random;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class RoomSpawner extends RoomEmpty
{
    public RoomSpawner()
    {
    }

    public RoomSpawner(DungeonConfiguration configuration, Random rand, int blockPosX, int blockPosZ, int sizeX, int sizeY, int sizeZ, Direction entranceDir)
    {
        super(configuration, rand, blockPosX, blockPosZ, sizeX, sizeY, sizeZ, entranceDir);
    }

    @Override
    public boolean addComponentParts(ServerLevelAccessor worldIn, Random random, BoundingBox boundingBox)
    {
        if (super.addComponentParts(worldIn, random, boundingBox))
        {
            for (int i = 1; i <= this.sizeX - 1; ++i)
            {
                for (int j = 1; j <= this.sizeY - 1; ++j)
                {
                    for (int k = 1; k <= this.sizeZ - 1; ++k)
                    {
                        if (random.nextFloat() < 0.05F)
                        {
                            this.setBlockState(worldIn, Blocks.COBWEB.defaultBlockState(), i, j, k, boundingBox);
                        }
                    }
                }
            }

            this.setBlockState(worldIn, Blocks.SPAWNER.defaultBlockState(), 1, 0, 1, boundingBox);
            this.setBlockState(worldIn, Blocks.SPAWNER.defaultBlockState(), this.sizeX - 1, 0, this.sizeZ - 1, boundingBox);

            this.placeMob(worldIn, boundingBox, this.worldPosition(1, 0, 1), getMob(random), random.nextLong());
            this.placeMob(worldIn, boundingBox, this.worldPosition(this.sizeX - 1, 0, this.sizeZ - 1), getMob(random), random.nextLong());

            return true;
        }

        return false;
    }

    private void placeMob(ServerLevelAccessor world, BoundingBox bounds, BlockPos pos, Identifier mob, long seed)
    {
        if (bounds.isInside(pos) && world.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)
        {
            configureSpawner(spawner, mob, net.minecraft.util.RandomSource.create(seed));
        }
    }

    private static Identifier getMob(Random rand)
    {
        switch (rand.nextInt(4))
        {
        case 0:
            return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_spider");
        case 1:
            return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_creeper");
        case 2:
            return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_skeleton");
        case 3:
        default:
            return Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "evolved_zombie");
        }
    }
}