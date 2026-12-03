/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.world.gen;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.api.prefab.world.gen.WorldGenerator;

public class WorldGenTerraformTree extends WorldGenerator
{

    private final int minTreeHeight;
    private final boolean vinesGrow;
    private final int metaWood;
    private final int metaLeaves;

    public WorldGenTerraformTree(boolean par1, ItemStack sapling)
    {
        this(par1, 4, 0, 0, false);
    }

    public WorldGenTerraformTree(boolean par1, int par2, int par3, int par4, boolean vines)
    {
        super(par1);
        this.minTreeHeight = par2;
        this.metaWood = par3;
        this.metaLeaves = par4;
        this.vinesGrow = vines;
    }

    private BlockState leavesState()
    {
        Block leaves = switch (this.metaLeaves & 3)
        {
            case 1 -> Blocks.SPRUCE_LEAVES;
            case 2 -> Blocks.BIRCH_LEAVES;
            case 3 -> Blocks.JUNGLE_LEAVES;
            default -> Blocks.OAK_LEAVES;
        };
        return leaves.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, (this.metaLeaves & 4) != 0);
    }

    private BlockState logState()
    {
        Block log = switch (this.metaWood & 3)
        {
            case 1 -> Blocks.SPRUCE_LOG;
            case 2 -> Blocks.BIRCH_LOG;
            case 3 -> Blocks.JUNGLE_LOG;
            default -> Blocks.OAK_LOG;
        };
        Direction.Axis axis = switch (this.metaWood & 12)
        {
            case 4 -> Direction.Axis.X;
            case 8 -> Direction.Axis.Z;
            default -> Direction.Axis.Y;
        };
        return log.defaultBlockState().setValue(BlockStateProperties.AXIS, axis);
    }

    @Override
    public boolean generate(Level worldIn, Random rand, BlockPos position)
    {
        int i = rand.nextInt(3) + this.minTreeHeight;
        boolean flag = true;

        if (position.getY() > worldIn.getMinY() && !worldIn.isOutsideBuildHeight(position.getY() + i + 1))
        {
            byte b0;
            int l;

            for (int j = position.getY(); j <= position.getY() + 1 + i; ++j)
            {
                b0 = 1;

                if (j == position.getY())
                {
                    b0 = 0;
                }

                if (j >= position.getY() + 1 + i - 2)
                {
                    b0 = 2;
                }

                for (int k = position.getX() - b0; k <= position.getX() + b0 && flag; ++k)
                {
                    for (l = position.getZ() - b0; l <= position.getZ() + b0 && flag; ++l)
                    {
                        if (!worldIn.isOutsideBuildHeight(j))
                        {
                            if (!this.isReplaceable(worldIn, new BlockPos(k, j, l)))
                            {
                                flag = false;
                            }
                        } else
                        {
                            flag = false;
                        }
                    }
                }
            }

            if (!flag)
            {
                return false;
            } else
            {
                BlockPos down = position.below();
                BlockState soil = worldIn.getBlockState(down);
                if (soil.is(BlockTags.DIRT))
                {
                    if (soil.is(Blocks.GRASS_BLOCK) || soil.is(Blocks.MYCELIUM))
                    {
                        this.setBlockAndNotifyAdequately(worldIn, down, Blocks.DIRT.defaultBlockState());
                    }
                    b0 = 3;
                    byte b1 = 0;
                    int i1;
                    int j1;
                    int k1;
                    int l1;
                    BlockPos blockpos1;

                    for (l = position.getY() - b0 + i; l <= position.getY() + i; ++l)
                    {
                        i1 = l - (position.getY() + i);
                        j1 = b1 + 1 - i1 / 2;

                        for (k1 = position.getX() - j1; k1 <= position.getX() + j1; ++k1)
                        {
                            l1 = k1 - position.getX();

                            for (int i2 = position.getZ() - j1; i2 <= position.getZ() + j1; ++i2)
                            {
                                int j2 = i2 - position.getZ();

                                if (Math.abs(l1) != j1 || Math.abs(j2) != j1 || rand.nextInt(2) != 0 && i1 != 0)
                                {
                                    blockpos1 = new BlockPos(k1, l, i2);
                                    BlockState state = worldIn.getBlockState(blockpos1);
                                    if (state.isAir() || state.is(BlockTags.LEAVES) || state.is(Blocks.VINE))
                                    {
                                        this.setBlockAndNotifyAdequately(worldIn, blockpos1, this.leavesState());
                                    }
                                }
                            }
                        }
                    }

                    for (l = 0; l < i; ++l)
                    {
                        BlockPos upN = position.above(l);
                        BlockState state2 = worldIn.getBlockState(upN);
                        if (state2.isAir() || state2.is(BlockTags.LEAVES) || state2.is(Blocks.VINE))
                        {
                            this.setBlockAndNotifyAdequately(worldIn, position.above(l), this.logState());

                            if (this.vinesGrow && l > 0)
                            {
                                if (rand.nextInt(3) > 0 && worldIn.isEmptyBlock(position.offset(-1, l, 0)))
                                {
                                    this.placeHangingVine(worldIn, position.offset(-1, l, 0), VineBlock.EAST);
                                }

                                if (rand.nextInt(3) > 0 && worldIn.isEmptyBlock(position.offset(1, l, 0)))
                                {
                                    this.placeHangingVine(worldIn, position.offset(1, l, 0), VineBlock.WEST);
                                }

                                if (rand.nextInt(3) > 0 && worldIn.isEmptyBlock(position.offset(0, l, -1)))
                                {
                                    this.placeHangingVine(worldIn, position.offset(0, l, -1), VineBlock.SOUTH);
                                }

                                if (rand.nextInt(3) > 0 && worldIn.isEmptyBlock(position.offset(0, l, 1)))
                                {
                                    this.placeHangingVine(worldIn, position.offset(0, l, 1), VineBlock.NORTH);
                                }
                            }
                        }
                    }

                    if (this.vinesGrow)
                    {
                        for (l = position.getY() - 3 + i; l <= position.getY() + i; ++l)
                        {
                            i1 = l - (position.getY() + i);
                            j1 = 2 - i1 / 2;

                            for (k1 = position.getX() - j1; k1 <= position.getX() + j1; ++k1)
                            {
                                for (l1 = position.getZ() - j1; l1 <= position.getZ() + j1; ++l1)
                                {
                                    BlockPos blockpos3 = new BlockPos(k1, l, l1);

                                    BlockState state3 = worldIn.getBlockState(blockpos3);
                                    if (state3.is(BlockTags.LEAVES))
                                    {
                                        BlockPos blockpos4 = blockpos3.west();
                                        blockpos1 = blockpos3.east();
                                        BlockPos blockpos5 = blockpos3.north();
                                        BlockPos blockpos2 = blockpos3.south();

                                        BlockState state4 = worldIn.getBlockState(blockpos4);
                                        if (rand.nextInt(4) == 0 && state4.isAir())
                                        {
                                            this.placeHangingVine(worldIn, blockpos4, VineBlock.EAST);
                                        }

                                        BlockState state1 = worldIn.getBlockState(blockpos1);
                                        if (rand.nextInt(4) == 0 && state1.isAir())
                                        {
                                            this.placeHangingVine(worldIn, blockpos1, VineBlock.WEST);
                                        }

                                        BlockState state5 = worldIn.getBlockState(blockpos5);
                                        if (rand.nextInt(4) == 0 && state5.isAir())
                                        {
                                            this.placeHangingVine(worldIn, blockpos5, VineBlock.SOUTH);
                                        }

                                        BlockState state2 = worldIn.getBlockState(blockpos2);
                                        if (rand.nextInt(4) == 0 && state2.isAir())
                                        {
                                            this.placeHangingVine(worldIn, blockpos2, VineBlock.NORTH);
                                        }
                                    }
                                }
                            }
                        }

                        if (rand.nextInt(5) == 0 && i > 5)
                        {
                            for (l = 0; l < 2; ++l)
                            {
                                for (Direction enumfacing : Direction.Plane.HORIZONTAL)
                                {
                                    if (rand.nextInt(4 - l) == 0)
                                    {
                                        rand.nextInt(3); // Preserve the legacy terrain RNG sequence.
                                        this.placeCocoa(worldIn, rand.nextInt(3), position.offset(enumfacing.getStepX(), i - 5 + l, enumfacing.getStepZ()), enumfacing);
                                    }
                                }
                            }
                        }
                    }

                    return true;
                } else
                {
                    return false;
                }
            }
        } else
        {
            return false;
        }
    }

    private void placeHangingVine(Level world, BlockPos pos, BooleanProperty facing)
    {
        BlockState iblockstate = Blocks.VINE.defaultBlockState().setValue(facing, Boolean.valueOf(true));
        this.setBlockAndNotifyAdequately(world, pos, iblockstate);
        int i = 4;

        for (pos = pos.below(); world.getBlockState(pos).isAir() && i > 0; --i)
        {
            this.setBlockAndNotifyAdequately(world, pos, iblockstate);
            pos = pos.below();
        }
    }

    private void placeCocoa(Level level, int age, BlockPos pos, Direction facing)
    {
        this.setBlockAndNotifyAdequately(level, pos,
            Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, age).setValue(BlockStateProperties.HORIZONTAL_FACING, facing));
    }

    protected boolean canGrowInto(BlockState state)
    {
        Block block = state.getBlock();
        return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.DIRT) || state.is(BlockTags.LOGS)
            || state.is(BlockTags.SAPLINGS) || block == Blocks.VINE;
    }

    public boolean isReplaceable(Level world, BlockPos pos)
    {
        BlockState state = world.getBlockState(pos);
        return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || canGrowInto(state);
    }
}
