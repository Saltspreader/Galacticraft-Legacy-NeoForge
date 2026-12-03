/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;
import net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.core.blocks.BlockAirLockFrame;
import micdoodle8.mods.galacticraft.core.blocks.BlockAirLockWall;
import micdoodle8.mods.galacticraft.core.blocks.BlockAluminumWire;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasic;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon.EnumBlockBasicMoon;
import micdoodle8.mods.galacticraft.core.blocks.BlockBossSpawner;
import micdoodle8.mods.galacticraft.core.blocks.BlockBreathableAir;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightAir;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightBreathableAir;
import micdoodle8.mods.galacticraft.core.blocks.BlockBrightLamp;
import micdoodle8.mods.galacticraft.core.blocks.BlockCargoLoader;
import micdoodle8.mods.galacticraft.core.blocks.BlockCheese;
import micdoodle8.mods.galacticraft.core.blocks.BlockCompactNasaWorkbench;
import micdoodle8.mods.galacticraft.core.blocks.BlockConcealedDetector;
import micdoodle8.mods.galacticraft.core.blocks.BlockConcealedRedstone;
import micdoodle8.mods.galacticraft.core.blocks.BlockConcealedRepeater;
import micdoodle8.mods.galacticraft.core.blocks.BlockCrafting;
import micdoodle8.mods.galacticraft.core.blocks.BlockDish;
import micdoodle8.mods.galacticraft.core.blocks.BlockDoubleSlabGC;
import micdoodle8.mods.galacticraft.core.blocks.BlockEmergencyBox;
import micdoodle8.mods.galacticraft.core.blocks.BlockEnclosed;
import micdoodle8.mods.galacticraft.core.blocks.BlockFallenMeteor;
import micdoodle8.mods.galacticraft.core.blocks.BlockFluidPipe;
import micdoodle8.mods.galacticraft.core.blocks.BlockFluidTank;
import micdoodle8.mods.galacticraft.core.blocks.BlockFuelLoader;
import micdoodle8.mods.galacticraft.core.blocks.BlockGlowstoneTorch;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPad;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPadFull;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine3;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine4;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockNasaWorkbench;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenCollector;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenCompressor;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenDetector;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenDistributor;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenSealer;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.blocks.BlockParaChest;
import micdoodle8.mods.galacticraft.core.blocks.BlockPlatform;
import micdoodle8.mods.galacticraft.core.blocks.BlockRefinery;
import micdoodle8.mods.galacticraft.core.blocks.BlockScreen;
import micdoodle8.mods.galacticraft.core.blocks.BlockSlabGC;
import micdoodle8.mods.galacticraft.core.blocks.BlockSolar;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass.GlassFrame;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass.GlassType;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceStationBase;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpinThruster;
import micdoodle8.mods.galacticraft.core.blocks.BlockStairsGC;
import micdoodle8.mods.galacticraft.core.blocks.BlockTelemetry;
import micdoodle8.mods.galacticraft.core.blocks.BlockTier1TreasureChest;
import micdoodle8.mods.galacticraft.core.blocks.BlockUnlitTorch;
import micdoodle8.mods.galacticraft.core.blocks.BlockWallGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockAirLock;
import micdoodle8.mods.galacticraft.core.items.ItemBlockAluminumWire;
import micdoodle8.mods.galacticraft.core.items.ItemBlockArclamp;
import micdoodle8.mods.galacticraft.core.items.ItemBlockBase;
import micdoodle8.mods.galacticraft.core.items.ItemBlockCargoLoader;
import micdoodle8.mods.galacticraft.core.items.ItemBlockCheese;
import micdoodle8.mods.galacticraft.core.items.ItemBlockCreativeGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockDesc;
import micdoodle8.mods.galacticraft.core.items.ItemBlockEmergencyBox;
import micdoodle8.mods.galacticraft.core.items.ItemBlockEnclosed;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockGlassGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockLandingPad;
import micdoodle8.mods.galacticraft.core.items.ItemBlockMachine;
import micdoodle8.mods.galacticraft.core.items.ItemBlockMoon;
import micdoodle8.mods.galacticraft.core.items.ItemBlockNasaWorkbench;
import micdoodle8.mods.galacticraft.core.items.ItemBlockOxygenCompressor;
import micdoodle8.mods.galacticraft.core.items.ItemBlockPanel;
import micdoodle8.mods.galacticraft.core.items.ItemBlockSlabGC;
import micdoodle8.mods.galacticraft.core.items.ItemBlockSolar;
import micdoodle8.mods.galacticraft.core.items.ItemBlockThruster;
import micdoodle8.mods.galacticraft.core.items.ItemBlockWallGC;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import com.google.common.collect.ObjectArrays;

