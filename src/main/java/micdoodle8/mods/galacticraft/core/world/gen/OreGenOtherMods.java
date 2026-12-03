/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.ArrayList;

import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ServerLevelAccessor;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;


import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.api.vector.BlockTuple;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;

//TODO: Seriously redo this
public class OreGenOtherMods
{

    public static ArrayList<OreGenData> data = new ArrayList<>();
    static
    {
        for (final String str : ConfigManagerCore.oregenIDs)
        {
            try
            {
                int slash = str.indexOf('/');
                String s;
                int rarity = 0; // 0 = common 1 = uncommon 2 = rare
                int depth = 0; // 0 = even 1 = deep 2 = shallow
                int size = 1; // 0 = single 1 = standard 2 = large
                boolean extraRandom = false;
                int dim = 0;
                if (slash >= 0)
                {
                    s = str.substring(0, slash).trim();
                    String params = str.substring(slash).toUpperCase();
                    if (params.contains("UNCOMMON"))
                    {
                        rarity = 1;
                    }
                    else if (params.contains("RARE"))
                    {
                        rarity = 2;
                    }
                    if (params.contains("DEEP"))
                    {
                        depth = 1;
                    }
                    else if (params.contains("SHALLOW"))
                    {
                        depth = 2;
                    }
                    if (params.contains("SINGLE"))
                    {
                        size = 0;
                    }
                    else if (params.contains("LARGE"))
                    {
                        size = 2;
                    }
                    if (params.contains("XTRARANDOM"))
                    {
                        extraRandom = true;
                    }
                    if (params.contains("ONLYMOON"))
                    {
                        dim = 1;
                    }
                    else if (params.contains("ONLYMARS"))
                    {
                        dim = 2;
                    }
                }
                else
                {
                    s = str;
                }
                BlockTuple bt = BlockUtil.getBlockTupleFromString(s);
                if (bt == null)
                {
                    continue;
                }
                int meta = bt.meta;
                if (meta == -1)
                {
                    meta = 0;
                }
                OreGenOtherMods.addOre(bt.block, meta, rarity, depth, size, extraRandom, dim);
            } catch (final Exception e)
            {
                GalacticraftCore.logger.error("[config] External Sealable IDs: error parsing '" + str + "'. Must be in the form Blockname or BlockName:metadata followed by / parameters ");
            }
        }
    }

    public static void addOre(Block block, int meta, int rarity, int depth, int clumpSize, boolean extraRandom, int dim)
    {
        int clusters = 12;
        int size = 4;
        int min = 0;
        int max = 64;
        switch (depth)
        {
            case 0:
                // Evenly distributed
                size = 6;
                clusters = 20;
                max = 80;
                if (rarity == 1)
                {
                    clusters = 9;
                    size = 4;
                }
                else if (rarity == 2)
                {
                    clusters = 6;
                    size = 3;
                    max = 96;
                }
                break;
            case 1:
                // Deep
                size = 5;
                clusters = 12;
                max = 32;
                if (rarity == 1)
                {
                    clusters = 6;
                    size = 4;
                    max = 20;
                }
                else if (rarity == 2)
                {
                    clusters = 2;
                    size = 3;
                    max = 16;
                }
                break;
            case 2:
                // Shallow
                size = 6;
                clusters = 15;
                min = 32;
                max = 80;
                if (rarity == 1)
                {
                    clusters = 8;
                    size = 4;
                    min = 32;
                    max = 72;
                }
                else if (rarity == 2)
                {
                    clusters = 3;
                    size = 3;
                    min = 40;
                    max = 64;
                }
        }
        if (clumpSize == 0)
        {
            size = 1;
            clusters = (3 * clusters) / 2;
        }
        else if (clumpSize == 2)
        {
            size *= 4;
            clusters /= 2;
        }
        if (extraRandom)
        {
            if (depth == 1)
            {
                min = -max * 3;
            }
            else
            {
                max *= 4;
            }
        }
        OreGenData ore = new OreGenData(block, meta, clusters, size, min, max, dim);
        OreGenOtherMods.data.add(ore);
    }

    public void onPlanetDecorated(GCCoreEventPopulate.Post event)
    {
        if (!(event.world instanceof ServerLevelAccessor access))
        {
            return;
        }

        Block stoneBlock;
        int stoneMeta;
        int dimension;
        if (access.getLevel().dimension().equals(GCDimensions.MOON))
        {
            stoneBlock = GCBlocks.blockMoon;
            stoneMeta = 4;
            dimension = 1;
        }
        else if (access.getLevel().dimension().equals(GCPlanetDimensions.MARS))
        {
            stoneBlock = MarsBlocks.marsBlock;
            stoneMeta = 9;
            dimension = 2;
        }
        else
        {
            return;
        }

        for (OreGenData ore : OreGenOtherMods.data)
        {
            if (ore.dimRestrict == 0 || ore.dimRestrict == dimension)
            {
                WorldGenMinableMeta vein = new WorldGenMinableMeta(ore.oreBlock, ore.sizeCluster, ore.oreMeta, true, stoneBlock, stoneMeta);
                for (int i = 0; i < ore.numClusters; i++)
                {
                    BlockPos pos = event.pos.offset(event.rand.nextInt(16),
                        event.rand.nextInt(ore.maxHeight - ore.minHeight) + ore.minHeight, event.rand.nextInt(16));
                    vein.generate(event.world, event.rand, pos);
                }
            }
        }
    }

    public static class OreGenData
    {

        public Block oreBlock    = GCBlocks.blockMoon;
        public int   oreMeta     = 0;
        public int   sizeCluster = 4;
        public int   numClusters = 8;
        public int   minHeight   = 0;
        public int   maxHeight   = 128;
        public int   dimRestrict = 0;

        public OreGenData(Block block, int meta, int num, int cluster, int min, int max, int dim)
        {
            this.oreBlock = block;
            this.oreMeta = meta;
            this.sizeCluster = cluster;
            this.numClusters = num;
            this.minHeight = min;
            this.maxHeight = max;
            this.dimRestrict = dim;
        }

        public OreGenData(Block block, int meta, int num, int cluster)
        {
            this.oreBlock = block;
            this.oreMeta = meta;
            this.sizeCluster = cluster;
            this.numClusters = num;
            this.minHeight = 0;
            this.maxHeight = 128;
        }

        public OreGenData(Block block, int meta, int num)
        {
            this.oreBlock = block;
            this.oreMeta = meta;
            this.sizeCluster = 4;
            this.numClusters = num;
            this.minHeight = 0;
            this.maxHeight = 128;
        }
    }
}
