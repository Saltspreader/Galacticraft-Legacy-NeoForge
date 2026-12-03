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
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.client.gui.GuiIdsCore;
import micdoodle8.mods.galacticraft.core.inventory.ContainerBuggyBench;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;

public class SchematicMoonBuggy extends SchematicPage
{

    @Override
    public int getPageID()
    {
        return ConfigManagerCore.idSchematicMoonBuggy;
    }

    @Override
    public int getGuiID()
    {
        return GuiIdsCore.NASA_WORKBENCH_BUGGY;
    }

    @Override
    public ItemStack getRequiredItem()
    {
        return new ItemStack(GCItems.schematic, 1);
    }

    @Override
    public AbstractContainerMenu getResultContainer(Player player, BlockPos pos)
    {
        return new ContainerBuggyBench(player.getInventory(), pos, player);
    }
}
