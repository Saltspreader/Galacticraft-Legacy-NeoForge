/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemBlockWalkway;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class AsteroidBlocks
{

    public static Block blockWalkway;
    public static Block blockBasic;
    // public static Block machineFrame;
    public static Block blockDenseIce;
    private static final DeferredRegister<Block> MACHINE_BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_PLANETS);
    private static final DeferredRegister<Item> MACHINE_ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_PLANETS);
    public static final RegistryObject<BlockMinerBase> MINER_BASE = MACHINE_BLOCKS.register("miner_base", () -> new BlockMinerBase("miner_base"));
    public static final RegistryObject<BlockMinerBaseFull> MINER_BASE_FULL = MACHINE_BLOCKS.register("miner_base_full", () -> new BlockMinerBaseFull("miner_base_full"));

    public static final RegistryObject<BlockBeamReceiver> BEAM_RECEIVER = MACHINE_BLOCKS.register("beam_receiver", () -> new BlockBeamReceiver("beam_receiver"));

    public static final RegistryObject<BlockBeamReflector> BEAM_REFLECTOR = MACHINE_BLOCKS.register("beam_reflector", () -> new BlockBeamReflector("beam_reflector"));

    public static final RegistryObject<BlockShortRangeTelepad> TELEPAD = MACHINE_BLOCKS.register("telepad_short", () -> new BlockShortRangeTelepad("telepad_short"));

    public static final RegistryObject<BlockTelepadFake> TELEPAD_PART = MACHINE_BLOCKS.register("telepad_fake", () -> new BlockTelepadFake("telepad_fake"));

    static
    {
        var telepadKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "telepad_short"));
        MACHINE_ITEMS.register("telepad_short", () -> new ItemBlockShortRangeTelepad(TELEPAD.get(), new Item.Properties().setId(telepadKey)));
        var receiverKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "beam_receiver"));
        MACHINE_ITEMS.register("beam_receiver", () -> new ItemBlockDesc(BEAM_RECEIVER.get(), new Item.Properties().setId(receiverKey)));
        var reflectorKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "beam_reflector"));
        MACHINE_ITEMS.register("beam_reflector", () -> new ItemBlockDesc(BEAM_REFLECTOR.get(), new Item.Properties().setId(reflectorKey)));
        var itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "miner_base"));
        MACHINE_ITEMS.register("miner_base", () -> new ItemBlockDesc(MINER_BASE.get(), new Item.Properties().setId(itemKey)));
    }

    public static void registerMachines(FMLJavaModLoadingContext context)
    {
        MACHINE_BLOCKS.register(context.getModBusGroup());
        MACHINE_ITEMS.register(context.getModBusGroup());
    }
    public static Block spaceWart;

    public static void initBlocks()
    {
        AsteroidBlocks.blockWalkway = new BlockWalkway("walkway");
        AsteroidBlocks.blockBasic = new BlockBasicAsteroids("asteroids_block");
        AsteroidBlocks.blockDenseIce = new BlockIceAsteroids("dense_ice");
        AsteroidBlocks.spaceWart = new BlockSpaceWart("spacewart");
    }

    public static void registerBlock(Block block, Class<? extends BlockItem> itemClass)
    {
        GCBlocks.register(Constants.MOD_ID_PLANETS, block, itemClass);
    }

    public static void registerBlocks()
    {
        registerBlock(AsteroidBlocks.blockBasic, ItemBlockAsteroids.class);
        registerBlock(AsteroidBlocks.blockWalkway, ItemBlockWalkway.class);
        registerBlock(AsteroidBlocks.blockDenseIce, ItemBlockGC.class);
        registerBlock(AsteroidBlocks.spaceWart, null);
    }

    public static void oreDictRegistration()
    {
        RecipeItemTags.registerOre("oreAluminum", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 3));
        RecipeItemTags.registerOre("oreAluminium", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 3));
        RecipeItemTags.registerOre("oreNaturalAluminum", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 3));
        RecipeItemTags.registerOre("oreIlmenite", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 4));
        RecipeItemTags.registerOre("oreIron", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 5));

        RecipeItemTags.registerOre("blockTitanium", GCItemData.fromLegacyMetadata(AsteroidBlocks.blockBasic, 1, 7));
    }
}
