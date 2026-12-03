/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockLaser;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockBossSpawnerVenus;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockGeothermalGenerator;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockScorchedRock;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSolarArrayModule;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockSpout;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockTier3TreasureChest;
import micdoodle8.mods.galacticraft.planets.venus.blocks.BlockTorchWeb;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBlockBasicVenus;
import micdoodle8.mods.galacticraft.planets.venus.items.ItemBlockTorchWeb;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class VenusBlocks
{

    public static Block venusBlock;
    public static Block spout;
    public static Block bossSpawner;
    public static Block treasureChestTier3;
    public static Block torchWeb;
    public static Block geothermalGenerator;
    public static Block crashedProbe;
    public static Block scorchedRock;
    public static Block solarArrayModule;
    public static Block solarArrayController;
    public static Block laserTurret;

    public static void initBlocks()
    {
        VenusBlocks.venusBlock = new BlockBasicVenus("venus");
        VenusBlocks.spout = new BlockSpout("spout");
        VenusBlocks.bossSpawner = new BlockBossSpawnerVenus("boss_spawner_venus");
        VenusBlocks.treasureChestTier3 = new BlockTier3TreasureChest("treasure_t3");
        VenusBlocks.torchWeb = new BlockTorchWeb("web_torch");
        VenusBlocks.geothermalGenerator = new BlockGeothermalGenerator("geothermal_generator");
        VenusBlocks.crashedProbe = new BlockCrashedProbe("crashed_probe");
        VenusBlocks.scorchedRock = new BlockScorchedRock("venus_rock_scorched");
        VenusBlocks.solarArrayModule = new BlockSolarArrayModule("solar_array_module");
        VenusBlocks.solarArrayController = new BlockSolarArrayController("solar_array_controller");
        VenusBlocks.laserTurret = new BlockLaserTurret("laser_turret");

        GCBlocks.hiddenBlocks.add(VenusBlocks.bossSpawner);

        VenusBlocks.registerBlocks();
    }

    public static void registerBlock(Block block, Class<? extends BlockItem> itemClass)
    {
        GCBlocks.register(Constants.MOD_ID_PLANETS, block, itemClass);
    }

    public static void registerBlocks()
    {
        registerBlock(VenusBlocks.venusBlock, ItemBlockBasicVenus.class);
        registerBlock(VenusBlocks.spout, ItemBlockGC.class);
        registerBlock(VenusBlocks.bossSpawner, ItemBlockGC.class);
        registerBlock(VenusBlocks.treasureChestTier3, ItemBlockDesc.class);
        registerBlock(VenusBlocks.torchWeb, ItemBlockTorchWeb.class);
        registerBlock(VenusBlocks.geothermalGenerator, ItemBlockDesc.class);
        registerBlock(VenusBlocks.crashedProbe, ItemBlockDesc.class);
        registerBlock(VenusBlocks.scorchedRock, ItemBlockGC.class);
        registerBlock(VenusBlocks.solarArrayModule, ItemBlockDesc.class);
        registerBlock(VenusBlocks.solarArrayController, ItemBlockDesc.class);
        registerBlock(VenusBlocks.laserTurret, ItemBlockLaser.class);
    }

    public static void oreDictRegistration()
    {
        RecipeItemTags.registerOre("oreCopper", BlockBasicVenus.EnumBlockBasicVenus.ORE_COPPER.getItemStack());
        RecipeItemTags.registerOre("oreTin", BlockBasicVenus.EnumBlockBasicVenus.ORE_TIN.getItemStack());
        RecipeItemTags.registerOre("oreAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
        RecipeItemTags.registerOre("oreAluminium", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
        RecipeItemTags.registerOre("oreNaturalAluminum", BlockBasicVenus.EnumBlockBasicVenus.ORE_ALUMINUM.getItemStack());
        RecipeItemTags.registerOre("oreQuartz", BlockBasicVenus.EnumBlockBasicVenus.ORE_QUARTZ.getItemStack());
        RecipeItemTags.registerOre("oreLead", BlockBasicVenus.EnumBlockBasicVenus.ORE_GALENA.getItemStack());
        RecipeItemTags.registerOre("oreSilicon", BlockBasicVenus.EnumBlockBasicVenus.ORE_SILICON.getItemStack());
        RecipeItemTags.registerOre("oreSolar", BlockBasicVenus.EnumBlockBasicVenus.ORE_SOLAR_DUST.getItemStack());

        RecipeItemTags.registerOre("blockLead", BlockBasicVenus.EnumBlockBasicVenus.LEAD_BLOCK.getItemStack());
    }
}
