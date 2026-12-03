package micdoodle8.mods.galacticraft.core;

import micdoodle8.mods.galacticraft.core.tile.TileEntityThruster;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWire;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAluminumWireSwitch;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDetector;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySpaceStationBase;
import micdoodle8.mods.galacticraft.core.tile.TileEntityNasaWorkbench;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCompactNasaWorkbench;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFallenMeteor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import micdoodle8.mods.galacticraft.core.tile.TileEntityArclamp;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityTelepadFake;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReflector;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReceiver;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBaseSingle;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySpout;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayModule;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityGeothermalGenerator;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCrafting;

import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;

import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;

import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;

import micdoodle8.mods.galacticraft.core.tile.TileEntityCircuitFabricator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDistributor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCollector;
import micdoodle8.mods.galacticraft.core.tile.TileEntityRefinery;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFuelLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoUnloader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoLoader;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityMethaneSynthesizer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityElectrolyzer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityBuggyFueler;
import micdoodle8.mods.galacticraft.core.tile.TileEntityBuggyFuelerSingle;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPadSingle;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEmergencyBox;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTreasureChestMars;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityTreasureChestVenus;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import java.util.Set;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityDungeonSpawnerMars;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityDungeonSpawnerVenus;

import micdoodle8.mods.galacticraft.core.tile.TileEntityPlayerDetector;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntitySlimelingEgg;
import micdoodle8.mods.galacticraft.core.tile.TileEntityParaChest;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GCBlockEntities
{
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID_CORE);

    public static final RegistryObject<BlockEntityType<TileEntityPlayerDetector>> PLAYER_DETECTOR =
        TYPES.register("gc_player_detector", () -> new BlockEntityType<>(TileEntityPlayerDetector::new,
            Set.of(GCBlocks.concealedDetector)));

    public static final RegistryObject<BlockEntityType<TileEntityTreasureChest>> TREASURE_CHEST =
        TYPES.register("gc_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChest::new, Set.of(GCBlocks.treasureChestTier1)));

    public static final RegistryObject<BlockEntityType<TileEntityParaChest>> PARACHEST =
        TYPES.register("gc_parachest_tile", () -> new BlockEntityType<>(TileEntityParaChest::new, Set.of(GCBlocks.parachest)));

    public static final RegistryObject<BlockEntityType<TileEntityMulti>> DUMMY_BLOCK =
        TYPES.register("gc_dummy_block", () -> new BlockEntityType<>(TileEntityMulti::new, Set.of(GCBlocks.MULTIBLOCK_PART.get())));

    public static final RegistryObject<BlockEntityType<TileEntityLandingPadSingle>> LANDING_PAD =
        TYPES.register("gc_landing_pad", () -> new BlockEntityType<>(TileEntityLandingPadSingle::new, Set.of(GCBlocks.landingPad)));

    public static final RegistryObject<BlockEntityType<TileEntityLandingPad>> FULL_LANDING_PAD =
        TYPES.register("gc_landing_pad_full", () -> new BlockEntityType<>(TileEntityLandingPad::new, Set.of(GCBlocks.landingPadFull)));

    public static final RegistryObject<BlockEntityType<TileEntityBuggyFuelerSingle>> BUGGY_PAD =
        TYPES.register("gc_buggy_fueler_single", () -> new BlockEntityType<>(TileEntityBuggyFuelerSingle::new, Set.of(GCBlocks.landingPad)));

    public static final RegistryObject<BlockEntityType<TileEntityBuggyFueler>> FULL_BUGGY_PAD =
        TYPES.register("gc_buggy_fueler", () -> new BlockEntityType<>(TileEntityBuggyFueler::new, Set.of(GCBlocks.landingPadFull)));

    public static final RegistryObject<BlockEntityType<TileEntityCargoLoader>> CARGO_LOADER =
        TYPES.register("gc_cargo_loader", () -> new BlockEntityType<>(TileEntityCargoLoader::new, Set.of(GCBlocks.cargoLoader)));

    public static final RegistryObject<BlockEntityType<TileEntityCargoUnloader>> CARGO_UNLOADER =
        TYPES.register("gc_cargo_unloader", () -> new BlockEntityType<>(TileEntityCargoUnloader::new, Set.of(GCBlocks.cargoLoader)));

    public static final RegistryObject<BlockEntityType<TileEntityFuelLoader>> FUEL_LOADER =
        TYPES.register("gc_fuel_loader", () -> new BlockEntityType<>(TileEntityFuelLoader::new, Set.of(GCBlocks.fuelLoader)));

    public static final RegistryObject<BlockEntityType<TileEntityRefinery>> REFINERY =
        TYPES.register("gc_refinery", () -> new BlockEntityType<>(TileEntityRefinery::new, Set.of(GCBlocks.refinery)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenCollector>> OXYGEN_COLLECTOR =
        TYPES.register("gc_air_collector", () -> new BlockEntityType<>(TileEntityOxygenCollector::new, Set.of(GCBlocks.oxygenCollector)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenDistributor>> OXYGEN_DISTRIBUTOR =
        TYPES.register("gc_air_distributor", () -> new BlockEntityType<>(TileEntityOxygenDistributor::new, Set.of(GCBlocks.oxygenDistributor)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenSealer>> OXYGEN_SEALER =
        TYPES.register("gc_air_sealer", () -> new BlockEntityType<>(TileEntityOxygenSealer::new, Set.of(GCBlocks.oxygenSealer)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenCompressor>> OXYGEN_COMPRESSOR =
        TYPES.register("gc_air_compressor", () -> new BlockEntityType<>(TileEntityOxygenCompressor::new, Set.of(GCBlocks.oxygenCompressor)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenDecompressor>> OXYGEN_DECOMPRESSOR =
        TYPES.register("gc_oxygen_decompressor", () -> new BlockEntityType<>(TileEntityOxygenDecompressor::new, Set.of(GCBlocks.oxygenCompressor)));

    public static final RegistryObject<BlockEntityType<TileEntityElectricFurnace>> ELECTRIC_FURNACE =
        TYPES.register("gc_electric_furnace", () -> new BlockEntityType<>(TileEntityElectricFurnace::new, Set.of(GCBlocks.machineTiered)));

    public static final RegistryObject<BlockEntityType<TileEntityEnergyStorageModule>> ENERGY_STORAGE_MODULE =
        TYPES.register("gc_energy_storage_module", () -> new BlockEntityType<>(TileEntityEnergyStorageModule::new, Set.of(GCBlocks.machineTiered)));

    public static final RegistryObject<BlockEntityType<TileEntityPainter>> PAINTER =
        TYPES.register("gc_painter", () -> new BlockEntityType<>(TileEntityPainter::new, Set.of(GCBlocks.machineBase3)));

    public static final RegistryObject<BlockEntityType<TileEntityCoalGenerator>> COAL_GENERATOR =
        TYPES.register("gc_coal_generator", () -> new BlockEntityType<>(TileEntityCoalGenerator::new, Set.of(GCBlocks.machineBase)));

    public static final RegistryObject<BlockEntityType<TileEntityIngotCompressor>> INGOT_COMPRESSOR =
        TYPES.register("gc_ingot_compressor", () -> new BlockEntityType<>(TileEntityIngotCompressor::new, Set.of(GCBlocks.machineBase)));

    public static final RegistryObject<BlockEntityType<TileEntityElectricIngotCompressor>> ELECTRIC_COMPRESSOR =
        TYPES.register("gc_electric_ingot_compressor", () -> new BlockEntityType<>(TileEntityElectricIngotCompressor::new,
            Set.of(GCBlocks.machineBase2, GCBlocks.machineBase4)));

    public static final RegistryObject<BlockEntityType<TileEntityDeconstructor>> DECONSTRUCTOR =
        TYPES.register("gc_deconstructor", () -> new BlockEntityType<>(TileEntityDeconstructor::new, Set.of(GCBlocks.machineBase2)));

    public static final RegistryObject<BlockEntityType<TileEntityCircuitFabricator>> CIRCUIT_FABRICATOR =
        TYPES.register("gc_circuit_fabricator", () -> new BlockEntityType<>(TileEntityCircuitFabricator::new, Set.of(GCBlocks.machineBase2)));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenStorageModule>> OXYGEN_STORAGE =
        TYPES.register("gc_oxygen_storage_module", () -> new BlockEntityType<>(TileEntityOxygenStorageModule::new, Set.of(GCBlocks.machineBase2)));

    private static final DeferredRegister<BlockEntityType<?>> PLANET_TYPES =
        DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Constants.MOD_ID_PLANETS);

    public static final RegistryObject<BlockEntityType<TileEntitySlimelingEgg>> SLIMELING_EGG =
        PLANET_TYPES.register("gc_slimeling_egg", () -> new BlockEntityType<>(TileEntitySlimelingEgg::new,
            Set.of(MarsBlocks.rock)));

    public static final RegistryObject<BlockEntityType<TileEntityGasLiquefier>> GAS_LIQUEFIER =
        PLANET_TYPES.register("gc_gas_liquefier", () -> new BlockEntityType<>(TileEntityGasLiquefier::new, Set.of(MarsBlocks.machineT2)));

    public static final RegistryObject<BlockEntityType<TileEntityMethaneSynthesizer>> METHANE_SYNTHESIZER =
        PLANET_TYPES.register("gc_methane_synthesizer", () -> new BlockEntityType<>(TileEntityMethaneSynthesizer::new, Set.of(MarsBlocks.machineT2)));

    public static final RegistryObject<BlockEntityType<TileEntityElectrolyzer>> ELECTROLYZER =
        PLANET_TYPES.register("gc_water_electrolyzer", () -> new BlockEntityType<>(TileEntityElectrolyzer::new,
            Set.of(MarsBlocks.machineT2)));

    public static final RegistryObject<BlockEntityType<TileEntityTerraformer>> TERRAFORMER =
        PLANET_TYPES.register("gc_planet_terraformer", () -> new BlockEntityType<>(TileEntityTerraformer::new,
            Set.of(MarsBlocks.machine)));

    public static final RegistryObject<BlockEntityType<TileEntityCryogenicChamber>> CRYOGENIC_CHAMBER =
        PLANET_TYPES.register("gc_cryogenic_chamber", () -> new BlockEntityType<>(TileEntityCryogenicChamber::new,
            Set.of(MarsBlocks.machine)));

    public static final RegistryObject<BlockEntityType<TileEntityLaunchController>> LAUNCH_CONTROLLER =
        PLANET_TYPES.register("launch_controller", () -> new BlockEntityType<>(TileEntityLaunchController::new,
            Set.of(MarsBlocks.machine)));

    public static final RegistryObject<BlockEntityType<TileEntityShortRangeTelepad>> SHORT_RANGE_TELEPAD =
        PLANET_TYPES.register("short_range_telepad", () -> new BlockEntityType<>(TileEntityShortRangeTelepad::new,
            Set.of(AsteroidBlocks.TELEPAD.get())));

    public static final RegistryObject<BlockEntityType<TileEntityTreasureChestMars>> TREASURE_CHEST_TIER_2 =
        PLANET_TYPES.register("gc_tier_2_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChestMars::new, Set.of(MarsBlocks.treasureChestTier2)));

    public static final RegistryObject<BlockEntityType<TileEntityTreasureChestVenus>> TREASURE_CHEST_TIER_3 =
        PLANET_TYPES.register("gc_tier_3_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChestVenus::new, Set.of(VenusBlocks.treasureChestTier3)));

    public static final RegistryObject<BlockEntityType<TileEntityCrafting>> MAGNETIC_CRAFTING_TABLE =
        TYPES.register("gc_magnetic_crafting_table", () -> new BlockEntityType<>(TileEntityCrafting::new, Set.of(GCBlocks.crafting)));

    public static final RegistryObject<BlockEntityType<TileEntityAirLock>> AIR_LOCK_FRAME =
        TYPES.register("gc_air_lock_frame", () -> new BlockEntityType<>(TileEntityAirLock::new, Set.of(GCBlocks.airLockFrame)));
    public static final RegistryObject<BlockEntityType<TileEntityAirLockController>> AIR_LOCK_CONTROLLER =
        TYPES.register("gc_air_lock_controller", () -> new BlockEntityType<>(TileEntityAirLockController::new, Set.of(GCBlocks.airLockFrame)));

    public static final RegistryObject<BlockEntityType<TileEntitySolar>> SOLAR_PANEL =
        TYPES.register("gc_solar_panel", () -> new BlockEntityType<>(TileEntitySolar::new, Set.of(GCBlocks.solarPanel)));

    public static final RegistryObject<BlockEntityType<TileEntityEmergencyBox>> EMERGENCY_BOX =
        TYPES.register("gc_emergency_post", () -> new BlockEntityType<>(TileEntityEmergencyBox::new, Set.of(GCBlocks.emergencyBox)));

    public static final RegistryObject<BlockEntityType<TileEntityFluidTank>> FLUID_TANK =
        TYPES.register("gc_fluid_tank", () -> new BlockEntityType<>(TileEntityFluidTank::new, Set.of(GCBlocks.fluidTank)));

    public static final RegistryObject<BlockEntityType<TileEntityAluminumWire>> ALUMINUM_WIRE =
        TYPES.register("gc_aluminum_wire", () -> new BlockEntityType<>(TileEntityAluminumWire::new,
            Set.of(GCBlocks.aluminumWire, GCBlocks.sealableBlock, AsteroidBlocks.blockWalkway)));

    public static final RegistryObject<BlockEntityType<TileEntityAluminumWireSwitch>> SWITCHABLE_ALUMINUM_WIRE =
        TYPES.register("gc_switchable_aluminum_wire", () -> new BlockEntityType<>(TileEntityAluminumWireSwitch::new,
            Set.of(GCBlocks.aluminumWire)));

    public static final RegistryObject<BlockEntityType<TileEntityFluidPipe>> FLUID_PIPE =
        TYPES.register("gc_oxygen_pipe", () -> new BlockEntityType<>(TileEntityFluidPipe::new,
            Set.of(GCBlocks.oxygenPipe, GCBlocks.oxygenPipePull, GCBlocks.sealableBlock, AsteroidBlocks.blockWalkway)));

    public static final RegistryObject<BlockEntityType<TileEntityDungeonSpawner<EntitySkeletonBoss>>> DUNGEON_SPAWNER =
        TYPES.register("gc_dungeon_boss_spawner", () -> new BlockEntityType<>(
            (pos, state) -> new TileEntityDungeonSpawner<>(GCBlockEntities.DUNGEON_SPAWNER.get(), pos, state, GCEntityTypes.SKELETON_BOSS.get()),
            Set.of(GCBlocks.bossSpawner)));

    public static final RegistryObject<BlockEntityType<TileEntityDungeonSpawnerMars>> DUNGEON_SPAWNER_MARS =
        PLANET_TYPES.register("gc_mars_dungeon_spawner", () -> new BlockEntityType<>(TileEntityDungeonSpawnerMars::new, Set.of(MarsBlocks.bossSpawner)));

    public static final RegistryObject<BlockEntityType<TileEntitySpout>> VENUS_SPOUT =
        PLANET_TYPES.register("gc_venus_spout", () -> new BlockEntityType<>(TileEntitySpout::new, Set.of(VenusBlocks.spout)));

    public static final RegistryObject<BlockEntityType<TileEntityCrashedProbe>> CRASHED_PROBE =
        PLANET_TYPES.register("gc_crashed_probe", () -> new BlockEntityType<>(TileEntityCrashedProbe::new, Set.of(VenusBlocks.crashedProbe)));

    public static final RegistryObject<BlockEntityType<TileEntitySolarArrayController>> SOLAR_ARRAY_CONTROLLER =
        PLANET_TYPES.register("gc_solar_array_controller", () -> new BlockEntityType<>(TileEntitySolarArrayController::new,
            Set.of(VenusBlocks.solarArrayController)));

    public static final RegistryObject<BlockEntityType<TileEntitySolarArrayModule>> SOLAR_ARRAY_MODULE =
        PLANET_TYPES.register("gc_solar_array_module", () -> new BlockEntityType<>(TileEntitySolarArrayModule::new,
            Set.of(VenusBlocks.solarArrayModule)));

    public static final RegistryObject<BlockEntityType<TileEntityGeothermalGenerator>> GEOTHERMAL_GENERATOR =
        PLANET_TYPES.register("gc_geothermal_generator", () -> new BlockEntityType<>(TileEntityGeothermalGenerator::new,
            Set.of(VenusBlocks.geothermalGenerator)));

    public static final RegistryObject<BlockEntityType<TileEntityLaserTurret>> LASER_TURRET =
        PLANET_TYPES.register("gc_laser_turret", () -> new BlockEntityType<>(TileEntityLaserTurret::new, Set.of(VenusBlocks.laserTurret)));

    public static final RegistryObject<BlockEntityType<TileEntityDungeonSpawnerVenus>> DUNGEON_SPAWNER_VENUS =
        PLANET_TYPES.register("gc_venus_dungeon_spawner", () -> new BlockEntityType<>(TileEntityDungeonSpawnerVenus::new, Set.of(VenusBlocks.bossSpawner)));

    private GCBlockEntities()
    {
    }

    public static final RegistryObject<BlockEntityType<TileEntityMinerBaseSingle>> MINER_BASE_COMPONENT =
        PLANET_TYPES.register("gc_astro_miner_base_builder", () ->
            new BlockEntityType<>(TileEntityMinerBaseSingle::new, Set.of(AsteroidBlocks.MINER_BASE.get())));

    public static final RegistryObject<BlockEntityType<TileEntityMinerBase>> MINER_BASE =
        PLANET_TYPES.register("gc_astro_miner_base", () ->
            new BlockEntityType<>(TileEntityMinerBase::new, Set.of(AsteroidBlocks.MINER_BASE_FULL.get())));

    public static final RegistryObject<BlockEntityType<TileEntityPlatform>> PLATFORM =
        TYPES.register("gc_platform", () -> new BlockEntityType<>(TileEntityPlatform::new, Set.of(GCBlocks.PLATFORM.get())));

    public static final RegistryObject<BlockEntityType<TileEntityBeamReceiver>> BEAM_RECEIVER =
        PLANET_TYPES.register("gc_beam_receiver", () ->
            new BlockEntityType<>(TileEntityBeamReceiver::new, Set.of(AsteroidBlocks.BEAM_RECEIVER.get())));

    public static final RegistryObject<BlockEntityType<TileEntityBeamReflector>> BEAM_REFLECTOR =
        PLANET_TYPES.register("gc_beam_reflector", () ->
            new BlockEntityType<>(TileEntityBeamReflector::new, Set.of(AsteroidBlocks.BEAM_REFLECTOR.get())));

    public static final RegistryObject<BlockEntityType<TileEntityTelepadFake>> TELEPAD_PART =
        PLANET_TYPES.register("gc_telepad_fake", () ->
            new BlockEntityType<>(TileEntityTelepadFake::new, Set.of(AsteroidBlocks.TELEPAD_PART.get())));

    public static final RegistryObject<BlockEntityType<TileEntityDish>> RADIO_TELESCOPE =
        TYPES.register("gc_radio_telescope", () -> new BlockEntityType<>(TileEntityDish::new, Set.of(GCBlocks.RADIO_TELESCOPE.get())));

    public static final RegistryObject<BlockEntityType<TileEntityArclamp>> ARCLAMP =
        TYPES.register("gc_arc_lamp", () -> new BlockEntityType<>(TileEntityArclamp::new, Set.of(GCBlocks.ARCLAMP.get())));

    public static final RegistryObject<BlockEntityType<TileEntityPanelLight>> PANEL_LIGHT =
        TYPES.register("gc_panel_lighting", () -> new BlockEntityType<>(TileEntityPanelLight::new, Set.of(GCBlocks.PANEL_LIGHT.get())));

    public static final RegistryObject<BlockEntityType<TileEntityOxygenDetector>> OXYGEN_DETECTOR =
        TYPES.register("gc_oxygen_detector", () -> new BlockEntityType<>(TileEntityOxygenDetector::new, Set.of(GCBlocks.OXYGEN_DETECTOR.get())));

    public static final RegistryObject<BlockEntityType<TileEntitySpaceStationBase>> SPACE_STATION_BASE =
        TYPES.register("gc_space_station", () -> new BlockEntityType<>(TileEntitySpaceStationBase::new, Set.of(GCBlocks.SPACE_STATION_BASE.get())));

    public static final RegistryObject<BlockEntityType<TileEntityCompactNasaWorkbench>> COMPACT_NASA_WORKBENCH =
        TYPES.register("gc_nasa_workbench_compact", () -> new BlockEntityType<>(TileEntityCompactNasaWorkbench::new,
            Set.of(GCBlocks.COMPACT_NASA_WORKBENCH.get())));

    public static final RegistryObject<BlockEntityType<TileEntityNasaWorkbench>> NASA_WORKBENCH =
        TYPES.register("gc_nasa_workbench", () -> new BlockEntityType<>(TileEntityNasaWorkbench::new, Set.of(GCBlocks.NASA_WORKBENCH.get())));

    public static final RegistryObject<BlockEntityType<TileEntityFallenMeteor>> FALLEN_METEOR =
        TYPES.register("gc_fallen_meteor", () -> new BlockEntityType<>(TileEntityFallenMeteor::new, Set.of(GCBlocks.FALLEN_METEOR.get())));

    public static final RegistryObject<BlockEntityType<TileEntityTelemetry>> TELEMETRY =
        TYPES.register("gc_telemetry_unit", () -> new BlockEntityType<>(TileEntityTelemetry::new, Set.of(GCBlocks.TELEMETRY.get())));

    public static final RegistryObject<BlockEntityType<TileEntityScreen>> VIEW_SCREEN =
        TYPES.register("gc_view_screen", () -> new BlockEntityType<>(TileEntityScreen::new, Set.of(GCBlocks.VIEW_SCREEN.get())));

    public static final RegistryObject<BlockEntityType<TileEntityThruster>> SPIN_THRUSTER =
        TYPES.register("gc_space_station_thruster", () -> new BlockEntityType<>(
            TileEntityThruster::new, Set.of(GCBlocks.spinThruster)));

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
        PLANET_TYPES.register(context.getModBusGroup());
    }
}
