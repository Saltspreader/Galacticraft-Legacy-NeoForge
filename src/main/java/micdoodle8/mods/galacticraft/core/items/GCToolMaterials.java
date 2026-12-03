/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public final class GCToolMaterials
{
    static final TagKey<Item> NO_REPAIR_INGREDIENTS = TagKey.create(Registries.ITEM,
        Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "tool_repair_ingredients"));

    public static final ToolMaterial STEEL = material(768, 5.0F, 2.0F, 8);
    public static final ToolMaterial DESH = material(1024, 5.0F, 2.5F, 10);
    public static final ToolMaterial TITANIUM = material(760, 14.0F, 4.0F, 16);
    public static final ToolMaterial VOLCANIC = material(1561, 32.0F, 1.5F, 10);

    private GCToolMaterials()
    {
    }

    private static ToolMaterial material(int durability, float miningSpeed, float damageBonus, int enchantability)
    {
        return new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, durability, miningSpeed, damageBonus,
            enchantability, NO_REPAIR_INGREDIENTS);
    }
}
