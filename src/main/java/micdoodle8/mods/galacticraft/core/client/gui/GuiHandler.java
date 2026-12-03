/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import net.minecraft.world.entity.player.Inventory;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiSchematicTier1Rocket;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiSchematicBuggy;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiSchematicInput;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiSchematicTier2Rocket;
import micdoodle8.mods.galacticraft.planets.mars.client.gui.GuiSchematicCargoRocket;
import micdoodle8.mods.galacticraft.planets.asteroids.client.gui.GuiSchematicTier3Rocket;
import micdoodle8.mods.galacticraft.planets.asteroids.client.gui.GuiSchematicAstroMiner;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.GuiIdsPlanets;
import net.minecraftforge.fml.LogicalSide;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiCrafting;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiJoinSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiNewSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiPreLaunchChecklist;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCrafting;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCrafting;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class GuiHandler
{

    private static final Map<Integer, BiFunction<Inventory, BlockPos, Screen>> SCHEMATIC_SCREENS = new HashMap<>();

    static
    {
        registerSchematicScreen(GuiIdsCore.NASA_WORKBENCH_ROCKET, GuiSchematicTier1Rocket::new);
        registerSchematicScreen(GuiIdsCore.NASA_WORKBENCH_BUGGY, GuiSchematicBuggy::new);
        registerSchematicScreen(GuiIdsCore.NASA_WORKBENCH_NEW_SCHEMATIC, GuiSchematicInput::new);
        registerSchematicScreen(GuiIdsPlanets.NASA_WORKBENCH_TIER_2_ROCKET + Constants.MOD_ID_PLANETS.hashCode(), GuiSchematicTier2Rocket::new);
        registerSchematicScreen(GuiIdsPlanets.NASA_WORKBENCH_CARGO_ROCKET + Constants.MOD_ID_PLANETS.hashCode(), GuiSchematicCargoRocket::new);
        registerSchematicScreen(GuiIdsPlanets.NASA_WORKBENCH_TIER_3_ROCKET + Constants.MOD_ID_PLANETS.hashCode(), GuiSchematicTier3Rocket::new);
        registerSchematicScreen(GuiIdsPlanets.NASA_WORKBENCH_ASTRO_MINER + Constants.MOD_ID_PLANETS.hashCode(), GuiSchematicAstroMiner::new);
    }

    public static void registerSchematicScreen(int guiId, BiFunction<Inventory, BlockPos, Screen> factory)
    {
        SCHEMATIC_SCREENS.put(guiId, factory);
    }

    public Object getServerGuiElement(int ID, Player player, Level world, int x, int y, int z)
    {
        ServerPlayer playerBase = PlayerUtil.getPlayerBaseServerFromPlayer(player, false);

        if (playerBase == null)
        {
            player.sendSystemMessage(Component.literal("Galacticraft player instance null server-side. This is a bug."));
            return null;
        }

        GCPlayerStats stats = GCPlayerStats.get(playerBase);

        for (ISchematicPage page : stats.getUnlockedSchematics())
        {
            if (ID == page.getGuiID())
            {
                return page.getResultContainer(playerBase, new BlockPos(x, y, z));
            }
        }

        return null;
    }

    public Object getClientGuiElement(int ID, Player player, Level world, int x, int y, int z)
    {
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.CLIENT)
        {
            return this.getClientGuiElement(ID, player, world, new BlockPos(x, y, z));
        }

        return null;
    }

    private Object getClientGuiElement(int ID, Player player, Level world, BlockPos position)
    {
        LocalPlayer playerClient = PlayerUtil.getPlayerBaseClientFromPlayer(player, false);

        if (ID == GuiIdsCore.GALAXY_MAP)
        {
            return new GuiCelestialSelection(true, null, true);
        } else if (ID == GuiIdsCore.SPACE_RACE_START)
        {
            return new GuiNewSpaceRace(player);
        } else if (ID == GuiIdsCore.SPACE_RACE_JOIN)
        {
            return new GuiJoinSpaceRace(playerClient);
        } else if (ID == GuiIdsCore.PRE_LAUNCH_CHECKLIST)
        {
            ItemStack checkList = GCCoreUtil.getMatchingItemEitherHand(playerClient, GCItems.prelaunchChecklist);
            return new GuiPreLaunchChecklist(WorldUtil.getAllChecklistKeys(),
                checkList == null ? null : GCItemData.read(checkList).getCompound("checklistData").orElse(null));
        }

        if (playerClient != null)
        {
            GCPlayerStatsClient stats = GCPlayerStatsClient.get(playerClient);

            for (ISchematicPage page : stats.getUnlockedSchematics())
            {
                if (ID == page.getGuiID())
                {
                    var factory = SCHEMATIC_SCREENS.get(ID);
                    if (factory == null)
                    {
                        return null;
                    }
                    Screen screen = factory.apply(playerClient.getInventory(), position);

                    if (screen instanceof ISchematicResultPage)
                    {
                        ((ISchematicResultPage) screen).setPageIndex(page.getPageID());
                    }

                    return screen;
                }
            }
        }

        return null;
    }
}
