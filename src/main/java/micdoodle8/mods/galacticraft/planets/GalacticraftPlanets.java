/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GalacticLog;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.MarsModule;
import micdoodle8.mods.galacticraft.planets.venus.ConfigManagerVenus;
import micdoodle8.mods.galacticraft.planets.venus.VenusModule;

@Mod(Constants.MOD_ID_PLANETS)
public class GalacticraftPlanets
{

    public static final String NAME = "Galacticraft Planets";

    public static GalacticraftPlanets instance;

    public static List<IPlanetsModule> commonModules = new ArrayList<>();
    public static List<IPlanetsModuleClient> clientModules = new ArrayList<>();

    public static final String ASSET_PREFIX = "galacticraftplanets";
    public static final String TEXTURE_PREFIX = ASSET_PREFIX + ":";

    public static PlanetsProxy proxy;

    public static GalacticLog logger;

    public GalacticraftPlanets(IEventBus modBus, ModContainer container)
    {
        instance = this;
        proxy = FMLEnvironment.getDist() == Dist.CLIENT ? new PlanetsProxyClient() : new PlanetsProxy();
        logger = new GalacticLog(this);
        commonModules.add(new MarsModule());
        micdoodle8.mods.galacticraft.core.world.gen.dungeon.PlanetDungeonStructure.registerMars(modBus);
        micdoodle8.mods.galacticraft.planets.mars.world.gen.MarsChunkGenerator.register(modBus);
        micdoodle8.mods.galacticraft.planets.mars.world.gen.MarsOreFeature.register(modBus);
        commonModules.add(new AsteroidsModule());
        micdoodle8.mods.galacticraft.planets.asteroids.world.gen.ChunkProviderAsteroids.register(modBus);
        micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base.MapGenAbandonedBase.register(modBus);
        commonModules.add(new VenusModule());
        micdoodle8.mods.galacticraft.planets.venus.world.gen.ChunkProviderVenus.register(modBus);
        micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeDecoratorVenus.register(modBus);
        micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon.MapGenDungeonVenus.register(modBus);
        NeoForge.EVENT_BUS.addListener(ServerStartingEvent.class, this::serverStarting);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, this::serverInit);
        this.registerConfig(modBus, container);
        GalacticraftPlanets.proxy.preInit();
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(this::init));
        modBus.addListener(FMLLoadCompleteEvent.class, event -> event.enqueueWork(this::postInit));
    }

    private void registerConfig(IEventBus modBus, ModContainer container)
    {
        Path config = FMLPaths.CONFIGDIR.get();
        Path combined = config.resolve(Constants.PLANETS_CONFIG_FILE);
        Path previous = config.resolve("Galacticraft/planets.conf");
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("mars");
        ConfigManagerMars.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/mars.conf"))));
        builder.pop();
        builder.push("asteroids");
        ConfigManagerAsteroids.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/asteroids.conf"))));
        builder.pop();
        builder.push("venus");
        ConfigManagerVenus.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/venus.conf"))));
        builder.pop();

        ModConfigSpec spec = builder.build();
        modBus.addListener(ModConfigEvent.Loading.class, event -> loadConfig(event, spec));
        modBus.addListener(ModConfigEvent.Reloading.class, event -> loadConfig(event, spec));
        container.registerConfig(ModConfig.Type.STARTUP, spec, "galacticraft-planets.toml");
    }

    private static void loadConfig(ModConfigEvent event, ModConfigSpec spec)
    {
        if (event.getConfig().getSpec() == spec)
        {
            ConfigManagerMars.load();
            ConfigManagerAsteroids.load();
            ConfigManagerVenus.load();
        }
    }

    private void init()
    {
        GalacticraftPlanets.proxy.init();

    }

    private void postInit()
    {
        GalacticraftPlanets.proxy.postInit();
    }

    public static void initializeItemData()
    {
        for (IPlanetsModule module : commonModules)
        {
            module.initializeItemData();
        }
    }

    public void serverStarting(ServerStartingEvent event)
    {
        GalacticraftPlanets.proxy.serverStarting(event);
    }

    public void serverInit(ServerStartedEvent event)
    {
        GalacticraftPlanets.proxy.serverInit(event);
    }

    public static void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData)
    {
        for (IPlanetsModuleClient module : GalacticraftPlanets.clientModules)
        {
            module.spawnParticle(particleID, position, motion, extraData);
        }
    }
}
