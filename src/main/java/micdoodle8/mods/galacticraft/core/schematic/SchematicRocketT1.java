/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.schematic;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;


import micdoodle8.mods.galacticraft.api.recipe.SchematicPage;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematicTier1Rocket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;

public class SchematicRocketT1 extends SchematicPage
{

    @Override
    public int getPageID()
    {
        return ConfigManagerCore.idSchematicRocketT1;
    }

    @Override
    public int getGuiID()
    {
        return GuiIdsCore.NASA_WORKBENCH_ROCKET;
    }

    @Override
    public ItemStack getRequiredItem()
    {
        return null; // This null is OK, it's used only as a flag by the calling
                     // code in SchematicRegistry
    }

    @Override
    public AbstractContainerMenu getResultContainer(Player player, BlockPos pos)
    {
        return new ContainerSchematicTier1Rocket(player.getInventory(), pos);
    }
}
