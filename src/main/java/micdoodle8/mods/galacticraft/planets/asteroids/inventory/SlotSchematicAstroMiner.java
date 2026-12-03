/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.inventory;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.List;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;

public class SlotSchematicAstroMiner extends Slot
{

    private final int index;
    private final BlockPos pos;
    private final Player player;

    public SlotSchematicAstroMiner(Container par2IInventory, int par3, int par4, int par5, BlockPos pos, Player player)
    {
        super(par2IInventory, par3, par4, par5);
        this.index = par3;
        this.pos = pos;
        this.player = player;
    }

    @Override
    public void setChanged()
    {
        super.setChanged();
        if (this.player instanceof ServerPlayer)
        {
            int dimID = GCCoreUtil.getDimensionID(this.player.level());
            GCCoreUtil.sendToAllAround(new PacketSimple(EnumSimplePacket.C_SPAWN_SPARK_PARTICLES, dimID, new Object[]
            {this.pos}), this.player.level(), dimID, this.pos, 20);
        }
    }

    @Override
    public boolean mayPlace(ItemStack par1ItemStack)
    {
        if (par1ItemStack == null)
            return false;

        List<INasaWorkbenchRecipe> recipes = GalacticraftRegistry.getAstroMinerRecipes();
        for (INasaWorkbenchRecipe recipe : recipes)
        {
            if (GCItemData.sameItemAndMetadata(par1ItemStack, recipe.getRecipeInput().get(this.index)))
                return true;
        }
        return false;
    }

    /**
     * Returns the maximum stack size for a given slot (usually the same as
     * getMaxStackSize(), but 1 in the case of armor slots)
     */
    @Override
    public int getMaxStackSize()
    {
        return 1;
    }
}
