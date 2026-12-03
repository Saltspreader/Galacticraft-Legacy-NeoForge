/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars;

import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.api.event.wgen.GCCoreEventPopulate;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.client.render.entities.RotatePlayerEvent;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.event.EventLandingPadRemoval;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars.EnumMachineType;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.world.gen.WorldGenEggs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class EventHandlerMars
{

    public void onLivingDeath(LivingDeathEvent event)
    {
        if (event.getSource().is(DamageSourceGC.SLIMELING)
            && event.getSource().getEntity() instanceof EntitySlimeling slimeling
            && !slimeling.level().isClientSide())
        {
            slimeling.kills++;
        }
    }

    public static void onPlayerWakeUp(PlayerWakeUpEvent event)
    {
        var player = event.getEntity();
        if (!(player.level() instanceof ServerLevel level))
        {
            return;
        }
        player.getSleepingPos().ifPresent(pos ->
        {
            if (level.getBlockEntity(pos) instanceof TileEntityCryogenicChamber chamber)
            {
                chamber.setOccupied(false);
                if (!event.wakeImmediately())
                {
                    player.heal(5.0F);
                    GCPlayerStats.get(player).setCryogenicChamberCooldown(6000);
                }
            }
        });
    }

    public static void onPlayerRotate(RotatePlayerEvent event)
    {
        var player = event.getEntity();
        player.getSleepingPos().ifPresent(blockPos ->
        {
            var level = player.level();
            BlockState state = level.getBlockState(blockPos);
            if (state.getBlock() == GCBlocks.fakeBlock && state.getValue(BlockMulti.MULTI_TYPE) == BlockMulti.EnumBlockMultiType.CRYO_CHAMBER)
            {
                if (level.getBlockEntity(blockPos) instanceof TileEntityMulti tile)
                {
                    state = level.getBlockState(tile.mainBlockPosition);
                }
            }

            if (state.getBlock() == MarsBlocks.machine && state.getValue(BlockMachineMars.TYPE) == BlockMachineMars.EnumMachineType.CRYOGENIC_CHAMBER)
            {
                event.shouldRotate = true;
                event.vanillaOverride = true;
            }
        });
    }

    public void onPlanetDecorated(GCCoreEventPopulate.Post event)
    {
        if (event.world instanceof ServerLevelAccessor access
            && access.getLevel().dimension().equals(GCPlanetDimensions.MARS))
        {
            WorldGenEggs eggGenerator = new WorldGenEggs(MarsBlocks.rock);
            int eggsPerChunk = 2;
            BlockPos blockpos;

            for (int eggCount = 0; eggCount < eggsPerChunk; ++eggCount)
            {
                blockpos = event.pos.offset(event.rand.nextInt(16) + 8, event.rand.nextInt(104) + 24, event.rand.nextInt(16) + 8);
                eggGenerator.generate(event.world, event.rand, blockpos);
            }
        }
    }

    public void onLandingPadRemoved(EventLandingPadRemoval event)
    {
        BlockEntity tile = event.world.getBlockEntity(event.pos);

        if (tile instanceof IFuelDock)
        {
            IFuelDock dock = (IFuelDock) tile;

            for (ILandingPadAttachable connectedTile : dock.getConnectedTiles())
            {
                if (connectedTile instanceof TileEntityLaunchController)
                {
                    final TileEntityLaunchController launchController = (TileEntityLaunchController) connectedTile;
                    if (launchController.getEnergyStoredGC() > 0.0F && launchController.launchPadRemovalDisabled && !launchController.getDisabled(0))
                    {
                        event.allow = false;
                        return;
                    }
                    break;
                }
            }
        }
    }
}
