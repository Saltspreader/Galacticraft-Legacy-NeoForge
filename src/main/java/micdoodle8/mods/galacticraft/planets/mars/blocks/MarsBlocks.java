/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockStairsGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockEgg;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMachine;
import micdoodle8.mods.galacticraft.planets.mars.items.ItemBlockMars;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class MarsBlocks
{

    public static Block marsBlock;
    public static Block vine;
    public static Block rock;
    public static Block treasureChestTier2;
    public static Block machine;
    public static Block machineT2;
    public static Block creeperEgg;
    public static Block marsCobblestoneStairs;
    public static Block marsBricksStairs;
    public static Block bossSpawner;

    public static void initBlocks()
    {
        MarsBlocks.marsBlock = new BlockBasicMars("mars");
        MarsBlocks.vine = new BlockCavernousVine("cavern_vines");
        MarsBlocks.rock = new BlockSlimelingEgg("slimeling_egg");
        MarsBlocks.treasureChestTier2 = new BlockTier2TreasureChest("treasure_t2");
        MarsBlocks.machine = new BlockMachineMars("mars_machine");
        MarsBlocks.machineT2 = new BlockMachineMarsT2("mars_machine_t2");
        MarsBlocks.creeperEgg = new BlockCreeperEgg("creeper_egg");
        MarsBlocks.bossSpawner = new BlockBossSpawnerMars("boss_spawner_mars");
        MarsBlocks.marsCobblestoneStairs =
            new BlockStairsGC(Constants.MOD_ID_PLANETS, "mars_stairs_cobblestone", marsBlock.defaultBlockState().setValue(BlockBasicMars.BASIC_TYPE, BlockBasicMars.EnumBlockBasic.COBBLESTONE), 1.5F, 0);
        MarsBlocks.marsBricksStairs =
            new BlockStairsGC(Constants.MOD_ID_PLANETS, "mars_stairs_brick", marsBlock.defaultBlockState().setValue(BlockBasicMars.BASIC_TYPE, BlockBasicMars.EnumBlockBasic.DUNGEON_BRICK), 4.0F, 0);

        GCBlocks.hiddenBlocks.add(MarsBlocks.bossSpawner);

        MarsBlocks.registerBlocks();
    }

    public static void registerBlock(Block block, Class<? extends BlockItem> itemClass)
    {
        GCBlocks.register(Constants.MOD_ID_PLANETS, block, itemClass);
    }

    public static void registerBlocks()
    {
        registerBlock(MarsBlocks.treasureChestTier2, ItemBlockDesc.class);
        registerBlock(MarsBlocks.marsBlock, ItemBlockMars.class);
        registerBlock(MarsBlocks.vine, ItemBlockDesc.class);
        registerBlock(MarsBlocks.rock, ItemBlockEgg.class);
        registerBlock(MarsBlocks.creeperEgg, ItemBlockDesc.class);
        registerBlock(MarsBlocks.machine, ItemBlockMachine.class);
        registerBlock(MarsBlocks.machineT2, ItemBlockMachine.class);
        registerBlock(MarsBlocks.bossSpawner, ItemBlockGC.class);
        registerBlock(MarsBlocks.marsCobblestoneStairs, ItemBlockGC.class);
        registerBlock(MarsBlocks.marsBricksStairs, ItemBlockGC.class);
    }

    public static void oreDictRegistration()
    {
        RecipeItemTags.registerOre("oreCopper", new ItemStack(MarsBlocks.marsBlock, 1));
        RecipeItemTags.registerOre("oreTin", GCItemData.fromLegacyMetadata(MarsBlocks.marsBlock, 1, 1));
        RecipeItemTags.registerOre("oreIron", GCItemData.fromLegacyMetadata(MarsBlocks.marsBlock, 1, 3));
        RecipeItemTags.registerOre("oreDesh", GCItemData.fromLegacyMetadata(MarsBlocks.marsBlock, 1, 2));
        RecipeItemTags.registerOre("blockDesh", GCItemData.fromLegacyMetadata(MarsBlocks.marsBlock, 1, 8));
    }
}
