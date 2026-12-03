/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.GCToolMaterials;
import micdoodle8.mods.galacticraft.core.items.ItemGCTool;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ItemSwordMars extends ItemGCTool
{
    public ItemSwordMars(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name)
            .sword(GCToolMaterials.DESH, 3.0F, -2.4F));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity wielder)
    {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) > 0.2001F)
        {
            stack.hurtAndBreak(2, wielder, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
