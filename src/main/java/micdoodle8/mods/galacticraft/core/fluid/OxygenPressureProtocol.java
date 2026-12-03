/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.fluid;

import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.BlockUtil.MultiBlockStateHolder;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class OxygenPressureProtocol
{

    //public final static Map<Block, ArrayList<Integer>> nonPermeableBlocks = new HashMap<>();
    public final static List<MultiBlockStateHolder>    newNonPermeableBlockStateList = new ArrayList<>();
    public final static List<Block>                 nonPermeableBlockList         = new ArrayList<>();
    static
    {
        BlockUtil.getBlockStateHolderList(BlockUtil.getListFromStringArray(ConfigManagerCore.sealableIDs)).forEach(mbsh -> newNonPermeableBlockStateList.add(mbsh));
        newNonPermeableBlockStateList.forEach(mbsh -> nonPermeableBlockList.add(mbsh.getBlock()));
        //        for (final String s : ConfigManagerCore.sealableIDs)
        //        {
        //            try
        //            {
        //                BlockTuple bt = ConfigManagerCore.stringToBlock(s, "External Sealable IDs", true);
        //                if (bt == null)
        //                {
        //                    continue;
        //                }
        //
        //                int meta = bt.meta;
        //
        //                if (OxygenPressureProtocol.nonPermeableBlocks.containsKey(bt.block))
        //                {
        //                    final ArrayList<Integer> list = OxygenPressureProtocol.nonPermeableBlocks.get(bt.block);
        //                    if (!list.contains(meta))
        //                    {
        //                        list.add(meta);
        //                    } else
        //                    {
        //                        GalacticraftCore.logger.info("[config] External Sealable IDs: skipping duplicate entry '" + s + "'.");
        //                    }
        //                } else
        //                {
        //                    final ArrayList<Integer> list = new ArrayList<>();
        //                    list.add(meta);
        //                    OxygenPressureProtocol.nonPermeableBlocks.put(bt.block, list);
        //                }
        //            } catch (final Exception e)
        //            {
        //                GalacticraftCore.logger.error("[config] External Sealable IDs: error parsing '" + s + "'. Must be in the form Blockname or BlockName:metadata");
        //            }
        //        }
    }

    public static void updateSealerStatus(TileEntityOxygenSealer head)
    {
        try
        {
            head.threadSeal = new ThreadFindSeal(head);
        } catch (IllegalThreadStateException e)
        {

        }
    }

    public static void onEdgeBlockUpdated(Level world, BlockPos vec)
    {
        if (ConfigManagerCore.enableSealerEdgeChecks)
        {
            TickHandlerServer.scheduleNewEdgeCheck(GCCoreUtil.getDimensionID(world), vec);
        }
    }

    @Deprecated
    public static boolean canBlockPassAir(Level world, Block block, BlockPos pos, Direction side)
    {
        return canBlockPassAir(world, world.getBlockState(pos), pos, side);
    }

    public static boolean canBlockPassAir(Level world, BlockState state, BlockPos pos, Direction side)
    {
        Block block = state.getBlock();
        if (block == null)
        {
            return true;
        }

        if (block instanceof IPartialSealableBlock)
        {
            return !((IPartialSealableBlock) block).isSealed(world, pos, side);
        }

        // Check leaves first, because their isOpaqueCube() test depends on
        // graphics settings
        // (See net.minecraft.block.BlockLeaves.isOpaqueCube()!)
        if (state.is(BlockTags.LEAVES))
        {
            return true;
        }

        if (state.isSolidRender())
        {
            return state.is(Blocks.GRAVEL) || state.is(BlockTags.WOOL) || state.is(Blocks.SPONGE) || state.is(Blocks.WET_SPONGE);

        }

        if (state.is(Blocks.GLASS) || state.is(Blocks.TINTED_GLASS) || block instanceof StainedGlassBlock)
        {
            return false;
        }

        for (MultiBlockStateHolder mbsh : OxygenPressureProtocol.newNonPermeableBlockStateList)
        {
            if (mbsh.getBlock().equals(block))
            {
                if (mbsh.getBlockstateList().contains(state))
                {
                    return false;
                }
            }
        }
        // Solid but non-opaque blocks, for example special glass
        //        if (OxygenPressureProtocol.nonPermeableBlocks.containsKey(block))
        //        {
        //            ArrayList<Integer> metaList = OxygenPressureProtocol.nonPermeableBlocks.get(block);
        //            if (metaList.contains(Integer.valueOf(-1)) || metaList.contains(state.getBlock().getMetaFromState(state)))
        //            {
        //                return false;
        //            }
        //        }

        // Half slab seals on the top side or the bottom side according to its
        // metadata
        if (block instanceof SlabBlock)
        {
            SlabType slab = state.getValue(SlabBlock.TYPE);
            return switch (slab)
            {
                case TOP -> side != Direction.DOWN;
                case BOTTOM -> side != Direction.UP;
                case DOUBLE -> false;
            };
        }

        // Farmland etc only seals on the solid underside
        if (block instanceof FarmlandBlock || block instanceof EnchantingTableBlock || block instanceof LiquidBlock)
        {
            return side != Direction.UP;
        }

        if (block instanceof PistonBaseBlock)
        {
            if (state.getValue(PistonBaseBlock.EXTENDED))
            {
                Direction facing = state.getValue(PistonBaseBlock.FACING);
                return side != facing;
            }
            return false;
        }

        // General case - this should cover any block which correctly implements
        // isBlockSolidOnSide
        // including most modded blocks - Forge microblocks in particular is
        // covered by this.
        // ### Any exceptions in mods should implement the IPartialSealableBlock
        // interface ###
        return !IBlockFaceSupport.isSturdy(state, world, pos, side.getOpposite());
    }
}
