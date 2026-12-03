/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenMinableMeta extends WorldGenerator
{

    private final Block minableBlockId;

    private final int numberOfBlocks;

    private final int metadata;

    private final boolean usingMetadata;

    private final Block fillerID;

    private final int fillerMetadata;

    public WorldGenMinableMeta(Block placeBlock, int blockCount, int placeMeta, boolean metaActive, Block replaceBlock, int replaceMeta)
    {
        this.minableBlockId = placeBlock;
        this.numberOfBlocks = blockCount;
        this.metadata = placeMeta;
        this.usingMetadata = metaActive;
        this.fillerID = replaceBlock;
        this.fillerMetadata = replaceMeta;
    }

    @Override
    public boolean generate(Level worldIn, Random rand, BlockPos position)
    {
        return this.generate((LevelAccessor) worldIn, rand, position);
    }

    public boolean generate(LevelAccessor world, Random rand, BlockPos position)
    {
        float f = rand.nextFloat() * (float) Math.PI;
        float sinFvalue = Mth.sin(f) * (float) this.numberOfBlocks / 8.0F;
        float cosFvalue = Mth.cos(f) * (float) this.numberOfBlocks / 8.0F;
        float chunkCentreX = (float) (position.getX() + 8);
        float chunkCentreZ = (float) (position.getZ() + 8);
        double clumpXa = (double) (chunkCentreX + sinFvalue);
        double clumpXb = (double) (chunkCentreX - sinFvalue) - clumpXa;
        double clumpZa = (double) (chunkCentreZ + cosFvalue);
        double clumpZb = (double) (chunkCentreZ - cosFvalue) - clumpZa;
        double clumpYa = (double) (position.getY() + rand.nextInt(3) - 2);
        double clumpYb = (double) (position.getY() + rand.nextInt(3) - 2) - clumpYa;

        final BlockState oreState = LegacyBlockMetadata.stateFor(this.minableBlockId, this.usingMetadata ? this.metadata : 0);
        float concentricRadius = this.numberOfBlocks;
        double size = (rand.nextDouble() * (double) this.numberOfBlocks + 1D) / 16.0D;

        for (int i = 0; i < this.numberOfBlocks; ++i)
        {
            float f1 = (float) i / concentricRadius;
            double centreX = clumpXa + clumpXb * (double) f1;
            double centreY = clumpYa + clumpYb * (double) f1;
            double centreZ = clumpZa + clumpZb * (double) f1;
            double sizeXZ = ((double) (Mth.sin((float) Math.PI * f1) + 1.0F) * size + 1.0D) / 2.0D;
            double sizeY = sizeXZ;
            int xmin = Mth.floor(centreX - sizeXZ);
            int xmax = Mth.floor(centreX + sizeXZ);
            int ymin = Mth.floor(centreY - sizeY);
            int ymax = Mth.floor(centreY + sizeY);
            int zmin = Mth.floor(centreZ - sizeXZ);
            int zmax = Mth.floor(centreZ + sizeXZ);
            centreX -= 0.5D;
            centreY -= 0.5D;
            centreZ -= 0.5D;

            for (int x = xmin; x <= xmax; ++x)
            {
                double dx = ((double) x - centreX) / sizeXZ;

                if (dx * dx < 1.0D)
                {
                    for (int y = ymin; y <= ymax; ++y)
                    {
                        double dy = ((double) y - centreY) / sizeY;
                        double xySquared = dx * dx + dy * dy;

                        if (xySquared < 1.0D)
                        {
                            for (int z = zmin; z <= zmax; ++z)
                            {
                                double dz = ((double) z - centreZ) / sizeXZ;

                                if (xySquared + dz * dz < 1.0D)
                                {
                                    BlockPos blockpos = new BlockPos(x, y, z);
                                    BlockState state = world.getBlockState(blockpos);

                                    if (state.getBlock() == this.fillerID && LegacyBlockMetadata.metadata(state.getBlock(), state) == this.fillerMetadata
                                        && (!(world instanceof WorldGenLevel generation) || generation.ensureCanWrite(blockpos)))
                                    {
                                        world.setBlock(blockpos, oreState, Block.UPDATE_CLIENTS);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}
