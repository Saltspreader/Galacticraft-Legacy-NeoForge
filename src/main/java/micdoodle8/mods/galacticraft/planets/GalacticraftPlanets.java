/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;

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

    public GalacticraftPlanets(FMLJavaModLoadingContext context)
    {
        instance = this;
        proxy = FMLEnvironment.dist == Dist.CLIENT ? new PlanetsProxyClient() : new PlanetsProxy();
        logger = new GalacticLog(this);
        commonModules.add(new MarsModule());
        micdoodle8.mods.galacticraft.core.world.gen.dungeon.PlanetDungeonStructure.registerMars(context);
        micdoodle8.mods.galacticraft.planets.mars.world.gen.MarsChunkGenerator.register(context);
        micdoodle8.mods.galacticraft.planets.mars.world.gen.MarsOreFeature.register(context);
        commonModules.add(new AsteroidsModule());
        micdoodle8.mods.galacticraft.planets.asteroids.world.gen.ChunkProviderAsteroids.register(context);
        micdoodle8.mods.galacticraft.planets.asteroids.world.gen.base.MapGenAbandonedBase.register(context);
        commonModules.add(new VenusModule());
        micdoodle8.mods.galacticraft.planets.venus.world.gen.ChunkProviderVenus.register(context);
        micdoodle8.mods.galacticraft.planets.venus.world.gen.BiomeDecoratorVenus.register(context);
        micdoodle8.mods.galacticraft.planets.venus.world.gen.dungeon.MapGenDungeonVenus.register(context);
        ServerStartingEvent.BUS.addListener(this::serverStarting);
        ServerStartedEvent.BUS.addListener(this::serverInit);
        this.registerConfig(context);
        GalacticraftPlanets.proxy.preInit();
        FMLCommonSetupEvent.getBus(context.getModBusGroup()).addListener(event -> event.enqueueWork(this::init));
        FMLLoadCompleteEvent.getBus(context.getModBusGroup()).addListener(event -> event.enqueueWork(this::postInit));
    }

    private void registerConfig(FMLJavaModLoadingContext context)
    {
        Path config = FMLPaths.CONFIGDIR.get();
        Path combined = config.resolve(Constants.PLANETS_CONFIG_FILE);
        Path previous = config.resolve("Galacticraft/planets.conf");
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("mars");
        ConfigManagerMars.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/mars.conf"))));
        builder.pop();
        builder.push("asteroids");
        ConfigManagerAsteroids.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/asteroids.conf"))));
        builder.pop();
        builder.push("venus");
        ConfigManagerVenus.define(builder, new PlanetConfigMigration(List.of(combined, previous, config.resolve("Galacticraft/venus.conf"))));
        builder.pop();

        ForgeConfigSpec spec = builder.build();
        ModConfigEvent.Loading.getBus(context.getModBusGroup()).addListener(event -> loadConfig(event, spec));
        ModConfigEvent.Reloading.getBus(context.getModBusGroup()).addListener(event -> loadConfig(event, spec));
        context.registerConfig(ModConfig.Type.COMMON, spec, "galacticraft-planets.toml");
    }

    private static void loadConfig(ModConfigEvent event, ForgeConfigSpec spec)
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
