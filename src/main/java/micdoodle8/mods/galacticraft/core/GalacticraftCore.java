/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import micdoodle8.mods.galacticraft.core.entities.player.PlayerServer;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.minecraft.server.level.ServerPlayer;
import micdoodle8.mods.galacticraft.planets.venus.event.EventHandlerVenus;
import micdoodle8.mods.galacticraft.planets.asteroids.event.AsteroidsEventHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.venus.VenusBlocks;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.core.client.render.entities.layer.LayerPlayerProtection;
import micdoodle8.mods.galacticraft.core.client.render.entities.layer.LayerOxygenEquipment;
import micdoodle8.mods.galacticraft.core.client.render.entities.layer.LayerFrequencyModule;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.item.AsteroidsItemModels;
import micdoodle8.mods.galacticraft.core.client.render.item.ItemModelBuggy;
import micdoodle8.mods.galacticraft.core.client.render.item.FlagHandAnimation;
import micdoodle8.mods.galacticraft.core.client.render.item.LegacyVariantModelProperty;
import net.minecraft.world.level.block.Blocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockUnlitTorch;
import micdoodle8.mods.galacticraft.planets.mars.schematic.SchematicTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.schematic.SchematicCargoRocket;
import micdoodle8.mods.galacticraft.planets.asteroids.schematic.SchematicTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.schematic.SchematicAstroMiner;
import java.util.List;
import micdoodle8.mods.galacticraft.core.blocks.BlockFallenMeteor;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderMeteor;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderFlag;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderSchematic;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderMeteorChunk;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityScreenRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityPanelLightRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityArclampRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityDishRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.RenderSmallAsteroid;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.RenderGrapple;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.player.AsteroidsPlayerHandler;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityShortRangeTelepadRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityBeamReflectorRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityBeamReceiverRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityPlatformRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.tick.AsteroidsTickHandlerServer;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityFluidPipeRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityFluidTankRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityEmergencyBoxRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityTreasureChestRenderer;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntitySolarPanelRenderer;
import micdoodle8.mods.galacticraft.planets.venus.client.render.tile.TileEntityLaserTurretRenderer;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile.TileEntityMinerBaseRenderer;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.api.recipe.SchematicEvent;
import micdoodle8.mods.galacticraft.core.recipe.EmergencyKitRecipe;
import micdoodle8.mods.galacticraft.core.recipe.ConditionEnabled;
import micdoodle8.mods.galacticraft.core.recipe.ConfigurableOutputRecipe;
import micdoodle8.mods.galacticraft.core.recipe.IngredientAdvancedMetal;
import micdoodle8.mods.galacticraft.core.recipe.IngredientSilicon;
import micdoodle8.mods.galacticraft.core.recipe.LegacyStackIngredient;
import micdoodle8.mods.galacticraft.planets.asteroids.recipe.CanisterRecipes;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipes;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.api.distmarker.Dist;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySensorGlasses;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlayOxygenTanks;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlayLaunchCountdown;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlayLander;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderLander;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderDescentVehicle;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderStandardRocket;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.RenderAstroMiner;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedEnderman;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedZombie;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSpider;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedWitch;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderAlienVillager;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.client.render.item.RocketItemModel;
import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderSpiderQueen;
import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderWebShot;
import micdoodle8.mods.galacticraft.planets.venus.client.render.entity.RenderJuicer;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderEvolvedSkeletonBoss;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderCreeperBoss;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderSlimeling;
import micdoodle8.mods.galacticraft.planets.mars.client.render.entity.RenderSludgeling;
import micdoodle8.mods.galacticraft.planets.mars.EventHandlerMars;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import micdoodle8.mods.galacticraft.core.client.render.tile.TileEntityBubbleProviderRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import micdoodle8.mods.galacticraft.planets.asteroids.client.render.entity.RenderTier3Rocket;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlayRocket;
import micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlayDockingRocket;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import micdoodle8.mods.galacticraft.core.items.ItemGCArmor;
import micdoodle8.mods.galacticraft.planets.venus.VenusAcid;
import micdoodle8.mods.galacticraft.planets.mars.MarsSludge;
import micdoodle8.mods.galacticraft.core.fluid.GCProcessFluids;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.fml.LogicalSide;
import java.io.File;
import net.neoforged.fml.loading.FMLPaths;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;

import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;

