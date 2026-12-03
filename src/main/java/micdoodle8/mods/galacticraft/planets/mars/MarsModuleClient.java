/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.LogicalSide;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.render.entities.RotatePlayerEvent;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.GuiIdsPlanets;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockBasicMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockCavernousVine;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.client.fx.ParticleDrip;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiSlimeling;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiSlimelingFeed;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class MarsModuleClient implements IPlanetsModuleClient
{


    @Override
    public void preInit()
    {
        NeoForge.EVENT_BUS.addListener(RotatePlayerEvent.class, EventHandlerMars::onPlayerRotate);
        NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeCameraAngles.class, MarsModuleClient::orientCryogenicCamera);

    }

    private static void orientCryogenicCamera(ViewportEvent.ComputeCameraAngles event)
    {
        if (event.getCamera().entity() instanceof LocalPlayer player && player.isSleeping()
            && player.getSleepingPos().filter(pos -> player.level().getBlockEntity(pos) instanceof TileEntityCryogenicChamber).isPresent())
        {
            event.setYaw(event.getYaw() + player.getSleepTimer() - 50);
        }
    }

    @Override
    public void init()
    {
    }


    @Override
    public void postInit()
    {
//            IModelCustom chamberModel = AdvancedModelLoader.loadModel(new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "models/chamber.obj"));
//            IModelCustom cargoRocketModel = AdvancedModelLoader.loadModel(new ResourceLocation(GalacticraftPlanets.ASSET_PREFIX, "models/cargoRocket.obj"));
//
//        // Tile Entity Renderers
//            ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCryogenicChamber.class, new TileEntityCryogenicChamberRenderer(chamberModel));
//        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityTerraformer.class, new TileEntityBubbleProviderRenderer<>(0.25F, 1.0F, 0.25F));
//
//        // Entities

        // Add Armor Renderer Prefix
//        RenderingRegistry.addNewArmourRendererPrefix("desh");

    }

    @Override
    public Object getGuiElement(LogicalSide side, int ID, Player player, Level world, int x, int y, int z)
    {
        if (side == LogicalSide.CLIENT)
        {
            BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));

            if (ID == GuiIdsPlanets.MACHINE_MARS)
            {
                if (tile instanceof TileEntityLaunchController)
                {
                    return new GuiLaunchController(player.getInventory(), (TileEntityLaunchController) tile);

                }
            }
        }

        return null;
    }

    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.getCameraEntity() != null && mc.particleEngine != null)
        {
            final double dPosX = mc.getCameraEntity().getX() - position.x;
            final double dPosY = mc.getCameraEntity().getY() - position.y;
            final double dPosZ = mc.getCameraEntity().getZ() - position.z;
            Particle particle = null;
            final double maxDistSqrd = 64.0D;

            if (dPosX * dPosX + dPosY * dPosY + dPosZ * dPosZ < maxDistSqrd * maxDistSqrd)
            {
                if (particleID.equals("sludgeDrip"))
                {
//                    particle = new EntityDropParticleFX(mc.world, position.x, position.y, position.z, Material.WATER); TODO
                } else if (particleID.equals("bacterialDrip"))
                {
                    particle = new ParticleDrip(mc.level, position.x, position.y, position.z);
                }
            }

            if (particle != null)
            {
                mc.particleEngine.add(particle);
            }
        }
    }

    @Override
    public void getGuiIDs(List<Integer> idList)
    {
        idList.add(GuiIdsPlanets.MACHINE_MARS);
    }

    public static void openSlimelingGui(EntitySlimeling slimeling, int gui)
    {
        switch (gui)
        {
            case 0:
                Minecraft.getInstance().gui.setScreen(new GuiSlimeling(slimeling));
                break;
            case 1:
                Minecraft.getInstance().gui.setScreen(new GuiSlimelingFeed(slimeling));
                break;
        }
    }

}
