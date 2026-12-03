/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.items;

import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraftforge.fluids.FluidType;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import micdoodle8.mods.galacticraft.core.Constants;

import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.JavaUtil;

public abstract class ItemCanisterGeneric extends Item implements GCRarity, CreativeVariants
{

    public final static int EMPTY = FluidType.BUCKET_VOLUME + 1;
    private static boolean isTELoaded = CompatibilityManager.isTELoaded();

    private String allowedFluid = null;

    public ItemCanisterGeneric(String assetName)
    {
        this(Constants.MOD_ID_CORE, assetName);
    }

    protected ItemCanisterGeneric(String namespace, String assetName)
    {
        super(new Item.Properties().durability(EMPTY).setId(
            ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, assetName))));
    }

    @Override
    public ICapabilityProvider getCapabilityProvider(ItemStack stack)
    {
        return new ItemCanisterGenericHandler(stack);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(GCItemData.fromLegacyMetadata(this, 1, 1));
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemStack itemStack)
    {
        // Workaround for strange behaviour in TE Transposer
        if (isTELoaded)
        {
            if (JavaUtil.instance.isCalledBy("thermalexpansion.block.machine.TileTransposer"))
            {
                return null;
            }
        }

        return GCItems.oilCanister == null ? null : ItemStackTemplate.fromNonEmptyStack(
            GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, EMPTY));
    }

    public void onUpdate(ItemStack par1ItemStack, Level par2World, Entity par3Entity, int par4, boolean par5)
    {
        if (ItemCanisterGeneric.EMPTY == GCItemData.variant(par1ItemStack))
        {
            if (par1ItemStack.getItem() != GCItems.oilCanister)
            {
                this.replaceEmptyCanisterItem(par1ItemStack, GCItems.oilCanister);
            }
            GCItemData.setData(par1ItemStack, null);
        } else if (GCItemData.variant(par1ItemStack) <= 0)
        {
            GCItemData.setLegacyMetadata(par1ItemStack, 1);
        }
    }

    public void setAllowedFluid(String name)
    {
        this.allowedFluid = name;
    }

    public String getAllowedFluid()
    {
        return this.allowedFluid;
    }

    private static boolean matchesFluid(String allowed, String name, FluidStack resource)
    {
        return name != null && (name.equalsIgnoreCase(allowed) || resource.getFluid() == FluidRegistryLookup.find(allowed));
    }

    public int fill(ItemStack container, FluidStack resource, boolean doFill)
    {
        if (resource == null || resource.isEmpty() || resource.getAmount() <= 0 || container == null || GCItemData.variant(container) <= 1 || !(container.getItem() instanceof ItemCanisterGeneric))
        {
            return 0;
        }
        String fluidName = FluidRegistryLookup.name(resource.getFluid());

        int capacityPlusOne = GCItemData.variant(container);
        if (capacityPlusOne <= 1)
        {
            if (capacityPlusOne < 1)
            {
                // It shouldn't be possible, but just in case, set this to a
                // proper filled item
                GCItemData.setLegacyMetadata(container, 1);
            }
            return 0;
        }
        if (capacityPlusOne >= ItemCanisterGeneric.EMPTY)
        {
            // Empty canister - find a new canister to match the fluid
            for (ItemCanisterGeneric i : GCItems.canisterTypes)
            {
                if (matchesFluid(i.allowedFluid, fluidName, resource))
                {
                    if (!doFill)
                    {
                        return Math.min(resource.getAmount(), (EMPTY - 1));
                    }

                    this.replaceEmptyCanisterItem(container, i);
                    break;
                }
            }
            if (capacityPlusOne > ItemCanisterGeneric.EMPTY)
            {
                // It shouldn't be possible, but just in case, set this to a
                // proper empty item
                capacityPlusOne = ItemCanisterGeneric.EMPTY;
                GCItemData.setLegacyMetadata(container, capacityPlusOne);
            }
        }

        if (matchesFluid(((ItemCanisterGeneric) container.getItem()).allowedFluid, fluidName, resource))
        {
            int added = Math.min(resource.getAmount(), capacityPlusOne - 1);
            if (doFill && added > 0)
            {
                GCItemData.setLegacyMetadata(container, Math.max(1, GCItemData.variant(container) - added));
            }
            return added;
        }

        return 0;
    }

    public FluidStack drain(ItemStack container, int maxDrain, boolean doDrain)
    {
        if (this.allowedFluid == null || GCItemData.variant(container) >= ItemCanisterGeneric.EMPTY)
        {
            return null;
        }

        FluidStack used = this.getFluid(container);
        if (used != null && used.getAmount() > maxDrain)
            used.setAmount(maxDrain);
        if (doDrain && used != null && used.getAmount() > 0)
        {
            this.setNewDamage(container, GCItemData.variant(container) + used.getAmount());
        }
        return used;
    }

    protected void setNewDamage(ItemStack container, int newDamage)
    {
        newDamage = Math.min(newDamage, ItemCanisterGeneric.EMPTY);
        GCItemData.setLegacyMetadata(container, newDamage);
        if (newDamage == ItemCanisterGeneric.EMPTY)
        {
            if (container.getItem() != GCItems.oilCanister)
            {
                this.replaceEmptyCanisterItem(container, GCItems.oilCanister);
                return;
            }
        }
    }

    private void replaceEmptyCanisterItem(ItemStack container, Item newItem)
    {
        try
        {
            Class itemStack = container.getClass();
            Field itemId = itemStack.getDeclaredField(GCCoreUtil.isDeobfuscated() ? "item" : "field_151002_e");
            itemId.setAccessible(true);
            itemId.set(container, newItem);
            Method forgeInit = itemStack.getDeclaredMethod("forgeInit");
            forgeInit.setAccessible(true);
            forgeInit.invoke(container);
        } catch (Exception ignore)
        {
        }
    }

    public FluidStack getFluid(ItemStack container)
    {
        String fluidName = ((ItemCanisterGeneric) container.getItem()).allowedFluid;
        if (fluidName == null || GCItemData.variant(container) >= ItemCanisterGeneric.EMPTY)
        {
            return null;
        }

        Fluid fluid = FluidRegistryLookup.find(fluidName);
        if (fluid == null)
        {
            return null;
        }

        return new FluidStack(fluid, ItemCanisterGeneric.EMPTY - GCItemData.variant(container));
    }
}
