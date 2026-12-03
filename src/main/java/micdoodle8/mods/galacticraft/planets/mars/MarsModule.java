/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.fml.LogicalSide;
import java.lang.reflect.Method;
import java.util.List;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.world.AtmosphereInfo;
import micdoodle8.mods.galacticraft.api.world.EnumAtmosphericGas;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.event.EventLandingPadRemoval;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.GuiIdsPlanets;
import micdoodle8.mods.galacticraft.planets.IPlanetsModule;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.dimension.TeleportTypeMars;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.recipe.RecipeManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

public class MarsModule implements IPlanetsModule
{


    public static Planet planetMars;

    @Override
    public void preInit()
    {
        MarsModule.planetMars = (Planet) new Planet("mars").setParentSolarSystem(GalacticraftCore.solarSystemSol).setRingColorRGB(0.67F, 0.1F, 0.1F).setPhaseShift(0.1667F).setRelativeSize(0.5319F)
            .setRelativeDistanceFromCenter(new CelestialBody.ScalableDistance(1.25F, 1.25F)).setRelativeOrbitTime(1.8811610076670317634173055859803F);

        EventHandlerMars eventHandler = new EventHandlerMars();
        NeoForge.EVENT_BUS.addListener(GCCoreEventPopulate.Post.class, eventHandler::onPlanetDecorated);
        NeoForge.EVENT_BUS.addListener(LivingDeathEvent.class, eventHandler::onLivingDeath);
        NeoForge.EVENT_BUS.addListener(EventLandingPadRemoval.class, eventHandler::onLandingPadRemoved);
    }

    @Override
    public void init()
    {
        this.registerMicroBlocks();


        this.registerCreatures();
        this.registerOtherEntities();

        MarsModule.planetMars.setBodyIcon(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/mars.png"));
        MarsModule.planetMars.setDimensionInfo(ConfigManagerMars.dimensionIDMars, GCPlanetDimensions.MARS).setTierRequired(2);
        MarsModule.planetMars.setSurfaceBlocks(java.util.List.of(MarsBlocks.marsBlock));
        MarsModule.planetMars.setAtmosphere(new AtmosphereInfo(false, false, false, -1.0F, 0.3F, 0.1F));
        MarsModule.planetMars.atmosphereComponent(EnumAtmosphericGas.CO2).atmosphereComponent(EnumAtmosphericGas.ARGON).atmosphereComponent(EnumAtmosphericGas.NITROGEN);
        MarsModule.planetMars.addChecklistKeys("equip_oxygen_suit", "thermal_padding");

        GalaxyRegistry.register(MarsModule.planetMars);
        GalacticraftRegistry.registerTeleportType(GCPlanetDimensions.MARS, new TeleportTypeMars());

    }

    @Override
    public void initializeItemData()
    {
        MarsBlocks.oreDictRegistration();
        GalacticraftRegistry.addDungeonLoot(2, new ItemStack(MarsItems.schematic, 1));
        GalacticraftRegistry.addDungeonLoot(2, GCItemData.fromLegacyMetadata(MarsItems.schematic, 1, 1));
        GalacticraftRegistry.addDungeonLoot(2, GCItemData.fromLegacyMetadata(MarsItems.schematic, 1, 2));
    }

    @Override
    public void postInit()
    {
        RecipeManagerMars.loadCompatibilityRecipes();
    }

    @Override
    public void serverStarting(ServerStartingEvent event)
    {
    }

    @Override
    public void serverInit(ServerStartedEvent event)
    {

    }

    private void registerMicroBlocks()
    {
        try
        {
            Class<?> clazz = Class.forName("codechicken.microblock.MicroMaterialRegistry");
            if (clazz != null)
            {
                Method registerMethod = null;
                Method[] methodz = clazz.getMethods();
                for (Method m : methodz)
                {
                    if (m.getName().equals("registerMaterial"))
                    {
                        registerMethod = m;
                        break;
                    }
                }
                Class<?> clazzbm = Class.forName("codechicken.microblock.BlockMicroMaterial");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 4), "tile.mars.marscobblestone");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 5), "tile.mars.marsgrass");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 6), "tile.mars.marsdirt");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 7), "tile.mars.marsdungeon");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 8), "tile.mars.marsdeco");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(MarsBlocks.marsBlock, 9), "tile.mars.marsstone");
            }
        } catch (Exception e)
        {
        }
    }

    public void registerCreatures()
    {
    }

    public void registerOtherEntities()
    {
    }

    @Override
    public void getGuiIDs(List<Integer> idList)
    {
        idList.add(GuiIdsPlanets.MACHINE_MARS);
    }

    @Override
    public Object getGuiElement(LogicalSide side, int ID, Player player, Level world, int x, int y, int z)
    {
        if (side == LogicalSide.SERVER)
        {
            BlockPos pos = new BlockPos(x, y, z);
            BlockEntity tile = world.getBlockEntity(pos);

            if (ID == GuiIdsPlanets.MACHINE_MARS)
            {
                if (tile instanceof TileEntityLaunchController)
                {
                    return new ContainerLaunchController(player.getInventory(), (TileEntityLaunchController) tile, player);

                }
            }
        }

        return null;
    }

}