public class GCBlocks
{
    //@noformat
    public static final ArrayList<Block> hiddenBlocks = new ArrayList<>();

    public static Block breatheableAir;
    public static Block brightAir;
    public static Block brightBreatheableAir;
    public static Block brightLamp;
    public static Block treasureChestTier1;
    public static Block landingPad;
    public static Block unlitTorch;
    public static Block unlitTorchLit;
    public static Block oxygenDistributor;
    public static Block oxygenPipe;
    public static Block oxygenPipePull;
    public static Block oxygenCollector;
    public static Block oxygenCompressor;
    public static Block oxygenSealer;
    public static Block oxygenDetector;
    public static Block nasaWorkbench;
    public static Block compactNasaWorkbench;
    public static Block fallenMeteor;
    public static Block basicBlock;
    public static Block airLockFrame;
    public static Block airLockSeal;
    public static BlockSpaceGlass spaceGlassClear;
    public static BlockSpaceGlass spaceGlassVanilla;
    public static BlockSpaceGlass spaceGlassStrong;
    public static BlockSpaceGlass spaceGlassTinClear;
    public static BlockSpaceGlass spaceGlassTinVanilla;
    public static BlockSpaceGlass spaceGlassTinStrong;
    public static Block crafting;
    public static Block refinery;
    public static Block fuelLoader;
    public static Block landingPadFull;
    public static Block spaceStationBase;
    public static Block fakeBlock;
    public static Block sealableBlock;
    public static Block cargoLoader;
    public static Block parachest;
    public static Block solarPanel;
    public static Block radioTelescope;
    public static Block machineBase;
    public static Block machineBase2;
    public static Block machineBase3;
    public static Block machineBase4;
    public static Block machineTiered;
    public static Block aluminumWire;
    public static Block panelLighting;
    public static Block glowstoneTorch;
    public static Block blockMoon;
    public static Block cheeseBlock;
    public static Block spinThruster;
    public static Block screen;
    public static Block telemetry;
    public static Block fluidTank;
    public static Block bossSpawner;
    public static Block slabGCHalf;
    public static Block slabGCDouble;
    public static Block tinStairs1;
    public static Block tinStairs2;
    public static Block moonStoneStairs;
    public static Block moonBricksStairs;
    public static Block wallGC;
    public static Block concealedRedstone;
    public static Block concealedRepeater_Powered;
    public static Block concealedRepeater_Unpowered;
    public static Block concealedDetector;
    private static final DeferredRegister<Block> MACHINE_BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Item> MACHINE_ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_CORE);
    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockPlatform> PLATFORM =
        MACHINE_BLOCKS.register("platform", () -> {
            BlockPlatform block = new BlockPlatform("platform");
            platform = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockDish> RADIO_TELESCOPE =
        MACHINE_BLOCKS.register("dishbase", () -> {
            BlockDish block = new BlockDish("dishbase");
            radioTelescope = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockBrightLamp> ARCLAMP =
        MACHINE_BLOCKS.register("arclamp", () -> {
            BlockBrightLamp block = new BlockBrightLamp("arclamp");
            brightLamp = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockPanelLighting> PANEL_LIGHT =
        MACHINE_BLOCKS.register("panel_lighting", () -> {
            BlockPanelLighting block = new BlockPanelLighting("panel_lighting");
            panelLighting = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockScreen> VIEW_SCREEN =
        MACHINE_BLOCKS.register("view_screen", () -> {
            BlockScreen block = new BlockScreen("view_screen");
            screen = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockTelemetry> TELEMETRY =
        MACHINE_BLOCKS.register("telemetry", () -> {
            BlockTelemetry block = new BlockTelemetry("telemetry");
            telemetry = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockFallenMeteor> FALLEN_METEOR =
        MACHINE_BLOCKS.register("fallen_meteor", () -> {
            BlockFallenMeteor block = new BlockFallenMeteor("fallen_meteor");
            fallenMeteor = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockNasaWorkbench> NASA_WORKBENCH =
        MACHINE_BLOCKS.register("rocket_workbench", () -> {
            BlockNasaWorkbench block = new BlockNasaWorkbench("rocket_workbench");
            nasaWorkbench = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockCompactNasaWorkbench> COMPACT_NASA_WORKBENCH =
        MACHINE_BLOCKS.register("compact_workbench", () -> {
            BlockCompactNasaWorkbench block = new BlockCompactNasaWorkbench("compact_workbench");
            compactNasaWorkbench = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockOxygenDetector> OXYGEN_DETECTOR =
        MACHINE_BLOCKS.register("oxygen_detector", () -> {
            BlockOxygenDetector block = new BlockOxygenDetector("oxygen_detector");
            oxygenDetector = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockSpaceStationBase> SPACE_STATION_BASE =
        MACHINE_BLOCKS.register("space_station_base", () -> {
            BlockSpaceStationBase block = new BlockSpaceStationBase("space_station_base");
            spaceStationBase = block;
            hiddenBlocks.add(block);
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockMulti> MULTIBLOCK_PART =
        MACHINE_BLOCKS.register("block_multi", () -> {
            BlockMulti block = new BlockMulti("block_multi");
            fakeBlock = block;
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockUnlitTorch> SPACE_TORCH_UNLIT =
        MACHINE_BLOCKS.register("unlit_torch", () -> {
            BlockUnlitTorch block = new BlockUnlitTorch(false, "unlit_torch");
            unlitTorch = block;
            hiddenBlocks.add(block);
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockUnlitTorch> SPACE_TORCH_LIT =
        MACHINE_BLOCKS.register("unlit_torch_lit", () -> {
            BlockUnlitTorch block = new BlockUnlitTorch(true, "unlit_torch_lit");
            unlitTorchLit = block;
            hiddenBlocks.add(block);
            return block;
        });

    public static final net.neoforged.neoforge.registries.DeferredHolder<Block, BlockGlowstoneTorch> GLOWSTONE_TORCH =
        MACHINE_BLOCKS.register("glowstone_torch", () -> {
            BlockGlowstoneTorch block = new BlockGlowstoneTorch("glowstone_torch");
            glowstoneTorch = block;
            return block;
        });

    static
    {
        var key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "platform"));
        MACHINE_ITEMS.register("platform", () -> new ItemBlockDesc(PLATFORM.get(), new Item.Properties().setId(key)));
        var dishKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "dishbase"));
        MACHINE_ITEMS.register("dishbase", () -> new ItemBlockGC(RADIO_TELESCOPE.get(), new Item.Properties().setId(dishKey)));
        var lampKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "arclamp"));
        MACHINE_ITEMS.register("arclamp", () -> new ItemBlockArclamp(ARCLAMP.get(), new Item.Properties().setId(lampKey)));
        var panelKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "panel_lighting"));
        MACHINE_ITEMS.register("panel_lighting", () -> new ItemBlockPanel(PANEL_LIGHT.get(), new Item.Properties().setId(panelKey)));
        var screenKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "view_screen"));
        MACHINE_ITEMS.register("view_screen", () -> new ItemBlockDesc(VIEW_SCREEN.get(), new Item.Properties().setId(screenKey)));
        var unlitTorchKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "unlit_torch"));
        MACHINE_ITEMS.register("unlit_torch", () -> new ItemBlockGC(SPACE_TORCH_UNLIT.get(), new Item.Properties().setId(unlitTorchKey)));
        var unlitTorchLitKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "unlit_torch_lit"));
        MACHINE_ITEMS.register("unlit_torch_lit", () -> new ItemBlockGC(SPACE_TORCH_LIT.get(), new Item.Properties().setId(unlitTorchLitKey)));
        var glowstoneTorchKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "glowstone_torch"));
        MACHINE_ITEMS.register("glowstone_torch", () -> new ItemBlockDesc(GLOWSTONE_TORCH.get(), new Item.Properties().setId(glowstoneTorchKey)));
        var oxygenDetectorKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "oxygen_detector"));
        MACHINE_ITEMS.register("oxygen_detector", () -> new ItemBlockDesc(OXYGEN_DETECTOR.get(), new Item.Properties().setId(oxygenDetectorKey)));
        var spaceStationBaseKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "space_station_base"));
        MACHINE_ITEMS.register("space_station_base", () -> new ItemBlockGC(SPACE_STATION_BASE.get(), new Item.Properties().setId(spaceStationBaseKey)));
        var compactKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "compact_workbench"));
        MACHINE_ITEMS.register("compact_workbench", () -> new ItemBlockDesc(COMPACT_NASA_WORKBENCH.get(), new Item.Properties().setId(compactKey)));
        var workbenchKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "rocket_workbench"));
        MACHINE_ITEMS.register("rocket_workbench", () -> new ItemBlockNasaWorkbench(NASA_WORKBENCH.get(), new Item.Properties().setId(workbenchKey)));
        var meteorKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "fallen_meteor"));
        MACHINE_ITEMS.register("fallen_meteor", () -> new ItemBlockDesc(FALLEN_METEOR.get(), new Item.Properties().setId(meteorKey)));
        var telemetryKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "telemetry"));
        MACHINE_ITEMS.register("telemetry", () -> new ItemBlockDesc(TELEMETRY.get(), new Item.Properties().setId(telemetryKey)));
    }

    public static void registerMachines(IEventBus modBus)
    {
        MACHINE_BLOCKS.register(modBus);
        MACHINE_ITEMS.register(modBus);
    }

    public static Block platform;
    public static Block emergencyBox;
    // @format


    public static ArrayList<Block>                              otherModTorchesLit   = new ArrayList<>();
    public static ArrayList<Block>                              otherModTorchesUnlit = new ArrayList<>();

    public static HashMap<Block, Block>                         itemChanges          = new HashMap<>(4, 1.0F);

    public static void initBlocks()
    {
        GCBlocks.breatheableAir = new BlockBreathableAir("breatheable_air");
        GCBlocks.brightAir = new BlockBrightAir("bright_air");
        GCBlocks.brightBreatheableAir = new BlockBrightBreathableAir("bright_breathable_air");
        GCBlocks.treasureChestTier1 = new BlockTier1TreasureChest("treasure_chest");
        GCBlocks.landingPad = new BlockLandingPad("landing_pad");
        GCBlocks.landingPadFull = new BlockLandingPadFull("landing_pad_full");
        GCBlocks.oxygenDistributor = new BlockOxygenDistributor("distributor");
        GCBlocks.oxygenPipe = new BlockFluidPipe("fluid_pipe", BlockFluidPipe.EnumPipeMode.NORMAL);
        GCBlocks.oxygenPipePull = new BlockFluidPipe("fluid_pipe_pull", BlockFluidPipe.EnumPipeMode.PULL);
        GCBlocks.oxygenCollector = new BlockOxygenCollector("collector");
        GCBlocks.basicBlock = new BlockBasic("basic_block_core");
        GCBlocks.airLockFrame = new BlockAirLockFrame("air_lock_frame");
        GCBlocks.airLockSeal = new BlockAirLockWall("air_lock_seal");
        // These glass types have to be registered as 6 separate blocks, 
        //   - (a) to allow different coloring of each one and 
        //   - (b) because the Forge
        // MultiLayer custom model does not allow for different textures to be set for different variants
        GCBlocks.spaceGlassVanilla = new BlockSpaceGlass("space_glass_vanilla", GlassType.VANILLA, GlassFrame.PLAIN, null);
        GCBlocks.spaceGlassClear = new BlockSpaceGlass("space_glass_clear", GlassType.CLEAR, GlassFrame.PLAIN, null);
        GCBlocks.spaceGlassStrong = new BlockSpaceGlass("space_glass_strong", GlassType.STRONG, GlassFrame.PLAIN, null);
        GCBlocks.spaceGlassTinVanilla = new BlockSpaceGlass("space_glass_vanilla_tin", GlassType.VANILLA, GlassFrame.TIN_DECO, GCBlocks.spaceGlassVanilla);
        GCBlocks.spaceGlassTinClear = new BlockSpaceGlass("space_glass_clear_tin", GlassType.CLEAR, GlassFrame.TIN_DECO, GCBlocks.spaceGlassClear);
        GCBlocks.spaceGlassTinStrong = new BlockSpaceGlass("space_glass_strong_tin", GlassType.STRONG, GlassFrame.TIN_DECO, GCBlocks.spaceGlassStrong);
        GCBlocks.crafting = new BlockCrafting("magnetic_table");
        GCBlocks.refinery = new BlockRefinery("refinery");
        GCBlocks.oxygenCompressor = new BlockOxygenCompressor(false, "oxygen_compressor");
        GCBlocks.fuelLoader = new BlockFuelLoader("fuel_loader");
        GCBlocks.oxygenSealer = new BlockOxygenSealer("sealer");
        GCBlocks.sealableBlock = new BlockEnclosed("enclosed");
        GCBlocks.cargoLoader = new BlockCargoLoader("cargo");
        GCBlocks.parachest = new BlockParaChest("parachest");
        GCBlocks.solarPanel = new BlockSolar("solar");
        GCBlocks.machineBase = new BlockMachine("machine");
        GCBlocks.machineBase2 = new BlockMachine2("machine2");
        GCBlocks.machineBase3 = new BlockMachine3("machine3");
        GCBlocks.machineBase4 = new BlockMachine4("machine4");
        GCBlocks.machineTiered = new BlockMachineTiered("machine_tiered");
        GCBlocks.aluminumWire = new BlockAluminumWire("aluminum_wire");
        GCBlocks.blockMoon = new BlockBasicMoon("basic_block_moon");
        GCBlocks.cheeseBlock = new BlockCheese("cheese");
        GCBlocks.spinThruster = new BlockSpinThruster("spin_thruster");
        GCBlocks.fluidTank = new BlockFluidTank("fluid_tank");
        GCBlocks.bossSpawner = new BlockBossSpawner("boss_spawner");
        GCBlocks.slabGCHalf = new BlockSlabGC("slab_gc_half");
        GCBlocks.slabGCDouble = new BlockDoubleSlabGC("slab_gc_double");
        GCBlocks.tinStairs1 = new BlockStairsGC(Constants.MOD_ID_CORE, "tin_stairs_1", basicBlock.defaultBlockState().setValue(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_0), 2.0F, 1);
        GCBlocks.tinStairs2 = new BlockStairsGC(Constants.MOD_ID_CORE, "tin_stairs_2", basicBlock.defaultBlockState().setValue(BlockBasic.BASIC_TYPE, BlockBasic.EnumBlockBasic.ALUMINUM_DECORATION_BLOCK_1), 2.0F, 0);
        GCBlocks.moonStoneStairs = new BlockStairsGC(Constants.MOD_ID_CORE, "moon_stairs_stone", blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_STONE), 1.5F, 1);
        GCBlocks.moonBricksStairs = new BlockStairsGC(Constants.MOD_ID_CORE, "moon_stairs_brick", blockMoon.defaultBlockState().setValue(BlockBasicMoon.BASIC_TYPE_MOON, BlockBasicMoon.EnumBlockBasicMoon.MOON_DUNGEON_BRICK), 4.0F, 3);
        GCBlocks.wallGC = new BlockWallGC("wall_gc");
        GCBlocks.concealedRedstone = new BlockConcealedRedstone("concealed_redstone");
        GCBlocks.concealedRepeater_Powered = new BlockConcealedRepeater("concealed_repeater_pow", true);
        GCBlocks.concealedRepeater_Unpowered = new BlockConcealedRepeater("concealed_repeater", false);
        GCBlocks.concealedDetector = new BlockConcealedDetector("concealed_detector");
        GCBlocks.emergencyBox = new BlockEmergencyBox("emergency_box");

        // Hide certain items from NEI
        GCBlocks.hiddenBlocks.add(GCBlocks.airLockSeal);
        GCBlocks.hiddenBlocks.add(GCBlocks.oxygenPipePull);
        GCBlocks.hiddenBlocks.add(GCBlocks.landingPadFull);
        GCBlocks.hiddenBlocks.add(GCBlocks.bossSpawner);
        GCBlocks.hiddenBlocks.add(GCBlocks.slabGCDouble);
        GCBlocks.hiddenBlocks.add(GCBlocks.concealedRepeater_Powered);

        // Register blocks before register ores, so that the ItemStack picks up
        // the correct item
        GCBlocks.registerBlocks();
    }

    public static void oreDictRegistrations()
    {
        RecipeItemTags.registerOre("oreCopper", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 5));
        RecipeItemTags.registerOre("oreCopper", new ItemStack(GCBlocks.blockMoon, 1));
        RecipeItemTags.registerOre("oreTin", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 6));
        RecipeItemTags.registerOre("oreTin", GCItemData.fromLegacyMetadata(GCBlocks.blockMoon, 1, 1));
        RecipeItemTags.registerOre("oreAluminum", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 7));
        RecipeItemTags.registerOre("oreAluminium", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 7));
        RecipeItemTags.registerOre("oreNaturalAluminum", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 7));
        RecipeItemTags.registerOre("oreSilicon", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 8));
        RecipeItemTags.registerOre("oreCheese", GCItemData.fromLegacyMetadata(GCBlocks.blockMoon, 1, 2));

        RecipeItemTags.registerOre("blockCopper", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 9));
        RecipeItemTags.registerOre("blockTin", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 10));
        RecipeItemTags.registerOre("blockAluminum", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 11));
        RecipeItemTags.registerOre("blockAluminium", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 11));
        RecipeItemTags.registerOre("blockSilicon", GCItemData.fromLegacyMetadata(GCBlocks.basicBlock, 1, 13));

        RecipeItemTags.registerOre("turfMoon", GCItemData.fromLegacyMetadata(GCBlocks.blockMoon, 1, EnumBlockBasicMoon.MOON_TURF.getMeta()));
    }

    public static void doOtherModsTorches()
    {
        BlockUnlitTorch torch;
        BlockUnlitTorch torchLit;

        if (CompatibilityManager.isTConstructLoaded)
        {
            Block modTorch = null;
            try
            {
                // tconstruct.world.TinkerWorld.stoneTorch
                Class<?> clazz = Class.forName("slimeknights.tconstruct.gadgets.TinkerGadgets");
                modTorch = (Block) clazz.getDeclaredField("stoneTorch").get(null);
            } catch (Exception e)
            {
                e.printStackTrace();
            }

            if (modTorch != null)
            {
                torch = new BlockUnlitTorch(false, "unlit_torch_stone");
                torchLit = new BlockUnlitTorch(true, "unlit_torch_stone_lit");
                GCBlocks.hiddenBlocks.add(torch);
                GCBlocks.hiddenBlocks.add(torchLit);
                GCBlocks.otherModTorchesUnlit.add(torch);
                GCBlocks.otherModTorchesLit.add(torchLit);
                registerBlock(torch, ItemBlockGC.class);
                registerBlock(torchLit, ItemBlockGC.class);
                BlockUnlitTorch.register(torch, torchLit, modTorch);
                GalacticraftCore.logger.info("Galacticraft: activating Tinker's Construct compatibility.");
            }
        }
    }

    public static void register(String modid, Block block, Class<? extends BlockItem> itemClass, Object... itemCtorArgs)
    {
        String name = GCItemData.legacyBlockKey(block).substring("tile.".length());
        Identifier id = Identifier.fromNamespaceAndPath(modid, name);
        GCCoreUtil.registerGalacticraftBlock(id, block);

        if (itemClass == null)
        {
            return;
        }

        blockItemRegistrations.add(() -> registerBlockItem(id, block, itemClass, itemCtorArgs));
    }

    private static final ArrayList<Runnable> blockItemRegistrations = new ArrayList<>();

    static void registerBlockItems()
    {
        blockItemRegistrations.forEach(Runnable::run);
        blockItemRegistrations.clear();
    }

    private static void registerBlockItem(Identifier id, Block block, Class<? extends BlockItem> itemClass, Object[] itemCtorArgs)
    {
        Item.Properties properties = new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, id))
            .useBlockDescriptionPrefix();
        Class<?>[] parameterTypes = new Class<?>[itemCtorArgs.length + 2];
        parameterTypes[0] = Block.class;
        parameterTypes[1] = Item.Properties.class;
        for (int index = 0; index < itemCtorArgs.length; index++)
        {
            parameterTypes[index + 2] = itemCtorArgs[index].getClass();
        }
        try
        {
            Constructor<? extends BlockItem> constructor = itemClass.getConstructor(parameterTypes);
            Object[] arguments = ObjectArrays.concat(new Object[] { block, properties }, itemCtorArgs, Object.class);
            GCCoreUtil.registerGalacticraftItem(id, constructor.newInstance(arguments));
        }
        catch (ReflectiveOperationException exception)
        {
            throw new IllegalStateException("Could not construct block item " + id, exception);
        }
    }

    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("Use Your Own Registry")
    public static void registerBlock(Block block, Class<? extends BlockItem> itemClass, Object... itemCtorArgs)
    {
        register(Constants.MOD_ID_CORE, block, itemClass, itemCtorArgs);
    }

    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("Use Your Own Registry")
    public static void registerBlocks(RegisterHelper<Block> registry)
    {
        GCCoreUtil.registerQueuedBlocks(registry);

    }

    private static void registerBlock(Block block, Class<? extends BlockItem> itemClass)
    {
        register(Constants.MOD_ID_CORE, block, itemClass);
    }

    public static void registerBlocks()
    {
        registerBlock(GCBlocks.landingPad, ItemBlockLandingPad.class);
        registerBlock(GCBlocks.landingPadFull, ItemBlockGC.class);
        registerBlock(GCBlocks.breatheableAir, null);
        registerBlock(GCBlocks.brightAir, null);
        registerBlock(GCBlocks.brightBreatheableAir, null);
        registerBlock(GCBlocks.oxygenDistributor, ItemBlockDesc.class);
        registerBlock(GCBlocks.oxygenCollector, ItemBlockDesc.class);
        registerBlock(GCBlocks.oxygenCompressor, ItemBlockOxygenCompressor.class);
        registerBlock(GCBlocks.oxygenSealer, ItemBlockDesc.class);
        registerBlock(GCBlocks.aluminumWire, ItemBlockAluminumWire.class);
        registerBlock(GCBlocks.oxygenPipe, ItemBlockDesc.class);
        registerBlock(GCBlocks.oxygenPipePull, ItemBlockDesc.class);
        registerBlock(GCBlocks.refinery, ItemBlockDesc.class);
        registerBlock(GCBlocks.fuelLoader, ItemBlockDesc.class);
        registerBlock(GCBlocks.cargoLoader, ItemBlockCargoLoader.class);
        registerBlock(GCBlocks.basicBlock, ItemBlockBase.class);
        registerBlock(GCBlocks.airLockFrame, ItemBlockAirLock.class);
        registerBlock(GCBlocks.airLockSeal, ItemBlockGC.class);
        registerBlock(GCBlocks.spaceGlassClear, ItemBlockGlassGC.class);
        registerBlock(GCBlocks.spaceGlassVanilla, ItemBlockGlassGC.class);
        registerBlock(GCBlocks.spaceGlassStrong, ItemBlockGlassGC.class);
        registerBlock(GCBlocks.spaceGlassTinClear, null); // The corresponding item is already registered
        registerBlock(GCBlocks.spaceGlassTinVanilla, null); // The corresponding item is already registered
        registerBlock(GCBlocks.spaceGlassTinStrong, null); // The corresponding item is already registered
        registerBlock(GCBlocks.crafting, ItemBlockDesc.class);
        registerBlock(GCBlocks.sealableBlock, ItemBlockEnclosed.class);
        registerBlock(GCBlocks.parachest, ItemBlockDesc.class);
        registerBlock(GCBlocks.solarPanel, ItemBlockSolar.class);
        registerBlock(GCBlocks.machineBase, ItemBlockMachine.class);
        registerBlock(GCBlocks.machineBase2, ItemBlockMachine.class);
        registerBlock(GCBlocks.machineBase3, ItemBlockMachine.class);
        registerBlock(GCBlocks.machineTiered, ItemBlockMachine.class);
        registerBlock(GCBlocks.machineBase4, ItemBlockMachine.class);
        registerBlock(GCBlocks.blockMoon, ItemBlockMoon.class);
        registerBlock(GCBlocks.cheeseBlock, ItemBlockCheese.class);
        registerBlock(GCBlocks.spinThruster, ItemBlockThruster.class);
        registerBlock(GCBlocks.treasureChestTier1, ItemBlockDesc.class);
        registerBlock(GCBlocks.fluidTank, ItemBlockDesc.class);
        registerBlock(GCBlocks.bossSpawner, ItemBlockGC.class);
        registerBlock(GCBlocks.tinStairs1, ItemBlockGC.class);
        registerBlock(GCBlocks.tinStairs2, ItemBlockGC.class);
        registerBlock(GCBlocks.moonStoneStairs, ItemBlockGC.class);
        registerBlock(GCBlocks.moonBricksStairs, ItemBlockGC.class);
        registerBlock(GCBlocks.wallGC, ItemBlockWallGC.class);
        registerBlock(GCBlocks.slabGCHalf, ItemBlockSlabGC.class);
        registerBlock(GCBlocks.slabGCDouble, ItemBlockSlabGC.class);
        registerBlock(GCBlocks.concealedRedstone, ItemBlockGC.class);
        registerBlock(GCBlocks.concealedRepeater_Powered, ItemBlockGC.class);
        registerBlock(GCBlocks.concealedRepeater_Unpowered, ItemBlockGC.class);
        registerBlock(GCBlocks.concealedDetector, ItemBlockCreativeGC.class);
        registerBlock(GCBlocks.emergencyBox, ItemBlockEmergencyBox.class);
    }
}
