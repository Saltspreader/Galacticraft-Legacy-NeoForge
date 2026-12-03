/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.util.GCItemData;


import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicItem;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.entities.EntityHangingSchematic;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;

public class ItemSchematic extends Item implements ISchematicItem, ISortableItem, GCRarity, CreativeVariants
{

    public ItemSchematic(String assetName)
    {
        this(Constants.MOD_ID_CORE, assetName);
    }

    protected ItemSchematic(String namespace, String assetName)
    {
        super(new Properties().stacksTo(1).setId(
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, assetName))));
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < 2; i++)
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
                tooltip.accept(Component.translatable("schematic.moonbuggy.name"));
                break;
            case 1:
                tooltip.accept(Component.translatable("schematic.rocket_t2.name"));
                break;
        }
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.SCHEMATIC;
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Player playerIn = context.getPlayer();
        if (playerIn == null)
        {
            return InteractionResult.PASS;
        }

        Level worldIn = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction facing = context.getClickedFace();
        ItemStack stack = context.getItemInHand();
        BlockPos blockpos = pos.relative(facing);

        if (!facing.getAxis().isHorizontal() || !playerIn.mayUseItemAt(blockpos, facing, stack))
        {
            return InteractionResult.FAIL;
        }
        EntityHangingSchematic schematic = new EntityHangingSchematic(worldIn, blockpos, facing,
            this.getIndex(GCItemData.variant(stack)));
        if (!schematic.survives())
        {
            return InteractionResult.CONSUME;
        }
        if (!worldIn.isClientSide())
        {
            if (!worldIn.addFreshEntity(schematic))
            {
                return InteractionResult.FAIL;
            }
            schematic.playPlacementSound();
            stack.consume(1, playerIn);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Higher tiers should override - see ItemSchematicTier2 for example
     **/
    protected int getIndex(int damage)
    {
        return damage;
    }

    /**
     * Make sure the number of these will match the index values
     */
    public static void registerSchematicItems()
    {
        SchematicRegistry.registerSchematicItem(new ItemStack(GCItems.schematic, 1));
        SchematicRegistry.registerSchematicItem(GCItemData.fromLegacyMetadata(GCItems.schematic, 1, 1));
    }

    /**
     * Make sure the order of these will match the index values
     */
    public static void registerTextures()
    {
        SchematicRegistry.registerTexture(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/items/schematic_buggy.png"));
        SchematicRegistry.registerTexture(Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/items/schematic_rocket_t2.png"));
    }
}
