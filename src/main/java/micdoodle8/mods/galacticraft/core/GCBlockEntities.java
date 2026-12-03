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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import micdoodle8.mods.galacticraft.core.wrappers.BlockFluidHandler;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectrical;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalConductor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityInventory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class GCBlockEntities
{
    private static final DeferredRegister<BlockEntityType<?>> TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID_CORE);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityPlayerDetector>> PLAYER_DETECTOR =
        TYPES.register("gc_player_detector", () -> new BlockEntityType<>(TileEntityPlayerDetector::new,
            Set.of(GCBlocks.concealedDetector)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTreasureChest>> TREASURE_CHEST =
        TYPES.register("gc_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChest::new, Set.of(GCBlocks.treasureChestTier1)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityParaChest>> PARACHEST =
        TYPES.register("gc_parachest_tile", () -> new BlockEntityType<>(TileEntityParaChest::new, Set.of(GCBlocks.parachest)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityMulti>> DUMMY_BLOCK =
        TYPES.register("gc_dummy_block", () -> new BlockEntityType<>(TileEntityMulti::new, Set.of(GCBlocks.MULTIBLOCK_PART.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityLandingPadSingle>> LANDING_PAD =
        TYPES.register("gc_landing_pad", () -> new BlockEntityType<>(TileEntityLandingPadSingle::new, Set.of(GCBlocks.landingPad)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityLandingPad>> FULL_LANDING_PAD =
        TYPES.register("gc_landing_pad_full", () -> new BlockEntityType<>(TileEntityLandingPad::new, Set.of(GCBlocks.landingPadFull)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityBuggyFuelerSingle>> BUGGY_PAD =
        TYPES.register("gc_buggy_fueler_single", () -> new BlockEntityType<>(TileEntityBuggyFuelerSingle::new, Set.of(GCBlocks.landingPad)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityBuggyFueler>> FULL_BUGGY_PAD =
        TYPES.register("gc_buggy_fueler", () -> new BlockEntityType<>(TileEntityBuggyFueler::new, Set.of(GCBlocks.landingPadFull)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCargoLoader>> CARGO_LOADER =
        TYPES.register("gc_cargo_loader", () -> new BlockEntityType<>(TileEntityCargoLoader::new, Set.of(GCBlocks.cargoLoader)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCargoUnloader>> CARGO_UNLOADER =
        TYPES.register("gc_cargo_unloader", () -> new BlockEntityType<>(TileEntityCargoUnloader::new, Set.of(GCBlocks.cargoLoader)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityFuelLoader>> FUEL_LOADER =
        TYPES.register("gc_fuel_loader", () -> new BlockEntityType<>(TileEntityFuelLoader::new, Set.of(GCBlocks.fuelLoader)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityRefinery>> REFINERY =
        TYPES.register("gc_refinery", () -> new BlockEntityType<>(TileEntityRefinery::new, Set.of(GCBlocks.refinery)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenCollector>> OXYGEN_COLLECTOR =
        TYPES.register("gc_air_collector", () -> new BlockEntityType<>(TileEntityOxygenCollector::new, Set.of(GCBlocks.oxygenCollector)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenDistributor>> OXYGEN_DISTRIBUTOR =
        TYPES.register("gc_air_distributor", () -> new BlockEntityType<>(TileEntityOxygenDistributor::new, Set.of(GCBlocks.oxygenDistributor)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenSealer>> OXYGEN_SEALER =
        TYPES.register("gc_air_sealer", () -> new BlockEntityType<>(TileEntityOxygenSealer::new, Set.of(GCBlocks.oxygenSealer)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenCompressor>> OXYGEN_COMPRESSOR =
        TYPES.register("gc_air_compressor", () -> new BlockEntityType<>(TileEntityOxygenCompressor::new, Set.of(GCBlocks.oxygenCompressor)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenDecompressor>> OXYGEN_DECOMPRESSOR =
        TYPES.register("gc_oxygen_decompressor", () -> new BlockEntityType<>(TileEntityOxygenDecompressor::new, Set.of(GCBlocks.oxygenCompressor)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityElectricFurnace>> ELECTRIC_FURNACE =
        TYPES.register("gc_electric_furnace", () -> new BlockEntityType<>(TileEntityElectricFurnace::new, Set.of(GCBlocks.machineTiered)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEnergyStorageModule>> ENERGY_STORAGE_MODULE =
        TYPES.register("gc_energy_storage_module", () -> new BlockEntityType<>(TileEntityEnergyStorageModule::new, Set.of(GCBlocks.machineTiered)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityPainter>> PAINTER =
        TYPES.register("gc_painter", () -> new BlockEntityType<>(TileEntityPainter::new, Set.of(GCBlocks.machineBase3)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCoalGenerator>> COAL_GENERATOR =
        TYPES.register("gc_coal_generator", () -> new BlockEntityType<>(TileEntityCoalGenerator::new, Set.of(GCBlocks.machineBase)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityIngotCompressor>> INGOT_COMPRESSOR =
        TYPES.register("gc_ingot_compressor", () -> new BlockEntityType<>(TileEntityIngotCompressor::new, Set.of(GCBlocks.machineBase)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityElectricIngotCompressor>> ELECTRIC_COMPRESSOR =
        TYPES.register("gc_electric_ingot_compressor", () -> new BlockEntityType<>(TileEntityElectricIngotCompressor::new,
            Set.of(GCBlocks.machineBase2, GCBlocks.machineBase4)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityDeconstructor>> DECONSTRUCTOR =
        TYPES.register("gc_deconstructor", () -> new BlockEntityType<>(TileEntityDeconstructor::new, Set.of(GCBlocks.machineBase2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCircuitFabricator>> CIRCUIT_FABRICATOR =
        TYPES.register("gc_circuit_fabricator", () -> new BlockEntityType<>(TileEntityCircuitFabricator::new, Set.of(GCBlocks.machineBase2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenStorageModule>> OXYGEN_STORAGE =
        TYPES.register("gc_oxygen_storage_module", () -> new BlockEntityType<>(TileEntityOxygenStorageModule::new, Set.of(GCBlocks.machineBase2)));

    private static final DeferredRegister<BlockEntityType<?>> PLANET_TYPES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID_PLANETS);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySlimelingEgg>> SLIMELING_EGG =
        PLANET_TYPES.register("gc_slimeling_egg", () -> new BlockEntityType<>(TileEntitySlimelingEgg::new,
            Set.of(MarsBlocks.rock)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGasLiquefier>> GAS_LIQUEFIER =
        PLANET_TYPES.register("gc_gas_liquefier", () -> new BlockEntityType<>(TileEntityGasLiquefier::new, Set.of(MarsBlocks.machineT2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityMethaneSynthesizer>> METHANE_SYNTHESIZER =
        PLANET_TYPES.register("gc_methane_synthesizer", () -> new BlockEntityType<>(TileEntityMethaneSynthesizer::new, Set.of(MarsBlocks.machineT2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityElectrolyzer>> ELECTROLYZER =
        PLANET_TYPES.register("gc_water_electrolyzer", () -> new BlockEntityType<>(TileEntityElectrolyzer::new,
            Set.of(MarsBlocks.machineT2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTerraformer>> TERRAFORMER =
        PLANET_TYPES.register("gc_planet_terraformer", () -> new BlockEntityType<>(TileEntityTerraformer::new,
            Set.of(MarsBlocks.machine)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCryogenicChamber>> CRYOGENIC_CHAMBER =
        PLANET_TYPES.register("gc_cryogenic_chamber", () -> new BlockEntityType<>(TileEntityCryogenicChamber::new,
            Set.of(MarsBlocks.machine)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityLaunchController>> LAUNCH_CONTROLLER =
        PLANET_TYPES.register("launch_controller", () -> new BlockEntityType<>(TileEntityLaunchController::new,
            Set.of(MarsBlocks.machine)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityShortRangeTelepad>> SHORT_RANGE_TELEPAD =
        PLANET_TYPES.register("short_range_telepad", () -> new BlockEntityType<>(TileEntityShortRangeTelepad::new,
            Set.of(AsteroidBlocks.TELEPAD.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTreasureChestMars>> TREASURE_CHEST_TIER_2 =
        PLANET_TYPES.register("gc_tier_2_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChestMars::new, Set.of(MarsBlocks.treasureChestTier2)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTreasureChestVenus>> TREASURE_CHEST_TIER_3 =
        PLANET_TYPES.register("gc_tier_3_treasure_chest", () -> new BlockEntityType<>(TileEntityTreasureChestVenus::new, Set.of(VenusBlocks.treasureChestTier3)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCrafting>> MAGNETIC_CRAFTING_TABLE =
        TYPES.register("gc_magnetic_crafting_table", () -> new BlockEntityType<>(TileEntityCrafting::new, Set.of(GCBlocks.crafting)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityAirLock>> AIR_LOCK_FRAME =
        TYPES.register("gc_air_lock_frame", () -> new BlockEntityType<>(TileEntityAirLock::new, Set.of(GCBlocks.airLockFrame)));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityAirLockController>> AIR_LOCK_CONTROLLER =
        TYPES.register("gc_air_lock_controller", () -> new BlockEntityType<>(TileEntityAirLockController::new, Set.of(GCBlocks.airLockFrame)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySolar>> SOLAR_PANEL =
        TYPES.register("gc_solar_panel", () -> new BlockEntityType<>(TileEntitySolar::new, Set.of(GCBlocks.solarPanel)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityEmergencyBox>> EMERGENCY_BOX =
        TYPES.register("gc_emergency_post", () -> new BlockEntityType<>(TileEntityEmergencyBox::new, Set.of(GCBlocks.emergencyBox)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityFluidTank>> FLUID_TANK =
        TYPES.register("gc_fluid_tank", () -> new BlockEntityType<>(TileEntityFluidTank::new, Set.of(GCBlocks.fluidTank)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityAluminumWire>> ALUMINUM_WIRE =
        TYPES.register("gc_aluminum_wire", () -> new BlockEntityType<>(TileEntityAluminumWire::new,
            Set.of(GCBlocks.aluminumWire, GCBlocks.sealableBlock, AsteroidBlocks.blockWalkway)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityAluminumWireSwitch>> SWITCHABLE_ALUMINUM_WIRE =
        TYPES.register("gc_switchable_aluminum_wire", () -> new BlockEntityType<>(TileEntityAluminumWireSwitch::new,
            Set.of(GCBlocks.aluminumWire)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityFluidPipe>> FLUID_PIPE =
        TYPES.register("gc_oxygen_pipe", () -> new BlockEntityType<>(TileEntityFluidPipe::new,
            Set.of(GCBlocks.oxygenPipe, GCBlocks.oxygenPipePull, GCBlocks.sealableBlock, AsteroidBlocks.blockWalkway)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityDungeonSpawner<EntitySkeletonBoss>>> DUNGEON_SPAWNER =
        TYPES.register("gc_dungeon_boss_spawner", () -> new BlockEntityType<>(
            (pos, state) -> new TileEntityDungeonSpawner<>(GCBlockEntities.DUNGEON_SPAWNER.get(), pos, state, GCEntityTypes.SKELETON_BOSS.get()),
            Set.of(GCBlocks.bossSpawner)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityDungeonSpawnerMars>> DUNGEON_SPAWNER_MARS =
        PLANET_TYPES.register("gc_mars_dungeon_spawner", () -> new BlockEntityType<>(TileEntityDungeonSpawnerMars::new, Set.of(MarsBlocks.bossSpawner)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySpout>> VENUS_SPOUT =
        PLANET_TYPES.register("gc_venus_spout", () -> new BlockEntityType<>(TileEntitySpout::new, Set.of(VenusBlocks.spout)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCrashedProbe>> CRASHED_PROBE =
        PLANET_TYPES.register("gc_crashed_probe", () -> new BlockEntityType<>(TileEntityCrashedProbe::new, Set.of(VenusBlocks.crashedProbe)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySolarArrayController>> SOLAR_ARRAY_CONTROLLER =
        PLANET_TYPES.register("gc_solar_array_controller", () -> new BlockEntityType<>(TileEntitySolarArrayController::new,
            Set.of(VenusBlocks.solarArrayController)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySolarArrayModule>> SOLAR_ARRAY_MODULE =
        PLANET_TYPES.register("gc_solar_array_module", () -> new BlockEntityType<>(TileEntitySolarArrayModule::new,
            Set.of(VenusBlocks.solarArrayModule)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityGeothermalGenerator>> GEOTHERMAL_GENERATOR =
        PLANET_TYPES.register("gc_geothermal_generator", () -> new BlockEntityType<>(TileEntityGeothermalGenerator::new,
            Set.of(VenusBlocks.geothermalGenerator)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityLaserTurret>> LASER_TURRET =
        PLANET_TYPES.register("gc_laser_turret", () -> new BlockEntityType<>(TileEntityLaserTurret::new, Set.of(VenusBlocks.laserTurret)));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityDungeonSpawnerVenus>> DUNGEON_SPAWNER_VENUS =
        PLANET_TYPES.register("gc_venus_dungeon_spawner", () -> new BlockEntityType<>(TileEntityDungeonSpawnerVenus::new, Set.of(VenusBlocks.bossSpawner)));

    private GCBlockEntities()
    {
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityMinerBaseSingle>> MINER_BASE_COMPONENT =
        PLANET_TYPES.register("gc_astro_miner_base_builder", () ->
            new BlockEntityType<>(TileEntityMinerBaseSingle::new, Set.of(AsteroidBlocks.MINER_BASE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityMinerBase>> MINER_BASE =
        PLANET_TYPES.register("gc_astro_miner_base", () ->
            new BlockEntityType<>(TileEntityMinerBase::new, Set.of(AsteroidBlocks.MINER_BASE_FULL.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityPlatform>> PLATFORM =
        TYPES.register("gc_platform", () -> new BlockEntityType<>(TileEntityPlatform::new, Set.of(GCBlocks.PLATFORM.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityBeamReceiver>> BEAM_RECEIVER =
        PLANET_TYPES.register("gc_beam_receiver", () ->
            new BlockEntityType<>(TileEntityBeamReceiver::new, Set.of(AsteroidBlocks.BEAM_RECEIVER.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityBeamReflector>> BEAM_REFLECTOR =
        PLANET_TYPES.register("gc_beam_reflector", () ->
            new BlockEntityType<>(TileEntityBeamReflector::new, Set.of(AsteroidBlocks.BEAM_REFLECTOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTelepadFake>> TELEPAD_PART =
        PLANET_TYPES.register("gc_telepad_fake", () ->
            new BlockEntityType<>(TileEntityTelepadFake::new, Set.of(AsteroidBlocks.TELEPAD_PART.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityDish>> RADIO_TELESCOPE =
        TYPES.register("gc_radio_telescope", () -> new BlockEntityType<>(TileEntityDish::new, Set.of(GCBlocks.RADIO_TELESCOPE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityArclamp>> ARCLAMP =
        TYPES.register("gc_arc_lamp", () -> new BlockEntityType<>(TileEntityArclamp::new, Set.of(GCBlocks.ARCLAMP.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityPanelLight>> PANEL_LIGHT =
        TYPES.register("gc_panel_lighting", () -> new BlockEntityType<>(TileEntityPanelLight::new, Set.of(GCBlocks.PANEL_LIGHT.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityOxygenDetector>> OXYGEN_DETECTOR =
        TYPES.register("gc_oxygen_detector", () -> new BlockEntityType<>(TileEntityOxygenDetector::new, Set.of(GCBlocks.OXYGEN_DETECTOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntitySpaceStationBase>> SPACE_STATION_BASE =
        TYPES.register("gc_space_station", () -> new BlockEntityType<>(TileEntitySpaceStationBase::new, Set.of(GCBlocks.SPACE_STATION_BASE.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityCompactNasaWorkbench>> COMPACT_NASA_WORKBENCH =
        TYPES.register("gc_nasa_workbench_compact", () -> new BlockEntityType<>(TileEntityCompactNasaWorkbench::new,
            Set.of(GCBlocks.COMPACT_NASA_WORKBENCH.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityNasaWorkbench>> NASA_WORKBENCH =
        TYPES.register("gc_nasa_workbench", () -> new BlockEntityType<>(TileEntityNasaWorkbench::new, Set.of(GCBlocks.NASA_WORKBENCH.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityFallenMeteor>> FALLEN_METEOR =
        TYPES.register("gc_fallen_meteor", () -> new BlockEntityType<>(TileEntityFallenMeteor::new, Set.of(GCBlocks.FALLEN_METEOR.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityTelemetry>> TELEMETRY =
        TYPES.register("gc_telemetry_unit", () -> new BlockEntityType<>(TileEntityTelemetry::new, Set.of(GCBlocks.TELEMETRY.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityScreen>> VIEW_SCREEN =
        TYPES.register("gc_view_screen", () -> new BlockEntityType<>(TileEntityScreen::new, Set.of(GCBlocks.VIEW_SCREEN.get())));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TileEntityThruster>> SPIN_THRUSTER =
        TYPES.register("gc_space_station_thruster", () -> new BlockEntityType<>(
            TileEntityThruster::new, Set.of(GCBlocks.spinThruster)));

    public static void register(IEventBus modBus)
    {
        TYPES.register(modBus);
        PLANET_TYPES.register(modBus);
        modBus.addListener(RegisterCapabilitiesEvent.class, event -> {
            TYPES.getEntries().forEach(type -> registerCapabilities(event, type.get()));
            PLANET_TYPES.getEntries().forEach(type -> registerCapabilities(event, type.get()));
        });
    }
    private static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<?> type)
    {
        event.registerBlockEntity(Capabilities.Item.BLOCK, type, (entity, side) ->
                entity instanceof TileEntityInventory inventory && !inventory.isRemoved()
                        ? new WorldlyContainerWrapper(inventory, side)
                        : null);
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, type, (entity, side) ->
                entity instanceof IFluidHandlerWrapper machine && !entity.isRemoved() && !machine.getTransferTanks().isEmpty()
                        ? new BlockFluidHandler(entity, machine, side) : null);
        event.registerBlockEntity(Capabilities.Energy.BLOCK, type, (entity, side) ->
                entity instanceof TileBaseUniversalElectrical machine ? machine.getEnergyHandler(side)
                        : entity instanceof TileBaseUniversalConductor wire ? wire.getEnergyHandler(side) : null);
    }

}