import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.client.player.LocalPlayer;
import micdoodle8.mods.galacticraft.core.entities.player.GCCapabilities;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.client.IGameScreen;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialObject;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialType;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import micdoodle8.mods.galacticraft.api.galaxies.Star;
import micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.advancement.GCTriggers;
import micdoodle8.mods.galacticraft.core.blocks.BlockGrating;
import micdoodle8.mods.galacticraft.core.client.gui.GCMachineScreens;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenBasic;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenCelestial;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenText;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.client.sounds.AtmosphericSounds;
import micdoodle8.mods.galacticraft.core.client.sounds.MusicTickerGC;
import micdoodle8.mods.galacticraft.core.command.CommandGCEnergyUnits;
import micdoodle8.mods.galacticraft.core.command.CommandGCHelp;
import micdoodle8.mods.galacticraft.core.command.CommandGCHouston;
import micdoodle8.mods.galacticraft.core.command.CommandGCInv;
import micdoodle8.mods.galacticraft.core.command.CommandGCKit;
import micdoodle8.mods.galacticraft.core.command.CommandJoinSpaceRace;
import micdoodle8.mods.galacticraft.core.command.CommandKeepDim;
import micdoodle8.mods.galacticraft.core.command.CommandPlanetTeleport;
import micdoodle8.mods.galacticraft.core.command.CommandSpaceStationAddOwner;
import micdoodle8.mods.galacticraft.core.command.CommandSpaceStationChangeOwner;
import micdoodle8.mods.galacticraft.core.command.CommandSpaceStationRemoveOwner;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import micdoodle8.mods.galacticraft.core.dimension.TeleportTypeMoon;
import micdoodle8.mods.galacticraft.core.dimension.TeleportTypeOrbit;
import micdoodle8.mods.galacticraft.core.dimension.TeleportTypeOverworld;
import micdoodle8.mods.galacticraft.core.energy.EnergyConfigHandler;
import micdoodle8.mods.galacticraft.core.energy.grid.ChunkPowerHandler;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderBuggy;
import micdoodle8.mods.galacticraft.core.client.render.entities.RenderParaChest;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import micdoodle8.mods.galacticraft.core.network.ConnectionEvents;
import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler;
import micdoodle8.mods.galacticraft.core.proxy.CommonProxyCore;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.recipe.RecipeManagerGC;
import micdoodle8.mods.galacticraft.core.schematic.SchematicAdd;
import micdoodle8.mods.galacticraft.core.schematic.SchematicMoonBuggy;
import micdoodle8.mods.galacticraft.core.schematic.SchematicRocketT1;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.tile.TileEntityArclamp;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.CreativeTabGC;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GalacticLog;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.core.world.gen.OreGenOtherMods;
import micdoodle8.mods.galacticraft.core.world.gen.OverworldGenerator;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.recipe.RecipeManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.recipe.RecipeManagerMars;
import micdoodle8.mods.galacticraft.planets.venus.recipe.RecipeManagerVenus;


//@noformat
@Mod(Constants.MOD_ID_CORE)
public class GalacticraftCore
{
	public static final String NAME = "Galacticraft Core";
	//@format


    public static CommonProxyCore            proxy;

    public static GalacticraftCore           instance;

    /**
     * This will be TRUE from this point forward at all times
     */
    @Deprecated
    @ReplaceWith("Remove all checks to this")
    public static boolean                    isPlanetsLoaded = true;

    public static boolean                    isHeightConflictingModInstalled;

    public static GalacticraftChannelHandler packetPipeline;
    public static GCPlayerHandler            handler;


    public static SolarSystem                solarSystemSol;
    public static Planet                     planetMercury;
    public static Planet                     planetVenus;
    public static Planet                     planetMars;
    public static Planet                     planetOverworld;
    public static Planet                     planetJupiter;
    public static Planet                     planetSaturn;
    public static Planet                     planetUranus;
    public static Planet                     planetNeptune;
    public static Moon                       moonMoon;
    public static Satellite                  satelliteSpaceStation;

    public static LinkedList<ItemStack>      itemList        = new LinkedList<>();
    public static LinkedList<Item>           itemListTrue    = new LinkedList<>();
    public static LinkedList<Block>          blocksList      = new LinkedList<>();

    public static ImageWriter                jpgWriter;
    public static ImageWriteParam            writeParam;
    public static boolean                    enableJPEG      = false;

    public static GalacticLog                logger;

    private static IEventBus modBus;

    public static IEventBus modEventBus()
    {
        return modBus;
    }

