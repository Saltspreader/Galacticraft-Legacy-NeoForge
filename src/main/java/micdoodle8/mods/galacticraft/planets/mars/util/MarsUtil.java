/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.util;

import java.util.HashMap;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRocketInventory;
import micdoodle8.mods.galacticraft.core.recipe.NasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityLandingBalloons;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSlimeling;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;

public class MarsUtil
{

    public static void addRocketBenchT2Recipe(ItemStack result, HashMap<Integer, ItemStack> input)
    {
        GalacticraftRegistry.addT2RocketRecipe(new NasaWorkbenchRecipe(result, input));
    }

    public static void adCargoRocketRecipe(ItemStack result, HashMap<Integer, ItemStack> input)
    {
        GalacticraftRegistry.addCargoRocketRecipe(new NasaWorkbenchRecipe(result, input));
    }

    public static void openParachestInventory(ServerPlayer player, EntityLandingBalloons landerInv)
    {
        GCCoreUtil.openParachestInv(player, landerInv);
    }

    public static void openSlimelingInventory(ServerPlayer player, EntitySlimeling slimeling)
    {
        if (slimeling.isOwnedBy(player) && slimeling.slimelingInventory.stillValid(player))
        {
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerSlimeling(id, inventory, slimeling),
                Component.translatable("container.slimeling_inventory.name")), buffer -> buffer.writeVarInt(slimeling.getId()));
        }
    }

    public static void openCargoRocketInventory(ServerPlayer player, EntityCargoRocket rocket)
    {
        if (rocket.stillValid(player) && rocket.getRocketType() != null)
        {
            var rocketType = rocket.getRocketType();
            player.openMenu(new SimpleMenuProvider((id, inventory, viewer) -> new ContainerRocketInventory(id, inventory, rocket, rocketType),
                rocket.getDisplayName()), buffer ->
                {
                    buffer.writeVarInt(rocket.getId());
                    buffer.writeEnum(rocketType);
                });
        }
    }
}
