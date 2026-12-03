/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.fml.LogicalSide;
import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.GuiIdsPlanets;
import micdoodle8.mods.galacticraft.planets.IPlanetsModuleClient;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.client.fx.EntityFXTeleport;
import micdoodle8.mods.galacticraft.planets.asteroids.client.gui.GuiShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityEntryPod;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityGrapple;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntitySmallAsteroid;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReceiver;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityBeamReflector;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityMinerBase;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.mars.client.fx.EntityCryoFX;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class AsteroidsModuleClient implements IPlanetsModuleClient
{

    @Override
    public void preInit()
    {
    }


    @Override
    public void init()
    {
    }

    @Override
    public void postInit()
    {

//        if (Loader.isModLoaded("craftguide"))
//        {
//            CraftGuideIntegration.register();
//        }
    }

    @Override
    public void getGuiIDs(List<Integer> idList)
    {
        idList.add(GuiIdsPlanets.MACHINE_ASTEROIDS);
    }

    @Override
    public Object getGuiElement(LogicalSide side, int ID, Player player, Level world, int x, int y, int z)
    {
        BlockEntity tile = world.getBlockEntity(new BlockPos(x, y, z));

        switch (ID)
        {
            case GuiIdsPlanets.MACHINE_ASTEROIDS:

                if (tile instanceof TileEntityShortRangeTelepad)
                {
                    return new GuiShortRangeTelepad(player.getInventory(), ((TileEntityShortRangeTelepad) tile));
                }

                break;
        }

        return null;
    }

    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object... extraData)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc != null && mc.getCameraEntity() != null && mc.particleEngine != null)
        {
            double dX = mc.getCameraEntity().getX() - position.x;
            double dY = mc.getCameraEntity().getY() - position.y;
            double dZ = mc.getCameraEntity().getZ() - position.z;
            Particle particle = null;
            double viewDistance = 64.0D;

            if (dX * dX + dY * dY + dZ * dZ < viewDistance * viewDistance)
            {
                if (particleID.equals("portalBlue"))
                {
                    particle = new EntityFXTeleport(mc.level, position, motion, (TileEntityShortRangeTelepad) extraData[0], (Boolean) extraData[1]);
                } else if (particleID.equals("cryoFreeze"))
                {
                    particle = new EntityCryoFX(mc.level, position, motion);
                }
            }

            if (particle != null)
            {
                mc.particleEngine.add(particle);
            }
        }
    }
}
