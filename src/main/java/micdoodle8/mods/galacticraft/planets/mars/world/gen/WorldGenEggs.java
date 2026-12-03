/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import java.util.Random;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenEggs extends WorldGenerator
{

    private Block eggBlock;

    public WorldGenEggs(Block egg)
    {
        this.eggBlock = egg;
    }

    @Override
    public boolean generate(Level par1World, Random par2Random, BlockPos pos)
    {
        return this.generate((LevelAccessor) par1World, par2Random, pos);
    }

    public boolean generate(LevelAccessor world, Random random, BlockPos pos)
    {
        int i1 = pos.getX() + random.nextInt(8) - random.nextInt(8);
        int j1 = pos.getY() + random.nextInt(4) - random.nextInt(4);
        int k1 = pos.getZ() + random.nextInt(8) - random.nextInt(8);
        BlockPos newPos = new BlockPos(i1, j1, k1);

        if (world.isOutsideBuildHeight(newPos) || !world.hasChunkAt(newPos) || !world.hasChunkAt(newPos.offset(1, 0, 1))
            || (world instanceof WorldGenLevel generation && !generation.ensureCanWrite(newPos)))
            return false;

        if (world.isEmptyBlock(newPos) && (j1 < 127 || !(world instanceof ServerLevelAccessor access && access.getLevel().dimension().equals(Level.NETHER))))
        {
            BlockState below = world.getBlockState(newPos.below());
            if (below.getBlock() == MarsBlocks.marsBlock && below.getValue(BlockBasicMars.BASIC_TYPE) == BlockBasicMars.EnumBlockBasic.SURFACE)
            {
                world.setBlock(newPos, LegacyBlockMetadata.stateFor(this.eggBlock, random.nextInt(3)), 2);
            }
        }

        return true;
    }
}
