package micdoodle8.mods.galacticraft.core;

import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSchematicTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSchematicCargoRocket;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerSchematicTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerSchematicAstroMiner;
import micdoodle8.mods.galacticraft.core.inventory.ContainerBuggyBench;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematic;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematicTier1Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerAstroMinerDock;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerCrashedProbe;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityGeothermalGenerator;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerGeothermal;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerLaserTurret;
import micdoodle8.mods.galacticraft.core.inventory.ContainerAirLockController;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCrafting;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCrafting;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;

import micdoodle8.mods.galacticraft.core.inventory.ContainerSolar;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;

import micdoodle8.mods.galacticraft.core.inventory.ContainerCircuitFabricator;
import micdoodle8.mods.galacticraft.core.inventory.ContainerDeconstructor;
import micdoodle8.mods.galacticraft.core.inventory.ContainerElectricIngotCompressor;
import micdoodle8.mods.galacticraft.core.inventory.ContainerIngotCompressor;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineTiered;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCoalGenerator;
import micdoodle8.mods.galacticraft.core.inventory.ContainerPainter;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPainter;
import micdoodle8.mods.galacticraft.core.inventory.ContainerEnergyStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;
import micdoodle8.mods.galacticraft.core.inventory.ContainerElectricFurnace;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCircuitFabricator;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCompressor;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenDistributor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDistributor;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenCollector;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCollector;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRefinery;
import micdoodle8.mods.galacticraft.core.tile.TileEntityRefinery;
import micdoodle8.mods.galacticraft.core.inventory.ContainerFuelLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFuelLoader;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCargoLoader;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoUnloader;
import micdoodle8.mods.galacticraft.core.inventory.ContainerExtendedInventory;
import micdoodle8.mods.galacticraft.core.inventory.InventoryExtended;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityMethaneSynthesizer;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerMethaneSynthesizer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityElectrolyzer;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerElectrolyzer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerTerraformer;
import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRocketInventory;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchControllerAdvanced;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSlimeling;
import micdoodle8.mods.galacticraft.core.inventory.ContainerParaChest;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.inventory.ContainerBuggy;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class GCMachineMenus
{
    private static final DeferredRegister<MenuType<?>> CORE_TYPES =
        DeferredRegister.create(Registries.MENU, Constants.MOD_ID_CORE);

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerExtendedInventory>> EXTENDED_INVENTORY =
        CORE_TYPES.register("extended_inventory", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerExtendedInventory(id, inventory.player, new InventoryExtended())));

    private static final DeferredRegister<MenuType<?>> TYPES =
        DeferredRegister.create(Registries.MENU, Constants.MOD_ID_PLANETS);

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLaunchController>> LAUNCH_CONTROLLER =
        TYPES.register("launch_controller", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerLaunchController(id, inventory,
                requireTile(inventory, buffer.readBlockPos(), TileEntityLaunchController.class))));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerShortRangeTelepad>> SHORT_RANGE_TELEPAD =
        TYPES.register("short_range_telepad", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerShortRangeTelepad(id, inventory,
                requireTile(inventory, buffer.readBlockPos(), TileEntityShortRangeTelepad.class))));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLaunchControllerAdvanced>> ADVANCED_LAUNCH_CONTROLLER =
        TYPES.register("advanced_launch_controller", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerLaunchControllerAdvanced(id, inventory,
                requireTile(inventory, buffer.readBlockPos(), TileEntityLaunchController.class))));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSlimeling>> SLIMELING =
        TYPES.register("slimeling", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            int entityId = buffer.readVarInt();
            if (inventory.player.level().getEntity(entityId) instanceof EntitySlimeling slimeling)
            {
                return new ContainerSlimeling(id, inventory, slimeling);
            }
            throw new IllegalStateException("Expected a Slimeling with entity ID " + entityId);
        }));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRocketInventory>> CARGO_ROCKET =
        TYPES.register("cargo_rocket", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            int entityId = buffer.readVarInt();
            EnumRocketType rocketType = buffer.readEnum(EnumRocketType.class);
            if (inventory.player.level().getEntity(entityId) instanceof EntityCargoRocket rocket)
            {
                return new ContainerRocketInventory(id, inventory, rocket, rocketType);
            }
            throw new IllegalStateException("Expected a cargo rocket with entity ID " + entityId);
        }));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRocketInventory>> CREW_ROCKET =
        TYPES.register("crew_rocket", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            int entityId = buffer.readVarInt();
            EnumRocketType rocketType = buffer.readEnum(EnumRocketType.class);
            if (inventory.player.level().getEntity(entityId) instanceof EntityTieredRocket rocket)
            {
                return new ContainerRocketInventory(id, inventory, rocket, rocketType);
            }
            throw new IllegalStateException("Expected a crew rocket with entity ID " + entityId);
        }));

    public static void openCrewRocket(ServerPlayer player, EntityTieredRocket rocket)
    {
        EnumRocketType type = rocket.getRocketType();
        if (player.getVehicle() == rocket && rocket.isAlive() && type != null)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerRocketInventory(id, inventory, rocket, type),
                rocket.getDisplayName()), buffer ->
                {
                    buffer.writeVarInt(rocket.getId());
                    buffer.writeEnum(type);
                });
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerParaChest>> PARACHEST =
        TYPES.register("parachest", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerParaChest(id, inventory, new SimpleContainer(buffer.readVarInt()))));

    public static void openParaChest(ServerPlayer player, Container chest, Component title)
    {
        if (chest.getContainerSize() >= 3 && ContainerParaChest.canAccess(chest, player))
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerParaChest(id, inventory, chest), title),
                buffer -> buffer.writeVarInt(chest.getContainerSize()));
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerBuggy>> BUGGY =
        TYPES.register("buggy", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            int entityId = buffer.readVarInt();
            int cargoModules = buffer.readVarInt();
            if (inventory.player.level().getEntity(entityId) instanceof EntityBuggy buggy)
            {
                return new ContainerBuggy(id, inventory, buggy, cargoModules);
            }
            throw new IllegalStateException("Expected a buggy with entity ID " + entityId);
        }));

    public static void openBuggy(ServerPlayer player, EntityBuggy buggy, int cargoModules)
    {
        if (player.getVehicle() == buggy && buggy.stillValid(player) && cargoModules >= 0 && cargoModules <= 3
            && buggy.getContainerSize() >= cargoModules * 18)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerBuggy(id, inventory, buggy, cargoModules),
                buggy.getDisplayName()), buffer ->
                {
                    buffer.writeVarInt(buggy.getId());
                    buffer.writeVarInt(cargoModules);
                });
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTerraformer>> TERRAFORMER =
        TYPES.register("terraformer", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerTerraformer(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityTerraformer.class))));

    public static void openTerraformer(ServerPlayer player, TileEntityTerraformer tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerTerraformer(id, inventory, tile),
            Component.translatable("container.tile_terraformer.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerElectrolyzer>> ELECTROLYZER =
        TYPES.register("electrolyzer", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerElectrolyzer(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityElectrolyzer.class))));

    public static void openElectrolyzer(ServerPlayer player, TileEntityElectrolyzer tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerElectrolyzer(id, inventory, tile),
            Component.translatable("tile.mars_machine.6.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerGasLiquefier>> GAS_LIQUEFIER =
        TYPES.register("gas_liquefier", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerGasLiquefier(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityGasLiquefier.class))));

    public static void openGasLiquefier(ServerPlayer player, TileEntityGasLiquefier tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerGasLiquefier(id, inventory, tile),
            Component.translatable("tile.mars_machine.4.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerMethaneSynthesizer>> METHANE_SYNTHESIZER =
        TYPES.register("methane_synthesizer", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerMethaneSynthesizer(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityMethaneSynthesizer.class))));

    public static void openMethaneSynthesizer(ServerPlayer player, TileEntityMethaneSynthesizer tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerMethaneSynthesizer(id, inventory, tile),
            Component.translatable("tile.mars_machine.5.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCargoLoader>> CARGO_LOADER =
        CORE_TYPES.register("cargo_loader", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            BlockPos pos = buffer.readBlockPos();
            BlockEntity tile = inventory.player.level().getBlockEntity(pos);
            if (tile instanceof TileBaseElectricBlock machine
                && (machine instanceof TileEntityCargoLoader || machine instanceof TileEntityCargoUnloader))
            {
                return new ContainerCargoLoader(id, inventory, machine);
            }
            throw new IllegalStateException("Expected a cargo machine at " + pos);
        }));

    public static void openCargoLoader(ServerPlayer player, TileBaseElectricBlock tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerCargoLoader(id, inventory, tile),
            tile.getDisplayName()), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerFuelLoader>> FUEL_LOADER =
        CORE_TYPES.register("fuel_loader", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerFuelLoader(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityFuelLoader.class))));

    public static void openFuelLoader(ServerPlayer player, TileEntityFuelLoader tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerFuelLoader(id, inventory, tile),
            Component.translatable("container.fuelloader.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRefinery>> REFINERY =
        CORE_TYPES.register("refinery", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerRefinery(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityRefinery.class))));

    public static void openRefinery(ServerPlayer player, TileEntityRefinery tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerRefinery(id, inventory, tile),
            Component.translatable("container.refinery.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenCollector>> OXYGEN_COLLECTOR =
        CORE_TYPES.register("oxygen_collector", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenCollector(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenCollector.class))));

    public static void openOxygenCollector(ServerPlayer player, TileEntityOxygenCollector tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenCollector(id, inventory, tile),
            Component.translatable("container.oxygencollector.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenDistributor>> OXYGEN_DISTRIBUTOR =
        CORE_TYPES.register("oxygen_distributor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenDistributor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenDistributor.class))));

    public static void openOxygenDistributor(ServerPlayer player, TileEntityOxygenDistributor tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenDistributor(id, inventory, tile),
            Component.translatable("container.oxygendistributor.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenSealer>> OXYGEN_SEALER =
        CORE_TYPES.register("oxygen_sealer", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenSealer(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenSealer.class))));

    public static void openOxygenSealer(ServerPlayer player, TileEntityOxygenSealer tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenSealer(id, inventory, tile),
            Component.translatable("container.oxygensealer.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenCompressor>> OXYGEN_COMPRESSOR =
        CORE_TYPES.register("oxygen_compressor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenCompressor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenCompressor.class))));

    public static void openOxygenCompressor(ServerPlayer player, TileEntityOxygenCompressor tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenCompressor(id, inventory, tile),
            Component.translatable("container.oxygencompressor.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenDecompressor>> OXYGEN_DECOMPRESSOR =
        CORE_TYPES.register("oxygen_decompressor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenDecompressor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenDecompressor.class))));

    public static void openOxygenDecompressor(ServerPlayer player, TileEntityOxygenDecompressor tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenDecompressor(id, inventory, tile),
            Component.translatable("container.oxygendecompressor.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerElectricFurnace>> ELECTRIC_FURNACE =
        CORE_TYPES.register("electric_furnace", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerElectricFurnace(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityElectricFurnace.class))));

    public static void openElectricFurnace(ServerPlayer player, TileEntityElectricFurnace tile)
    {
        String title = tile.getBlockState().getValue(BlockMachineTiered.TYPE).getTranslationKey() + ".name";
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerElectricFurnace(id, inventory, tile),
            Component.translatable(title)), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerEnergyStorageModule>> ENERGY_STORAGE_MODULE =
        CORE_TYPES.register("energy_storage_module", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerEnergyStorageModule(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityEnergyStorageModule.class))));

    public static void openEnergyStorageModule(ServerPlayer player, TileEntityEnergyStorageModule tile)
    {
        String title = tile.getBlockState().getValue(BlockMachineTiered.TYPE).getTranslationKey() + ".name";
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerEnergyStorageModule(id, inventory, tile),
            Component.translatable(title)), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematicTier1Rocket>> NASA_WORKBENCH =
        CORE_TYPES.register("rocket_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematicTier1Rocket(id, inventory, buffer.readBlockPos())));

    public static void openNasaWorkbench(ServerPlayer player, BlockPos pos)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematicTier1Rocket(id, inventory, pos),
            Component.translatable("schematic.rocket_t1.name")), pos);
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerBuggyBench>> BUGGY_WORKBENCH =
        CORE_TYPES.register("buggy_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerBuggyBench(id, inventory, buffer.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematic>> SCHEMATIC_INPUT =
        CORE_TYPES.register("schematic_input", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematic(id, inventory, buffer.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematicTier2Rocket>> TIER_2_WORKBENCH =
        TYPES.register("tier_2_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematicTier2Rocket(id, inventory, buffer.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematicCargoRocket>> CARGO_WORKBENCH =
        TYPES.register("cargo_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematicCargoRocket(id, inventory, buffer.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematicTier3Rocket>> TIER_3_WORKBENCH =
        TYPES.register("tier_3_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematicTier3Rocket(id, inventory, buffer.readBlockPos())));

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSchematicAstroMiner>> ASTRO_MINER_WORKBENCH =
        TYPES.register("astro_miner_workbench", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSchematicAstroMiner(id, inventory, buffer.readBlockPos())));

    public static boolean isWorkbenchUsable(Player player, BlockPos pos)
    {
        if (!player.level().hasChunkAt(pos) || !player.isWithinBlockInteractionRange(pos, 4D))
        {
            return false;
        }
        var state = player.level().getBlockState(pos);
        return state.is(GCBlocks.NASA_WORKBENCH.get()) || state.is(GCBlocks.COMPACT_NASA_WORKBENCH.get());
    }

    public static void openSchematic(ServerPlayer player, BlockPos pos, int pageId)
    {
        if (pageId == ConfigManagerCore.idSchematicRocketT1)
        {
            openNasaWorkbench(player, pos);
        }
        else if (pageId == ConfigManagerCore.idSchematicMoonBuggy)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerBuggyBench(id, inventory, pos),
                Component.translatable("schematic.moonbuggy.name")), pos);
        }
        else if (pageId == ConfigManagerCore.idSchematicAddSchematic)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematic(id, inventory, pos),
                Component.translatable("gui.message.addnewsch.name")), pos);
        }
        else if (pageId == ConfigManagerMars.idSchematicRocketT2)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematicTier2Rocket(id, inventory, pos),
                Component.translatable("schematic.rocket_t2.name")), pos);
        }
        else if (pageId == ConfigManagerMars.idSchematicCargoRocket)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematicCargoRocket(id, inventory, pos),
                Component.translatable("schematic.cargo_rocket.name")), pos);
        }
        else if (pageId == ConfigManagerAsteroids.idSchematicRocketT3)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematicTier3Rocket(id, inventory, pos),
                Component.translatable("schematic.rocket_t3.name")), pos);
        }
        else if (pageId == ConfigManagerAsteroids.idSchematicRocketT3 + 1)
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSchematicAstroMiner(id, inventory, pos),
                Component.translatable("schematic.astro_miner.name")), pos);
        }
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCrafting>> MAGNETIC_CRAFTING_TABLE =
        CORE_TYPES.register("magnetic_crafting_table", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerCrafting(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityCrafting.class))));

    public static void openMagneticCraftingTable(ServerPlayer player, TileEntityCrafting tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerCrafting(id, inventory, tile),
            Component.translatable("container.magneticcrafting.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerAstroMinerDock>> ASTRO_MINER_DOCK =
        TYPES.register("astro_miner_dock", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerAstroMinerDock(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityMinerBase.class))));

    public static void openAstroMinerDock(ServerPlayer player, TileEntityMinerBase dock)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerAstroMinerDock(id, inventory, dock),
            Component.translatable("tile.miner_base.name")), dock.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCrashedProbe>> CRASHED_PROBE =
        TYPES.register("crashed_probe", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerCrashedProbe(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityCrashedProbe.class))));

    public static void openCrashedProbe(ServerPlayer player, TileEntityCrashedProbe probe)
    {
        probe.fillWithLoot(player);
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerCrashedProbe(id, inventory, probe),
            Component.translatable("container.crashed_probe.name")), probe.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSolarArrayController>> SOLAR_ARRAY_CONTROLLER =
        TYPES.register("solar_array_controller", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSolarArrayController(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntitySolarArrayController.class))));

    public static void openSolarArrayController(ServerPlayer player, TileEntitySolarArrayController tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSolarArrayController(id, inventory, tile),
            Component.translatable("container.solar_array_controller.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerGeothermal>> GEOTHERMAL_GENERATOR =
        TYPES.register("geothermal_generator", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerGeothermal(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityGeothermalGenerator.class))));

    public static void openGeothermalGenerator(ServerPlayer player, TileEntityGeothermalGenerator tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerGeothermal(id, inventory, tile),
            Component.translatable("container.geothermal_generator.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerLaserTurret>> LASER_TURRET =
        TYPES.register("laser_turret", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerLaserTurret(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityLaserTurret.class))));

    public static void openLaserTurret(ServerPlayer player, TileEntityLaserTurret tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerLaserTurret(id, inventory, tile),
            Component.translatable("tile.laser_turret.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerAirLockController>> AIR_LOCK_CONTROLLER =
        CORE_TYPES.register("air_lock_controller", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
        {
            TileEntityAirLockController controller = requireTile(inventory, buffer.readBlockPos(), TileEntityAirLockController.class);
            controller.ownerName = buffer.readUtf();
            controller.playerToOpenFor = buffer.readUtf(16);
            controller.redstoneActivation = buffer.readBoolean();
            controller.playerDistanceActivation = buffer.readBoolean();
            controller.playerDistanceSelection = buffer.readVarInt();
            controller.playerNameMatches = buffer.readBoolean();
            controller.invertSelection = buffer.readBoolean();
            controller.horizontalModeEnabled = buffer.readBoolean();
            controller.active = buffer.readBoolean();
            return new ContainerAirLockController(id, controller);
        }));

    public static void openAirLockController(ServerPlayer player, TileEntityAirLockController controller)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerAirLockController(id, controller),
            Component.translatable("gui.title.air_lock.name", controller.ownerName)), buffer ->
        {
            buffer.writeBlockPos(controller.getBlockPos());
            buffer.writeUtf(controller.ownerName);
            String targetName = controller.playerToOpenFor;
            buffer.writeUtf(targetName.substring(0, Math.min(targetName.length(), 16)), 16);
            buffer.writeBoolean(controller.redstoneActivation);
            buffer.writeBoolean(controller.playerDistanceActivation);
            buffer.writeVarInt(controller.playerDistanceSelection);
            buffer.writeBoolean(controller.playerNameMatches);
            buffer.writeBoolean(controller.invertSelection);
            buffer.writeBoolean(controller.horizontalModeEnabled);
            buffer.writeBoolean(controller.active);
        });
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSolar>> SOLAR =
        CORE_TYPES.register("solar", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerSolar(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntitySolar.class))));

    public static void openSolar(ServerPlayer player, TileEntitySolar tile)
    {
        String key = tile.getTierGC() == 2 ? "container.solaradvanced.name" : "container.solarbasic.name";
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSolar(id, inventory, tile),
            Component.translatable(key)), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerPainter>> PAINTER =
        CORE_TYPES.register("painter", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerPainter(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityPainter.class))));

    public static void openPainter(ServerPlayer player, TileEntityPainter tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerPainter(id, inventory, tile),
            Component.translatable("tile.machine3.9.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCoalGenerator>> COAL_GENERATOR =
        CORE_TYPES.register("coal_generator", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerCoalGenerator(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityCoalGenerator.class))));

    public static void openCoalGenerator(ServerPlayer player, TileEntityCoalGenerator tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerCoalGenerator(id, inventory, tile),
            Component.translatable("tile.machine.0.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerIngotCompressor>> INGOT_COMPRESSOR =
        CORE_TYPES.register("ingot_compressor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerIngotCompressor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityIngotCompressor.class))));

    public static void openIngotCompressor(ServerPlayer player, TileEntityIngotCompressor tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerIngotCompressor(id, inventory, tile),
            Component.translatable("tile.machine.3.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerElectricIngotCompressor>> ELECTRIC_COMPRESSOR =
        CORE_TYPES.register("electric_compressor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerElectricIngotCompressor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityElectricIngotCompressor.class))));

    public static void openElectricCompressor(ServerPlayer player, TileEntityElectricIngotCompressor tile)
    {
        String title = tile.getBlockState().is(GCBlocks.machineBase4) ? "tile.machine4.11.name" : "tile.machine2.4.name";
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerElectricIngotCompressor(id, inventory, tile),
            Component.translatable(title)), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerDeconstructor>> DECONSTRUCTOR =
        CORE_TYPES.register("deconstructor", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerDeconstructor(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityDeconstructor.class))));

    public static void openDeconstructor(ServerPlayer player, TileEntityDeconstructor tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerDeconstructor(id, inventory, tile),
            Component.translatable("tile.machine2.10.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerCircuitFabricator>> CIRCUIT_FABRICATOR =
        CORE_TYPES.register("circuit_fabricator", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerCircuitFabricator(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityCircuitFabricator.class))));

    public static void openCircuitFabricator(ServerPlayer player, TileEntityCircuitFabricator tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerCircuitFabricator(id, inventory, tile),
            Component.translatable("tile.machine2.5.name")), tile.getBlockPos());
    }

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerOxygenStorageModule>> OXYGEN_STORAGE =
        CORE_TYPES.register("oxygen_storage", () -> IMenuTypeExtension.create((id, inventory, buffer) ->
            new ContainerOxygenStorageModule(id, inventory, requireTile(inventory, buffer.readBlockPos(), TileEntityOxygenStorageModule.class))));

    public static void openOxygenStorage(ServerPlayer player, TileEntityOxygenStorageModule tile)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerOxygenStorageModule(id, inventory, tile),
            Component.translatable("tile.machine2.6.name")), tile.getBlockPos());
    }

    private GCMachineMenus() {}

    public static void register(IEventBus modBus)
    {
        CORE_TYPES.register(modBus);
        TYPES.register(modBus);
    }

    public static void openLaunchController(ServerPlayer player, TileEntityLaunchController controller)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
            new ContainerLaunchController(id, inventory, controller),
            Component.translatable("tile.launch_controller.name")), controller.getBlockPos());
    }

    public static void openAdvancedLaunchController(ServerPlayer player, TileEntityLaunchController controller)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
            new ContainerLaunchControllerAdvanced(id, inventory, controller),
            Component.translatable("tile.launch_controller.name")), controller.getBlockPos());
    }

    public static void openShortRangeTelepad(ServerPlayer player, TileEntityShortRangeTelepad telepad)
    {
        player.openMenu(new SimpleMenuProvider((id, inventory, viewer) ->
            new ContainerShortRangeTelepad(id, inventory, telepad),
            Component.translatable("container.short_range_telepad.name")), telepad.getBlockPos());
    }

    private static <T extends BlockEntity> T requireTile(Inventory inventory, BlockPos pos, Class<T> type)
    {
        BlockEntity tile = inventory.player.level().getBlockEntity(pos);
        if (!type.isInstance(tile))
        {
            throw new IllegalStateException("Expected " + type.getSimpleName() + " at " + pos);
        }
        return type.cast(tile);
    }
}
