/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.items.ItemParaChute;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

public final class CreativeTabGC
{
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID_CORE);

    static
    {
        TABS.register("galacticraft_blocks", () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.galacticraft_blocks"))
            .icon(() -> GCBlocks.machineBase2 == null ? ItemStack.EMPTY : new ItemStack(GCBlocks.machineBase2))
            .displayItems((parameters, output) -> displayBlocks(output))
            .build());
        TABS.register("galacticraft_items", () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.galacticraft_items"))
            .icon(CreativeTabGC::itemIcon)
            .displayItems((parameters, output) -> displayItems(output))
            .build());
    }

    private CreativeTabGC()
    {
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TABS.register(context.getModBusGroup());
    }

    private static ItemStack itemIcon()
    {
        Item item = AsteroidsItems.astroMiner != null ? AsteroidsItems.astroMiner : GCItems.rocketTier1;
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static void displayBlocks(CreativeModeTab.Output output)
    {
        List<TabEntry> entries = new ArrayList<>();
        for (Block block : BuiltInRegistries.BLOCK)
        {
            if (!isGalacticraft(BuiltInRegistries.BLOCK.getKey(block).getNamespace())
                || !(block instanceof ISortableBlock sortable) || !sortable.showsInCreativeTab()
                || GCBlocks.hiddenBlocks.contains(block) || Item.byBlock(block) == Items.AIR)
            {
                continue;
            }
            NonNullList<ItemStack> stacks = NonNullList.create();
            if (block instanceof CreativeVariants variants)
            {
                variants.addCreativeVariants(stacks);
            }
            else
            {
                stacks.add(new ItemStack(block));
            }
            for (ItemStack stack : stacks)
            {
                EnumSortCategoryBlock category = sortable.getCategory(GCItemData.variant(stack));
                entries.add(new TabEntry(stack, category == EnumSortCategoryBlock.EGG ? Integer.MAX_VALUE : category.ordinal()));
            }
        }
        displayEntries(entries, output);
    }

    private static void displayItems(CreativeModeTab.Output output)
    {
        List<TabEntry> entries = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM)
        {
            if (!isGalacticraft(BuiltInRegistries.ITEM.getKey(item).getNamespace()) || item instanceof BlockItem
                || GCItems.hiddenItems.contains(item))
            {
                continue;
            }
            if (!(item instanceof ISortableItem sortable))
            {
                if (item instanceof BucketItem)
                {
                    entries.add(new TabEntry(item.getDefaultInstance(), EnumSortCategoryItem.BUCKET.ordinal()));
                }
                continue;
            }
            NonNullList<ItemStack> stacks = NonNullList.create();
            if (item instanceof ItemParaChute parachute)
            {
                parachute.addVariants(stacks::add);
            }
            else if (item instanceof CreativeVariants variants)
            {
                variants.addCreativeVariants(stacks);
            }
            else
            {
                stacks.add(item.getDefaultInstance());
            }
            for (ItemStack stack : stacks)
            {
                entries.add(new TabEntry(stack, sortable.getCategory(GCItemData.variant(stack)).ordinal()));
            }
        }
        displayEntries(entries, output);
    }

    private static boolean isGalacticraft(String namespace)
    {
        return Constants.MOD_ID_CORE.equals(namespace) || Constants.MOD_ID_PLANETS.equals(namespace);
    }

    private static void displayEntries(List<TabEntry> entries, CreativeModeTab.Output output)
    {
        entries.sort(Comparator.comparingInt(TabEntry::category));
        Set<ItemStack> stacks = ItemStackLinkedSet.createTypeAndComponentsSet();
        for (TabEntry entry : entries)
        {
            if (!entry.stack().isEmpty())
            {
                stacks.add(entry.stack().copyWithCount(1));
            }
        }
        output.acceptAll(stacks);
    }

    private record TabEntry(ItemStack stack, int category)
    {
    }
}
