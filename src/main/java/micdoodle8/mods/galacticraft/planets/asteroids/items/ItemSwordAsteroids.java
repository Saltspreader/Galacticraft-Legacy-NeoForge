/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.items;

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

public class ItemSwordAsteroids extends ItemGCTool
{
    public ItemSwordAsteroids(String name)
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, name)
            .sword(GCToolMaterials.TITANIUM, 9.0F - GCToolMaterials.TITANIUM.attackDamageBonus(), -2.8F));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity wielder)
    {
        float hardness = state.getDestroySpeed(level, pos);
        if (!level.isClientSide() && hardness > 0.0F)
        {
            stack.hurtAndBreak(hardness > 0.2001F ? 2 : 1, wielder, EquipmentSlot.MAINHAND);
        }
        return true;
    }
}
