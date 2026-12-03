/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicItem;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemSchematic;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;

public class ItemSchematicTier2 extends ItemSchematic implements ISchematicItem, ISortableItem
{

    private static int indexOffset = 0;

    public ItemSchematicTier2()
    {
        super("galacticraftplanets", "schematic");
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 3; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        switch (GCItemData.variant(par1ItemStack))
        {
            case 0:
                tooltip.accept(Component.translatable("schematic.rocket_t3.name"));
                break;
            case 1:
                tooltip.accept(Component.translatable("schematic.cargo_rocket.name"));
                break;
            case 2:
                tooltip.accept(Component.translatable("schematic.astro_miner.name"));
                break;
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.SCHEMATIC;
    }

    /**
     * Higher tiers should use this form and make sure they have set up the
     * indexOffset correctly in registerSchematicItems()
     */
    @Override
    protected int getIndex(int damage)
    {
        return damage + indexOffset;
    }

    /**
     * Make sure the number of these will match the index values
     */
    public static void registerSchematicItems()
    {
        indexOffset = SchematicRegistry.registerSchematicItem(new ItemStack(MarsItems.schematic, 1));
        SchematicRegistry.registerSchematicItem(GCItemData.fromLegacyMetadata(MarsItems.schematic, 1, 1));
        SchematicRegistry.registerSchematicItem(GCItemData.fromLegacyMetadata(MarsItems.schematic, 1, 2));
    }

    /**
     * Make sure the order of these will match the index values
     */
    public static void registerTextures()
    {
        SchematicRegistry.registerTexture(Identifier.fromNamespaceAndPath("galacticraftplanets", "textures/items/schematic_rocket_t3.png"));
        SchematicRegistry.registerTexture(Identifier.fromNamespaceAndPath("galacticraftplanets", "textures/items/schematic_rocket_cargo.png"));
        SchematicRegistry.registerTexture(Identifier.fromNamespaceAndPath("galacticraftplanets", "textures/items/schematic_astro_miner.png"));
    }
}