    public GalacticraftCore(IEventBus modBus, ModContainer container)
    {
        GalacticraftCore.modBus = modBus;
        instance = this;
        proxy = FMLEnvironment.getDist() == Dist.CLIENT ? new ClientProxyCore() : new CommonProxyCore();
        logger = new GalacticLog(this);
        GCPermissions.register();
        SpinManager.register();
        GCWorldProperties.register();
        PlayerServer.register();
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, this::onServerStopping);
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, this::onServerStop);
        modBus.addListener(ModConfigEvent.Loading.class, EnergyConfigHandler::loadConfig);
        modBus.addListener(ModConfigEvent.Reloading.class, EnergyConfigHandler::loadConfig);
        container.registerConfig(ModConfig.Type.STARTUP, EnergyConfigHandler.SPEC, "galacticraft-energy.toml");
        packetPipeline = GalacticraftChannelHandler.init(modBus);
        ConnectionEvents.register();
        registerCoreGameScreens();
        handler = new GCPlayerHandler();
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, handler::onPlayerLogin);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.Clone.class, handler::onPlayerCloned);
        GCCapabilities.register(modBus);
        NeoForge.EVENT_BUS.addListener(GCPlayerHandler.ThermalArmorEvent.class, AsteroidsEventHandler::onThermalArmorEvent);
        NeoForge.EVENT_BUS.addListener(GCPlayerHandler.ThermalArmorEvent.class, EventHandlerVenus::onThermalArmorEvent);
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player)
            {
                GCPlayerStats stats = GCPlayerStats.get(player);
                if (stats != null)
                {
                    GCPlayerHandler.checkGear(player, stats, false);
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(SchematicEvent.Unlock.class, EventHandlerGC::schematicUnlocked);
        this.preInit();
        modBus.addListener(RegisterEvent.class, GalacticraftCore::registerBlocksAndItems);
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
            this.init();
            BlockUnlitTorch.register(GCBlocks.SPACE_TORCH_UNLIT.get(), GCBlocks.SPACE_TORCH_LIT.get(), Blocks.TORCH);
        }));
        modBus.addListener(FMLLoadCompleteEvent.class, event -> event.enqueueWork(this::postInit));
        TickHandlerServer.register();
        CreativeTabGC.register(modBus);
        AsteroidBlocks.registerMachines(modBus);
        GCBlocks.registerMachines(modBus);
        BlockUnlitTorch.registerPlayerUpdates();
        GCItems.registerDeferredItems(modBus);
        GCBlockEntities.register(modBus);
        AsteroidsTickHandlerServer.register();
        AsteroidsPlayerHandler.register();
        VenusAcid.register(modBus);
        MarsSludge.register(modBus);
        GCProcessFluids.register(modBus);
        GCFluids.register(modBus);
        micdoodle8.mods.galacticraft.core.world.gen.OilDepositFeature.register(modBus);
        OverworldGenerator.register(modBus);
        GCTriggers.register(modBus);
        micdoodle8.mods.galacticraft.core.world.gen.MoonChunkGenerator.register(modBus);
        micdoodle8.mods.galacticraft.core.world.gen.MapGenVillageMoon.register(modBus);
        micdoodle8.mods.galacticraft.core.world.gen.dungeon.PlanetDungeonStructure.registerMoon(modBus);
        micdoodle8.mods.galacticraft.core.world.gen.BiomeDecoratorMoon.register(modBus);
        BlockGrating.register(modBus);
        GCMachineMenus.register(modBus);
        NeoForge.EVENT_BUS.addListener(PlayerWakeUpEvent.class, EventHandlerMars::onPlayerWakeUp);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent.class, event -> {
            var sleeper = event.getEntity();
            sleeper.getSleepingPos().ifPresent(pos -> {
                if (sleeper.level().getBlockEntity(pos) instanceof TileEntityCryogenicChamber)
                {
                    event.setContinueSleeping(true);
                }
            });
        });
        GCEntityTypes.register(modBus);
        GCSounds.register(modBus);
        CanisterRecipes.register(modBus);
        EmergencyKitRecipe.register(modBus);
        IngredientAdvancedMetal.register(modBus);
        IngredientSilicon.register(modBus);
        LegacyStackIngredient.register(modBus);
        ConditionEnabled.register(modBus);
        ConfigurableOutputRecipe.register(modBus);
        NeoForge.EVENT_BUS.addListener(AnvilUpdateEvent.class, ItemGCArmor::onAnvilUpdate);
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            NeoForge.EVENT_BUS.addListener(SubmitCustomGeometryEvent.class, event -> {
                var camera = event.getLevelRenderState().cameraRenderState;
                if (camera != null && camera.pos != null)
                {
                    micdoodle8.mods.galacticraft.core.client.FootprintRenderer.submit(event.getSubmitNodeCollector(), camera.pos);
                    micdoodle8.mods.galacticraft.planets.venus.client.TickHandlerClientVenus.submitLightning(event.getSubmitNodeCollector(), camera.pos);
                }
            });
            EventHandlerGC.Client.registerItemDataInitialization();
            micdoodle8.mods.galacticraft.core.client.SkyProviderOrbit.register();
            micdoodle8.mods.galacticraft.core.client.PlanetSky.register();
            micdoodle8.mods.galacticraft.core.client.SkyProviderOverworld.register();
            EventHandlerGC.Client.register();
            TickHandlerClient.register();
            KeyHandlerClient.register();
            AtmosphericSounds.register();
            MusicTickerGC.register();
            OverlaySensorGlasses.register();
            OverlayOxygenTanks.register();
            OverlayLaunchCountdown.register();
            OverlayLander.register();
            micdoodle8.mods.galacticraft.core.client.gui.overlay.OverlaySubmergedFluid.register();
            modBus.addListener(RegisterMenuScreensEvent.class, GCMachineScreens::register);
            RenderLander.register();
            RenderMeteor.register();
            RenderFlag.register();
            FlagHandAnimation.register(modBus);
            RenderSchematic.register();
            micdoodle8.mods.galacticraft.core.client.render.entities.RenderPlayerGC.register();
            ClientProxyCore.registerBlockColors();
            modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event ->
                event.register(List.of(BlockFallenMeteor::colorMultiplier),
                    GCBlocks.FALLEN_METEOR.get()));
            RenderMeteorChunk.register();
            RenderParaChest.register();
            RenderBuggy.register();
            RenderDescentVehicle.register();
            RenderStandardRocket.register();
            RenderAstroMiner.register();
            RenderSmallAsteroid.register();
            RenderGrapple.register();
            RocketItemModel.register();
            micdoodle8.mods.galacticraft.core.client.render.item.DungeonFinderItemModel.register();
            ItemModelBuggy.register();
            LegacyVariantModelProperty.register(modBus);
            LayerPlayerProtection.register();
            LayerOxygenEquipment.register();
            LayerFrequencyModule.register();
            AsteroidsItemModels.register();
            RenderSpiderQueen.register();
            RenderWebShot.register();
            RenderJuicer.register();
            RenderEvolvedEnderman.register();
            RenderEvolvedZombie.register();
            RenderEvolvedCreeper.register();
            RenderEvolvedSpider.register();
            RenderEvolvedWitch.register();
            RenderAlienVillager.register();
            RenderEvolvedSkeleton.register();
            RenderEvolvedSkeletonBoss.register();
            RenderCreeperBoss.register();
            RenderSlimeling.register();
            RenderSludgeling.register();
            modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                    event.registerEntityRenderer(GCEntityTypes.PROJECTILE_TNT.get(), ThrownItemRenderer::new));
            RenderTier3Rocket.register();
            modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
                    event.registerEntityRenderer(GCEntityTypes.CELESTIAL_SCREEN.get(), net.minecraft.client.renderer.entity.NoopRenderer::new));
            OverlayRocket.register();
            OverlayDockingRocket.register();
            TileEntityTreasureChestRenderer.register();
            TileEntitySolarPanelRenderer.register();
            TileEntityLaserTurretRenderer.register();
            TileEntityMinerBaseRenderer.register();
            TileEntityShortRangeTelepadRenderer.register();
            TileEntityBeamReflectorRenderer.register();
            TileEntityBeamReceiverRenderer.register();
            TileEntityPlatformRenderer.register();
            TileEntityDishRenderer.register();
            TileEntityArclampRenderer.register();
            TileEntityPanelLightRenderer.register();
            TileEntityScreenRenderer.register();
            TileEntityBubbleProviderRenderer.register();
            TileEntityEmergencyBoxRenderer.register();
            TileEntityFluidTankRenderer.register();
            TileEntityFluidPipeRenderer.register();
        }
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, GalacticraftCore::registerCommands);
    }

    private static boolean itemDataInitialized;

    public static synchronized void initializeItemData()
    {
        if (itemDataInitialized)
        {
            return;
        }

        GCItems.initSchematicItems();
        GalacticraftRegistry.addDungeonLoot(1, new ItemStack(GCItems.schematic, 1));
        GalacticraftRegistry.addDungeonLoot(1, GCItemData.fromLegacyMetadata(GCItems.schematic, 1, 1));
        GCCoreUtil.createQueuedItemStacks();
        GCItems.initItemChanges();
        GCBlocks.oreDictRegistrations();
        GCItems.oreDictRegistrations();
        CompatibilityManager.registerLegacyCoalTags();
        GalacticraftPlanets.initializeItemData();
        handler.registerItemChanges();
        RecipeManagerGC.addUniversalRecipes();
        RecipeManagerGC.setConfigurableRecipes();
        RecipeManagerAsteroids.addUniversalRecipes();
        RecipeManagerMars.addUniversalRecipes();
        RecipeManagerVenus.addUniversalRecipes();
        registerGear();
        NasaWorkbenchRecipes.registerCoreRecipes();
        NasaWorkbenchRecipes.registerMarsRecipes();
        NasaWorkbenchRecipes.registerAsteroidsRecipes();
        SchematicRegistry.registerSchematicRecipe(new SchematicRocketT1());
        SchematicRegistry.registerSchematicRecipe(new SchematicMoonBuggy());
        SchematicRegistry.registerSchematicRecipe(new SchematicTier2Rocket());
        SchematicRegistry.registerSchematicRecipe(new SchematicCargoRocket());
        SchematicRegistry.registerSchematicRecipe(new SchematicTier3Rocket());
        SchematicRegistry.registerSchematicRecipe(new SchematicAstroMiner());
        SchematicRegistry.registerSchematicRecipe(new SchematicAdd());
        RecipeManagerGC.loadCompatibilityRecipes();
        TileEntityDeconstructor.initialiseRecipeList();
        TileEntityDeconstructor.initialiseRecipeListPlanets();
        itemDataInitialized = true;
    }

    private static void registerBlocksAndItems(RegisterEvent event)
    {
        if (event.getRegistryKey().equals(Registries.BLOCK))
        {
            GCBlocks.initBlocks();
            MarsBlocks.initBlocks();
            AsteroidBlocks.initBlocks();
            AsteroidBlocks.registerBlocks();
            VenusBlocks.initBlocks();
            GCBlocks.doOtherModsTorches();
            event.register(Registries.BLOCK, GCBlocks::registerBlocks);
            CompatibilityManager.registerMicroBlocks();
        }
        else if (event.getRegistryKey().equals(Registries.ITEM))
        {
            GCBlocks.registerBlockItems();
            GCItems.initItems();
            MarsItems.initItems();
            AsteroidsItems.initItems();
            VenusItems.initItems();
            event.register(Registries.ITEM, GCItems::registerItems);
        }
    }

    private static void registerCommands(RegisterCommandsEvent event)
    {
        new CommandSpaceStationAddOwner().register(event.getDispatcher());
        new CommandSpaceStationChangeOwner().register(event.getDispatcher());
        new CommandSpaceStationRemoveOwner().register(event.getDispatcher());
        new CommandPlanetTeleport().register(event.getDispatcher());
        new CommandKeepDim().register(event.getDispatcher());
        new CommandGCInv().register(event.getDispatcher());
        new CommandGCHelp().register(event.getDispatcher());
        new CommandGCKit().register(event.getDispatcher());
        new CommandGCHouston().register(event.getDispatcher());
        new CommandGCEnergyUnits().register(event.getDispatcher());
        new CommandJoinSpaceRace().register(event.getDispatcher());
    }

    private void preInit()
    {

        if (CompatibilityManager.isSmartMovingLoaded || CompatibilityManager.isWitcheryLoaded)
        {
            isHeightConflictingModInstalled = true;
        }

        GalacticraftCore.solarSystemSol = new SolarSystem("sol", "milky_way").setMapPosition(new Vector3(0.0F, 0.0F, 0.0F));
        GalacticraftCore.planetOverworld = (Planet) new Planet("overworld").setParentSolarSystem(GalacticraftCore.solarSystemSol).setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(0.0F);
        GalacticraftCore.moonMoon = (Moon) new Moon("moon").setParentPlanet(GalacticraftCore.planetOverworld).setRelativeSize(0.2667F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(13F, 13F)).setRelativeOrbitTime(1 / 0.01F);
        GalacticraftCore.satelliteSpaceStation = (Satellite) new Satellite("spacestation.overworld").setParentBody(GalacticraftCore.planetOverworld).setRelativeSize(0.2667F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(9F, 9F)).setRelativeOrbitTime(1 / 0.05F);

        new EventHandlerGC().register();
        GalacticraftCore.proxy.preInit();

        this.handleConfigFilenameChange();

    }

    private void init()
    {
        GalacticraftCore.proxy.init();


        Star starSol = (Star) new Star("sol").setParentSolarSystem(GalacticraftCore.solarSystemSol).setTierRequired(-1);
        starSol.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/sun.png"));
        GalacticraftCore.solarSystemSol.setMainStar(starSol);

        GalacticraftCore.planetOverworld.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/earth.png"));
        GalacticraftCore.planetOverworld.setDimensionInfo(ConfigManagerCore.idDimensionOverworld, Level.OVERWORLD, false).setTierRequired(1);
        GalacticraftCore.planetOverworld.atmosphereComponent(EnumAtmosphericGas.NITROGEN).atmosphereComponent(EnumAtmosphericGas.OXYGEN).atmosphereComponent(EnumAtmosphericGas.ARGON).atmosphereComponent(EnumAtmosphericGas.WATER);
        GalacticraftCore.planetOverworld.addChecklistKeys("equip_parachute");

        GalacticraftCore.moonMoon.setDimensionInfo(ConfigManagerCore.idDimensionMoon, GCDimensions.MOON).setTierRequired(1);
        GalacticraftCore.moonMoon.setSurfaceBlocks(List.of(GCBlocks.blockMoon));
        GalacticraftCore.moonMoon.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/moon.png"));
        GalacticraftCore.moonMoon.setAtmosphere(new AtmosphereInfo(false, false, false, 0.0F, 0.0F, 0.0F));
        GalacticraftCore.moonMoon.addChecklistKeys("equip_oxygen_suit");

        GalacticraftCore.satelliteSpaceStation.setDimensionInfo(ConfigManagerCore.idDimensionOverworldOrbit, ConfigManagerCore.idDimensionOverworldOrbitStatic).setTierRequired(1);
        GalacticraftCore.satelliteSpaceStation.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/space_station.png"));
        GalacticraftCore.satelliteSpaceStation.setAtmosphere(new AtmosphereInfo(false, false, false, 0.0F, 0.1F, 0.02F));
        GalacticraftCore.satelliteSpaceStation.addChecklistKeys("equip_oxygen_suit", "create_grapple");

        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, ChunkLoadingCallback::restoreControllers);

        ChunkPowerHandler.initiate();


        GalaxyRegistry.register(GalacticraftCore.solarSystemSol);
        GalaxyRegistry.register(GalacticraftCore.planetOverworld);
        GalaxyRegistry.register(GalacticraftCore.moonMoon);
        GalaxyRegistry.register(GalacticraftCore.satelliteSpaceStation);
        GalacticraftRegistry.registerTeleportType(Level.OVERWORLD, new TeleportTypeOverworld());
        GalacticraftRegistry.registerOrbitTeleportType(new TeleportTypeOrbit());
        GalacticraftRegistry.registerTeleportType(GCDimensions.MOON, new TeleportTypeMoon());

        GCFluids.registerDispenserBehaviours();


    }

    private void postInit()
    {
        GalacticraftCore.planetMercury = makeDummyPlanet("mercury", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetMercury != null)
        {
            GalacticraftCore.planetMercury.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(1.45F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(0.5F, 0.5F)).setRelativeOrbitTime(0.24096385542168674698795180722892F);
        }
        GalacticraftCore.planetVenus = makeDummyPlanet("venus", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetVenus != null)
        {
            GalacticraftCore.planetVenus.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(2.0F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(0.75F, 0.75F)).setRelativeOrbitTime(0.61527929901423877327491785323111F);
        }
        GalacticraftCore.planetMars = makeDummyPlanet("mars", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetMars != null)
        {
            GalacticraftCore.planetMars.setRingColorRGB(0.67F, 0.1F, 0.1F).setPhaseShift(0.1667F).setRelativeSize(0.5319F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(1.25F, 1.25F)).setRelativeOrbitTime(1.8811610076670317634173055859803F);
        }
        GalacticraftCore.planetJupiter = makeDummyPlanet("jupiter", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetJupiter != null)
        {
            GalacticraftCore.planetJupiter.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift((float) Math.PI).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(1.5F, 1.5F)).setRelativeOrbitTime(11.861993428258488499452354874042F);
        }
        GalacticraftCore.planetSaturn = makeDummyPlanet("saturn", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetSaturn != null)
        {
            GalacticraftCore.planetSaturn.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(5.45F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(1.75F, 1.75F)).setRelativeOrbitTime(29.463307776560788608981380065717F);
        }
        GalacticraftCore.planetUranus = makeDummyPlanet("uranus", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetUranus != null)
        {
            GalacticraftCore.planetUranus.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(1.38F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(2.0F, 2.0F)).setRelativeOrbitTime(84.063526834611171960569550930997F);
        }
        GalacticraftCore.planetNeptune = makeDummyPlanet("neptune", GalacticraftCore.solarSystemSol);
        if (GalacticraftCore.planetNeptune != null)
        {
            GalacticraftCore.planetNeptune.setRingColorRGB(0.1F, 0.9F, 0.6F).setPhaseShift(1.0F).setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(2.25F, 2.25F)).setRelativeOrbitTime(164.84118291347207009857612267251F);
        }

        NeoForge.EVENT_BUS.addListener(GCCoreEventPopulate.Post.class, new OreGenOtherMods()::onPlanetDecorated);

        GalacticraftCore.proxy.postInit();

        ArrayList<CelestialBody> cBodyList = new ArrayList<>();
        cBodyList.addAll(GalaxyRegistry.getPlanets());
        cBodyList.addAll(GalaxyRegistry.getMoons());

        for (CelestialBody body : cBodyList)
        {
            if (body.getSurfaceBlocks() != null)
            {
                TransformerHooks.spawnListAE2_GC.addAll(body.getSurfaceBlocks());
            }
        }

        CompatibilityManager.checkForCompatibleMods();
        if (!CompatibilityManager.useAluDust())
        {
            GCItems.hiddenItems.add(GCItems.ic2compat);
        }
        GalaxyRegistry.refreshGalaxies();

        // demo
        // Note: add-ons can register their own screens in postInit by calling
        // GalacticraftRegistry.registerScreen(IGameScreen) like this.
        // [Called on both client and server: do not include any client-specific
        // code in the new game screen's constructor method.]

        try
        {
            jpgWriter = ImageIO.getImageWritersByFormatName("jpg").next();
            writeParam = jpgWriter.getDefaultWriteParam();
            writeParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            writeParam.setCompressionQuality(1.0f);
            enableJPEG = true;
        } catch (UnsatisfiedLinkError e)
        {
            GalacticraftCore.logger.error("Error initialising JPEG compressor - this is likely caused by OpenJDK - see https://wiki.micdoodle8.com/wiki/Compatibility#For_clients_running_OpenJDK");
            e.printStackTrace();
        }
    }

    public void onServerStarting(ServerStartingEvent event)
    {
        GCCoreUtil.notifyStarted(event.getServer());
        File worldFolder = event.getServer().getWorldPath(LevelResource.ROOT).toFile();
        moveLegacyGCFileLocations(worldFolder);

        WorldUtil.initialiseDimensionNames();
        WorldUtil.registerSpaceStations(event.getServer(), new File(worldFolder, "galacticraft"));

        ArrayList<CelestialBody> cBodyList = new ArrayList<>();
        cBodyList.addAll(GalaxyRegistry.getPlanets());
        cBodyList.addAll(GalaxyRegistry.getMoons());

        for (CelestialBody body : cBodyList)
        {
            if (body.shouldAutoRegister())
            {
                if (!WorldUtil.registerPlanet(body, 0))
                {
                    body.setUnreachable();
                }
            }
        }
    }

    private void handleConfigFilenameChange()
    {
        File oldCoreConfig = new File(FMLPaths.CONFIGDIR.get().toFile(), Constants.OLD_CONFIG_FILE);
        File oldChunkLoaderConfig = new File(FMLPaths.CONFIGDIR.get().toFile(), Constants.OLD_CHUNKLOADER_CONFIG_FILE);

        File coreConfig = new File(FMLPaths.CONFIGDIR.get().toFile(), Constants.CONFIG_FILE);
        File chunkLoaderConfig = new File(FMLPaths.CONFIGDIR.get().toFile(), Constants.CHUNKLOADER_CONFIG_FILE);

        ConfigManagerCore.initialize(coreConfig.toPath().resolveSibling("core.toml"), coreConfig.toPath(), oldCoreConfig.toPath());
        ChunkLoadingCallback.loadConfig(chunkLoaderConfig.toPath(), oldChunkLoaderConfig.toPath());
    }

    private void moveLegacyGCFileLocations(File worldFolder)
    {
        File destFolder = new File(worldFolder, "galacticraft");
        if (!destFolder.exists())
        {
            if (!destFolder.mkdirs())
                return;
        }
        File dataFolder = new File(worldFolder, "data");
        if (!dataFolder.exists())
            return;

        moveGCFile(new File(dataFolder, "GCAsteroidData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCSpaceRaceData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCSpinData.dat"), destFolder);
        moveGCFile(new File(dataFolder, "GCInv_savefile.dat"), destFolder);
        String[] names = dataFolder.list();
        for (String name : names)
        {
            if (name.startsWith("spacestation_") && name.endsWith(".dat"))
            {
                moveGCFile(new File(dataFolder, name), destFolder);
            }
        }
    }

    private void moveGCFile(File file, File destFolder)
    {
        if (file.exists())
        {
            File destPath = new File(destFolder, file.getName());
            if (destPath.exists())
            {
                GalacticraftCore.logger.info("Deleting duplicate Galacticraft data file: " + file.getName());
                file.delete();
                return;
            }
            try
            {
                java.nio.file.Files.move(file.toPath(), destPath.toPath());
            } catch (IOException e)
            {
                e.printStackTrace();
            }
        }
    }

    public void onServerStopping(ServerStoppingEvent var1)
    {
        MapUtil.saveMapProgress();
    }

    public void onServerStop(ServerStoppedEvent var1)
    {
        // Unregister dimensions
        WorldUtil.unregisterPlanets();
        WorldUtil.unregisterSpaceStations();
        GCCoreUtil.notifyStarted(null);
    }

    private static void registerGear()
    {
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_MASK, EnumExtendedInventorySlot.MASK, GCItems.oxMask);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_GEAR, EnumExtendedInventorySlot.GEAR, GCItems.oxygenGear);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_LIGHT, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankLight);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_LIGHT, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankLight);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_MEDIUM, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankMedium);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_MEDIUM, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankMedium);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_HEAVY, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxTankHeavy);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_HEAVY, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxTankHeavy);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_INFINITE, EnumExtendedInventorySlot.LEFT_TANK, GCItems.oxygenCanisterInfinite);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_OXYGEN_TANK_INFINITE, EnumExtendedInventorySlot.RIGHT_TANK, GCItems.oxygenCanisterInfinite);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_PARACHUTE, EnumExtendedInventorySlot.PARACHUTE, GCItems.parachute);
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_FREQUENCY_MODULE, EnumExtendedInventorySlot.FREQUENCY_MODULE, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 19));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_HELMET, EnumExtendedInventorySlot.THERMAL_HELMET, new ItemStack(AsteroidsItems.thermalPadding, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_CHESTPLATE, EnumExtendedInventorySlot.THERMAL_CHESTPLATE, GCItemData.fromLegacyMetadata(AsteroidsItems.thermalPadding, 1, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_LEGGINGS, EnumExtendedInventorySlot.THERMAL_LEGGINGS, GCItemData.fromLegacyMetadata(AsteroidsItems.thermalPadding, 1, 2));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T1_BOOTS, EnumExtendedInventorySlot.THERMAL_BOOTS, GCItemData.fromLegacyMetadata(AsteroidsItems.thermalPadding, 1, 3));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_SHIELD_CONTROLLER, EnumExtendedInventorySlot.SHIELD_CONTROLLER, new ItemStack(VenusItems.basicItem, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_HELMET, EnumExtendedInventorySlot.THERMAL_HELMET, new ItemStack(VenusItems.thermalPaddingTier2, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_CHESTPLATE, EnumExtendedInventorySlot.THERMAL_CHESTPLATE, GCItemData.fromLegacyMetadata(VenusItems.thermalPaddingTier2, 1, 1));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_LEGGINGS, EnumExtendedInventorySlot.THERMAL_LEGGINGS, GCItemData.fromLegacyMetadata(VenusItems.thermalPaddingTier2, 1, 2));
        GalacticraftRegistry.registerGear(Constants.GEAR_ID_THERMAL_PADDING_T2_BOOTS, EnumExtendedInventorySlot.THERMAL_BOOTS, GCItemData.fromLegacyMetadata(VenusItems.thermalPaddingTier2, 1, 3));
    }

    private static void registerCoreGameScreens()
    {
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            IGameScreen rendererBasic = new GameScreenBasic();
            IGameScreen rendererCelest = new GameScreenCelestial();
            // Type 0 - blank
            GalacticraftRegistry.registerScreen(rendererBasic);
            // Type 1 - local satellite view
            GalacticraftRegistry.registerScreen(rendererBasic);
            // Type 2 - solar system
            GalacticraftRegistry.registerScreen(rendererCelest);
            // Type 3 - local planet
            GalacticraftRegistry.registerScreen(rendererCelest);
            // Type 4 - render test
            GalacticraftRegistry.registerScreen(rendererCelest);
            GalacticraftRegistry.registerScreen(new GameScreenText());
        }
        else
        {
            GalacticraftRegistry.registerScreensServer(6);
        }
    }

    private Planet makeDummyPlanet(String name, SolarSystem system)
    {
        // Loop through all planets to make sure it's not registered as a
        // reachable dimension first
        for (CelestialObject body : new ArrayList<>(GalaxyRegistry.getPlanets()))
        {
            if (body.isEqualTo(CelestialType.PLANET, name))
            {
                if (((Planet) body).getParentSolarSystem() == system)
                {
                    return null;
                }
            }
        }

        Planet planet = new Planet(name).setParentSolarSystem(system);
        planet.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/" + name + ".png"));
        GalaxyRegistry.register(planet);
        return planet;
    }
}
