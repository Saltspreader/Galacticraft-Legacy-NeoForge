/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import java.util.HashMap;
import java.util.Map;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper;

public class ItemBucketGC extends BucketItem implements ISortableItem, GCRarity
{
    public final Fluid accepts;
    private static final Map<Fluid, ItemBucketGC> allFluids = new HashMap<>();

    public ItemBucketGC(Fluid fluid, String namespace, String name)
    {
        super(fluid, new Properties().stacksTo(1).craftRemainder(Items.BUCKET)
            .setId(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, name))));
        this.accepts = fluid;
        allFluids.put(fluid, this);
    }

    public static ItemBucketGC getBucketForFluid(Fluid fluid)
    {
        return allFluids.get(fluid);
    }

    public static ItemStack fillBucketFrom(IFluidHandler fluidHandler)
    {
        FluidStack liquid = fluidHandler.drain(FluidType.BUCKET_VOLUME, FluidAction.SIMULATE);
        if (liquid.getAmount() == FluidType.BUCKET_VOLUME)
        {
            ItemBucketGC test = ItemBucketGC.getBucketForFluid(liquid.getFluid());
            if (test != null)
            {
                fluidHandler.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE);
                return new ItemStack(test);
            }
        }
        return null;
    }

    public ItemStack drainBucketTo(IFluidHandler fluidHandler)
    {
        FluidStack fs = new FluidStack(this.accepts, FluidType.BUCKET_VOLUME);
        int transferred = fluidHandler.fill(fs, FluidAction.SIMULATE);
        if (transferred == FluidType.BUCKET_VOLUME)
        {
            fluidHandler.fill(fs, FluidAction.EXECUTE);
            return new ItemStack(Items.BUCKET);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.BUCKET;
    }

    @Override
    public ICapabilityProvider getCapabilityProvider(ItemStack stack)
    {
        return new FluidBucketWrapper(stack);
    }
}
