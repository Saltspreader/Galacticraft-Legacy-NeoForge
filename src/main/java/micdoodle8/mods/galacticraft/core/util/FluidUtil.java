/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.neoforged.neoforge.fluids.FluidType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import javax.annotation.Nonnull;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandlerItem;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.wrappers.FluidBucketWrapper;
import micdoodle8.mods.galacticraft.core.compat.transfer.items.IItemHandler;
import micdoodle8.mods.galacticraft.core.compat.transfer.items.ItemHandlerHelper;
import micdoodle8.mods.galacticraft.core.compat.transfer.items.wrapper.PlayerMainInvWrapper;

import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemBucketGC;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGenericHandler;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;

public class FluidUtil
{

    private static boolean oldFluidIDMethod = true;
    private static Class<?> fluidStackClass = null;
    private static Method getFluidMethod = null;
    private static Field fluidIdField = null;

    /**
     * This looks for any type of filled or partly filled container of "fuel"
     *
     * @param var4 The ItemStack being examined
     * @return True if it's a container with "fuel"
     */
    public static boolean isFuelContainerAny(ItemStack var4)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return var4.getItem() == GCItems.fuelCanister && GCItemData.variant(var4) < var4.getMaxDamage();
        }

        if (var4.getItem() == GCFluids.FUEL.bucket.get())
        {
            return true;
        }

        FluidStack liquid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);
        return liquid != null && FluidUtil.testFuel(FluidRegistryLookup.name(liquid));
    }

    /**
     * Tests whether the named liquid is fuel / fuelgc or rocket fuel from
     * another mod, for compatibility (includes RotaryCraft Jet Fuel)
     *
     * @param name - which MUST be in lowercase, as always returned by
     *        FluidRegistry.getFluidName
     * @return true if a type of recognised fuel, false if not
     */
    public static boolean testFuel(String name)
    {
        if (name == null)
            return false;

        if (name.equals("fuel") || name.equals("fuelgc") || name.equals("fuel_light"))
        {
            return true;
        }

        if (name.contains("rocket") && name.contains("fuel")) // from EnderIO
        {
            return true;
        }

        if (name.equals("rc jet fuel")) // from RotaryCraft
        {
            return true;
        }

        if (name.startsWith("fuel"))
        {
            return !name.contains("dense") && !name.contains("heavy") && !name.contains("mixed") && !name.contains("gaseous");
        }

        return name.equals("refined_fuel"); // from Thermal Expansion
    }

    public static boolean testOil(String name)
    {
        if (name == null)
            return false;

        if (name.equals("oil") || name.equals("oilgc"))
        {
            return true;
        }

        if (name.equals("crude_oil"))
        {
            return true;
        }

        if (name.startsWith("oil"))
        {
            return !name.contains("dense") && !name.contains("residue");
        }

        return false;
    }

    public static boolean isFuel(FluidStack fluid)
    {
        return fluid != null && testFuel(FluidRegistryLookup.name(fluid));
    }

    public static boolean isOil(FluidStack fluid)
    {
        return fluid != null && testOil(FluidRegistryLookup.name(fluid));
    }

    public static boolean isFluidFuzzy(FluidStack fluid, String name)
    {
        return fluid != null && !fluid.isEmpty() && FluidRegistryLookup.name(fluid.getFluid()).startsWith(name);
    }

    public static boolean isFluidStrict(FluidStack fluid, String name)
    {
        return fluid != null && !fluid.isEmpty() && FluidRegistryLookup.name(fluid.getFluid()).equals(name);
    }

    /**
     * Fill Galacticraft entities (e.g. rockets, buggies) with Galacticraft
     * fuel. For legacy reasons, accepts either "fuel" or "fuelgc".
     * Auto-converts either one to the same type of fuel as is already
     * contained.
     *
     * @param tank The tank
     * @param liquid A FluidStack being the fuel offered
     * @param doFill True if this is not a simulation / tank capacity test
     * @return The amount filled
     */
    public static int fillWithGCFuel(FluidTank tank, FluidStack liquid, boolean doFill)
    {
        if (liquid != null && testFuel(FluidRegistryLookup.name(liquid)))
        {
            final FluidStack liquidInTank = tank.getFluid();

            // If the tank is empty, fill it with the current type of GC fuel
            if (tank.isEmpty())
            {
                return tank.fill(new FluidStack(GCFluids.FUEL.source.get(), liquid.getAmount()), doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }

            // If the tank already contains something, fill it with more of the
            // same
            if (liquidInTank.getAmount() < tank.getCapacity())
            {
                return tank.fill(liquidInTank.copyWithAmount(liquid.getAmount()), doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
            }
        }

        return 0;
    }

    /**
     * This looks for any type of filled or partly filled container of "oil" or
     * the alternative fluid "oilgc" which may be present if Buildcraft was
     * installed on top of a GC world
     *
     * @param var4 The ItemStack being examined
     * @return True if it's a container with "oil"
     */
    public static boolean isOilContainerAny(ItemStack var4)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return var4.getItem() == GCItems.oilCanister && GCItemData.variant(var4) < var4.getMaxDamage();
        }

        if (var4.getItem() == GCFluids.OIL.bucket.get())
        {
            return true;
        }

        FluidStack liquid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);
        return isOil(liquid);
    }

    /**
     * This looks for any type of filled or partly filled container of "methane"
     * gas
     *
     * @param var4 The ItemStack being examined
     * @return True if it's a container with "methane"
     */
    public static boolean isMethaneContainerAny(ItemStack var4)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return var4.getItem() == AsteroidsItems.methaneCanister && GCItemData.variant(var4) < var4.getMaxDamage();
        }

        FluidStack stack = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);
        return stack != null && !stack.isEmpty() && FluidRegistryLookup.name(stack.getFluid()).toLowerCase().contains("methane");
    }

    /**
     * This looks for any type of completely full container Used, for example,
     * in canTakeItemThroughFace() logic
     *
     * @param var4 The ItemStack being examined
     * @return True if it's a full container
     */
    public static boolean isFullContainer(ItemStack var4)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return GCItemData.variant(var4) == 1;
        }

        if (var4.getItem() instanceof ItemBucketGC)
        {
            return true;
        }

        FluidStack liquid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);
        return liquid != null;
    }

    /**
     * This tries to fill the given container (at inventory[slot]) with fluid
     * from the specified tank If successful, it places the resulting filled
     * container in inventory[slot] <p>
     * 
     * @param tank The tank to take the fluid from
     * @param liquid The type of liquid in that tank (the calling method will
     *        normally have checked this already)
     * @param inventory
     * @param slot
     * @param canisterType The type of canister to return, if it's a canister
     *        being filled (pre-matched with the liquid type)
     */
    public static void tryFillContainer(FluidTank tank, FluidStack liquid, NonNullList<ItemStack> inventory, int slot, Item canisterType)
    {
        ItemStack slotItem = inventory.get(slot);
        if (liquid.getAmount() <= 0 || slotItem.isEmpty())
        {
            return;
        }

        if (slotItem.getItem() instanceof ItemCanisterGeneric)
        {
            if (slotItem.getCount() != 1 || slotItem.getItem() != canisterType && GCItemData.variant(slotItem) != ItemCanisterGeneric.EMPTY)
            {
                return;
            }

            final int used = Math.min(liquid.getAmount(), GCItemData.variant(slotItem) - 1);
            if (used > 0)
            {
                inventory.set(slot, GCItemData.fromLegacyMetadata(canisterType, 1, GCItemData.variant(slotItem) - used));
                tank.drain(used, FluidAction.EXECUTE);
            }
            return;
        } else if (slotItem.getCount() == 1)
        {
            ItemBucketGC bucketGC;
            if (slotItem.getItem() == Items.BUCKET && liquid.getAmount() >= FluidType.BUCKET_VOLUME && (bucketGC = ItemBucketGC.getBucketForFluid(liquid.getFluid())) != null)
            {
                inventory.set(slot, new ItemStack(bucketGC));
                tank.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE);
                return;
            }

            IFluidHandlerItem handler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(inventory.get(slot)).orElse(null);
            if (handler != null)
            {
                final int used = handler.fill(liquid, FluidAction.EXECUTE);
                if (used > 0)
                {
                    inventory.set(slot, handler.getContainer());
                    tank.drain(used, FluidAction.EXECUTE);
                }
            }
        }
    }

    /**
     * @param tank
     * @param inventory
     * @param slot
     */
    public static void tryFillContainerFuel(FluidTank tank, NonNullList<ItemStack> inventory, int slot)
    {
        if (FluidUtil.isValidContainer(inventory.get(slot)))
        {
            FluidStack liquid = tank.getFluid();

            if (liquid != null && liquid.getAmount() > 0)
            {
                String liquidname = FluidRegistryLookup.name(liquid.getFluid());

                // Test for the GC fuels (though anything similarly named would
                // also pass here)
                if (liquidname.startsWith("fuel"))
                {
                    // Make sure it is the current GC fuel
                    if (!liquidname.equals(FluidRegistryLookup.name(GCFluids.FUEL.source.get())))
                    {
                        liquid = new FluidStack(GCFluids.FUEL.source.get(), liquid.getAmount());
                    }

                    // But match any existing fuel fluid in the container
                    ItemStack stack = inventory.get(slot);
                    Item item = stack.isEmpty() ? null : stack.getItem();
                    if (!(item instanceof ItemCanisterGeneric || item instanceof ItemBucketGC))
                    {
                        IFluidHandlerItem handler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(stack).orElse(null);
                        if (handler != null)
                        {
                            FluidStack existingFluid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(stack).orElse(null);
                            if (existingFluid != null && !FluidRegistryLookup.name(existingFluid.getFluid()).equals(FluidRegistryLookup.name(GCFluids.FUEL.source.get())))
                            {
                                liquid = existingFluid.copyWithAmount(liquid.getAmount());
                            }
                        }
                    }

                    FluidUtil.tryFillContainer(tank, liquid, inventory, slot, GCItems.fuelCanister);
                }
            }
        }
    }

    /**
     * This tries to empty the container (at inventory[slot]) into the specified
     * tank forcing the tank contents to Fluid: desiredLiquid even if the
     * container had something different (useful for different types of fuel,
     * for example). If successful, it replaces inventory[slot] with the
     * corresponding empty container <p>
     * 
     * @param tank The tank to fill with the fluid
     * @param desiredLiquid The type of liquid intended for that tank
     * @param stacks
     * @param slot
     * @param amountOffered The amount in the container being offered
     */
    public static void loadFromContainer(FluidTank tank, Fluid desiredLiquid, NonNullList<ItemStack> stacks, int slot, int amountOffered)
    {
        ItemStack slotItem = stacks.get(slot);

        if (slotItem.getItem() instanceof ItemCanisterGeneric)
        {
            int originalDamage = GCItemData.variant(slotItem);
            int used = tank.fill(new FluidStack(desiredLiquid, ItemCanisterGeneric.EMPTY - originalDamage), FluidAction.EXECUTE);
            if (originalDamage + used >= ItemCanisterGeneric.EMPTY)
            {
                stacks.set(slot, GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, ItemCanisterGeneric.EMPTY));
            } else
            {
                stacks.set(slot, GCItemData.fromLegacyMetadata(slotItem.getItem(), 1, originalDamage + used));
            }
        } else if (slotItem.getItem() instanceof BucketItem bucket && !(bucket instanceof MobBucketItem))
        {
            // A bucket is indivisible. Only exchange it after the entire amount fits.
            FluidStack offered = new FluidStack(desiredLiquid, FluidType.BUCKET_VOLUME);
            if (slotItem.getCount() == 1 && amountOffered == FluidType.BUCKET_VOLUME && fluidsSame(new FluidBucketWrapper(slotItem).getFluid().getFluid(), desiredLiquid, true)
                && tank.fill(offered, FluidAction.SIMULATE) == offered.getAmount())
            {
                tank.fill(offered, FluidAction.EXECUTE);
                stacks.set(slot, new ItemStack(Items.BUCKET));
            }
        } else
        {
            if (tank.isEmpty() || amountOffered <= tank.getCapacity() - tank.getFluid().getAmount())
            {
                if (FluidUtil.isFilledContainer(slotItem) && slotItem.getCount() == 1)
                {
                    IFluidHandlerItem handlerItem = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(slotItem).orElse(null);
                    if (handlerItem != null)
                    {
                        int used = tank.fill(new FluidStack(desiredLiquid, amountOffered), FluidAction.SIMULATE);
                        FluidStack given = handlerItem.drain(used, FluidAction.EXECUTE);
                        if (!given.isEmpty())
                        {
                            tank.fill(new FluidStack(desiredLiquid, given.getAmount()), FluidAction.EXECUTE);
                            stacks.set(slot, handlerItem.getContainer());
                        }
                        return;
                    }
                    // Fallback basic treatment
                    ItemStack emptyStack = FluidUtil.getUsedContainer(slotItem);
                    tank.fill(new FluidStack(desiredLiquid, FluidUtil.getContainerCapacity(slotItem)), FluidAction.EXECUTE);
                    stacks.set(slot, emptyStack);
                }
            }
        }
    }

    /**
     * Tests for any type of container with some space in it It can be either an
     * empty container, or a Galacticraft canister of the appropriate type,
     * either empty or at least with some capacity remaining Will return true
     * for any type of empty Forge fluid container including vanilla buckets
     *
     * @param var4
     * @param canisterType
     * @return
     */
    public static boolean isPartialContainer(ItemStack var4, Item canisterType)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return GCItemData.variant(var4) == ItemCanisterGeneric.EMPTY || (var4.getItem() == canisterType && GCItemData.variant(var4) > 1);
        }

        IFluidHandlerItem handler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(var4).orElse(null);
        FluidStack containedFluid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);

        if (handler != null)
        {
            if (containedFluid == null)
            {
                return true;
            }

            // Check that there is at least some space in container
            containedFluid = containedFluid.copy();
            containedFluid.setAmount(1);
            if (handler.fill(containedFluid, FluidAction.SIMULATE) > 0)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Tests for any empty container which can accept the specified fluid Either
     * Galacticraft canisters or Forge containers
     *
     * @param var4
     * @param targetFluid
     * @return
     */
    public static boolean isEmptyContainerFor(ItemStack var4, FluidStack targetFluid)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            if (GCItemData.variant(var4) == ItemCanisterGeneric.EMPTY)
            {
                return true;
            }
            if (GCItemData.variant(var4) == 1)
            {
                return false;
            }

            return fluidsSame(FluidUtil.getFluidContained(var4), targetFluid);
        }

        if (isEmptyContainer(var4))
        {
            return true;
        }

        return fluidsSame(micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null), targetFluid);
    }

    /**
     * Returns the amount of fluid this container can provide in its current
     * state (Similar to Forge's FluidUtil.getFluidContained())
     * 
     * @param container
     * @return
     */
    public static int getContainerCapacity(ItemStack container)
    {
        if (container.getItem() instanceof ItemCanisterGeneric)
        {
            return GCItemData.variant(container) - 1;
        }
        if (!container.isEmpty())
        {
            container = container.copy();
            container.setCount(1);
            IFluidHandlerItem fluidHandler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(container).orElse(null);
            if (fluidHandler != null)
            {
                FluidStack drain = fluidHandler.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
                return drain == null ? 0 : drain.getAmount();
            }
        }
        return 0;
    }

    /**
     * @param fs1 First FluidStack to compare
     * @param fs2 Second FluidStack to compare
     * @return True if the FluidStacks are both not null and the same fluid type
     *         False otherwise
     */
    public static boolean fluidsSame(FluidStack fs1, FluidStack fs2)
    {
        if (fs1 == null || fs2 == null)
        {
            return false;
        }
        Fluid f1 = fs1.getFluid();
        Fluid f2 = fs2.getFluid();
        if (f1 == null || f2 == null || FluidRegistryLookup.name(f1) == null)
        {
            return false;
        }
        return FluidRegistryLookup.name(f1).equals(FluidRegistryLookup.name(f2));
    }

    public static boolean fluidsSame(Fluid f1, Fluid f2, boolean fuzzy)
    {
        if (f1 == null || f2 == null || FluidRegistryLookup.name(f1) == null)
        {
            return false;
        }
        if (fuzzy)
        {
            if (FluidRegistryLookup.name(f1).startsWith("fuel"))
            {
                return testFuel(FluidRegistryLookup.name(f2));
            }
            if (FluidRegistryLookup.name(f1).startsWith("oil"))
            {
                return FluidRegistryLookup.name(f2).startsWith("oil");
            }
            if (FluidRegistryLookup.name(f1).startsWith("water"))
            {
                return FluidRegistryLookup.name(f2).startsWith("water");
            }
        }
        return FluidRegistryLookup.name(f1).equals(FluidRegistryLookup.name(f2));
    }

    public static boolean fluidsSame(Fluid f1, String name2, boolean fuzzy)
    {
        if (f1 == null || name2 == null || FluidRegistryLookup.name(f1) == null)
        {
            return false;
        }
        if (fuzzy)
        {
            if (name2.equals("fuel"))
            {
                return testFuel(FluidRegistryLookup.name(f1));
            }

            return FluidRegistryLookup.name(f1).startsWith(name2);
        }
        return FluidRegistryLookup.name(f1).equals(name2);
    }

    /**
     * Test for any completely empty container of either type Used, for example,
     * in canTakeItemThroughFace() logic
     *
     * @param var4 The ItemStack being tested
     * @return True if the container is empty
     */
    public static boolean isEmptyContainer(ItemStack var4)
    {
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return GCItemData.variant(var4) == ItemCanisterGeneric.EMPTY;
        }

        if (var4.getItem() == Items.BUCKET)
        {
            return true;
        }

        IFluidHandlerItem handler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(var4).orElse(null);
        FluidStack containedFluid = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).orElse(null);
        return handler != null && (containedFluid == null || containedFluid.getAmount() == 0);
    }

    /**
     * Test for any empty specialist gas container For future use, e.g. for
     * compatibility with Mekanism tank items
     *
     * @param var4 The ItemStack being tested
     * @return True if the container is empty
     */
    public static boolean isEmptyGasContainer(ItemStack var4)
    {
        return false;
    }

    /**
     * Test for any container with some level of contents Used, for example, in
     * shift-clicking items into input item slots
     *
     * @param var4 The ItemStack being tested
     * @return True if the container contains something
     */
    public static boolean isFilledContainer(ItemStack var4)
    {
        if (!micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(var4).isPresent())
        {
            return false;
        }
        if (var4.getItem() instanceof ItemCanisterGeneric)
        {
            return GCItemData.variant(var4) < ItemCanisterGeneric.EMPTY;
        }
        return micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(var4).isPresent();
    }

    /**
     * Test for any container with water (vanilla or Forge items only,
     * Galacticraft does not have a water container)
     *
     * @param var4 The ItemStack being tested
     * @return True if the container contains water
     */
    public static boolean isWaterContainer(ItemStack var4)
    {
        FluidStack liquid = getFluidContained(var4);
        return liquid != null && !liquid.isEmpty() && liquid.getFluid() == Fluids.WATER;
    }

    public static FluidStack getFluidContained(ItemStack container)
    {
        if (container == null)
        {
            return null;
        }

        if (container.getItem() instanceof ItemCanisterGeneric)
        {
            ItemCanisterGeneric canister = (ItemCanisterGeneric) container.getItem();
            return canister.getFluid(container);
        }

        // Forge's item capability lookup is unavailable in this MDK.
        if (container.getItem() instanceof BucketItem bucket && !(bucket instanceof MobBucketItem))
        {
            FluidStack contents = new FluidBucketWrapper(container).getFluid();
            return contents.isEmpty() ? null : contents;
        }

        return micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidContained(container).orElse(null);
    }

    /**
     * Test for any container type at all Used, for example, in
     * canPlaceItem() logic
     *
     * @param slotItem
     * @return True if it is a container; False if it is null or not a container
     */
    public static boolean isValidContainer(ItemStack slotItem)
    {
        return slotItem != null && slotItem.getCount() == 1
            && (slotItem.getItem() instanceof ItemCanisterGeneric || slotItem.getItem() instanceof ItemBucketGC || micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(slotItem).isPresent());
    }

    /**
     * Returns the used (empty) container, for example an empty bucket Used, for
     * example, in canPlaceItem() logic
     *
     * @param container
     * @return True if it is a container; False if it is null or not a container
     */
    public static ItemStack getUsedContainer(ItemStack container)
    {
        IFluidHandlerItem handler = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(container).orElse(null);
        if (FluidUtil.isBucket(container) && handler != null)
        {
            return new ItemStack(Items.BUCKET, container.getCount());
        } else if (handler != null)
        {
            handler.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
            return handler.getContainer();
        } else
        {
            container.shrink(1);

            if (!container.isEmpty())
            {
                return ItemStack.EMPTY;
            }

            return container;
        }
    }

    public static boolean isInsideOfFluid(Entity entity, Fluid fluid)
    {
        double eyeY = entity.getEyeY();
        BlockPos pos = BlockPos.containing(entity.getX(), eyeY, entity.getZ());
        var level = entity.level();
        FluidState state = level.getFluidState(pos);
        return !state.isEmpty() && state.getType().isSame(fluid)
            && eyeY < pos.getY() + state.getHeightForCamera(level, pos);
    }

    public static boolean isBucket(ItemStack container)
    {
        if (container == null)
        {
            return false;
        }

        IFluidHandlerItem handlerItem = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFluidHandler(container).orElse(null);
        if (handlerItem != null)
        {
            if (container.getItem() == Items.BUCKET)
            {
                return true;
            }

            if (handlerItem.getContainer().getItem() == Items.BUCKET)
            {
                return true;
            }
        }

        return false;
    }

    @Nonnull
    public static FluidActionResult interactWithFluidHandler(@Nonnull ItemStack container, IFluidHandler fluidHandler, Player player)
    {
        if (container.isEmpty() || fluidHandler == null || player == null)
        {
            return FluidActionResult.FAILURE;
        }

        // -----------Special code for canisters onto FluidTanks------------
        // This is NOT strictly necessary, as our 1.11 code for canisters
        // implements IFluidHandler 100% correctly
        //
        // But our code offers three improvements over Forge:
        // 1: Performance :)
        // 2: Tries to empty partial canister BEFORE filling it, that seems more
        // natural
        // 3: Forge's behaviour in Creative Mode with partial canisters is not a
        // bug, but it still feels wrong
        //
        if (container.getItem() instanceof ItemCanisterGeneric)
        {
            ItemStack result;
            if ((result = FluidUtil.tryEmptyCanister(container, fluidHandler, player.isCreative())) != ItemStack.EMPTY
                || (result = FluidUtil.tryFillCanister(container, fluidHandler, player.isCreative())) != ItemStack.EMPTY)
            {
                return new FluidActionResult(result);
            }

            return FluidActionResult.FAILURE;
        }

        if (container.getItem() instanceof BucketItem bucket && !(bucket instanceof MobBucketItem))
        {
            return interactWithBucket(container, fluidHandler, player);
        }

        // ---------the rest of this is standard Forge code from
        // interactWithFluidHandler()---------
        // -----------(but without the InvWrapper bug which could put fluids in
        // armor slots!)-------
        IItemHandler playerInventory = new PlayerMainInvWrapper(player.getInventory());

        FluidActionResult fillResult = micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.tryFillContainerAndStow(container, fluidHandler, playerInventory, Integer.MAX_VALUE, player, true);
        if (fillResult.isSuccess())
        {
            return fillResult;
        } else
        {
            return micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.tryEmptyContainerAndStow(container, fluidHandler, playerInventory, Integer.MAX_VALUE, player, true);
        }
    }

    private static FluidActionResult interactWithBucket(ItemStack container, IFluidHandler tank, Player player)
    {
        int bucketVolume = FluidType.BUCKET_VOLUME;
        FluidStack contents = new FluidBucketWrapper(container).getFluid();
        boolean client = player.level().isClientSide();
        if (!contents.isEmpty())
        {
            if (tank.fill(contents, FluidAction.SIMULATE) != bucketVolume)
            {
                return FluidActionResult.FAILURE;
            }
            if (client)
            {
                return new FluidActionResult(container);
            }
            if (tank.fill(contents, FluidAction.EXECUTE) != bucketVolume)
            {
                return FluidActionResult.FAILURE;
            }
            return new FluidActionResult(player.hasInfiniteMaterials() ? container
                : ItemUtils.createFilledResult(container.copy(), player, new ItemStack(Items.BUCKET)));
        }

        FluidStack available = tank.drain(bucketVolume, FluidAction.SIMULATE);
        if (available.getAmount() != bucketVolume)
        {
            return FluidActionResult.FAILURE;
        }
        ItemBucketGC customBucket = ItemBucketGC.getBucketForFluid(available.getFluid());
        ItemStack filled = customBucket == null ? micdoodle8.mods.galacticraft.core.compat.transfer.fluids.FluidUtil.getFilledBucket(available) : new ItemStack(customBucket);
        if (filled.isEmpty())
        {
            return FluidActionResult.FAILURE;
        }
        if (client)
        {
            return new FluidActionResult(container);
        }
        if (tank.drain(available, FluidAction.EXECUTE).getAmount() != bucketVolume)
        {
            return FluidActionResult.FAILURE;
        }
        return new FluidActionResult(ItemUtils.createFilledResult(container.copy(), player, filled));
    }

    private static ItemStack tryFillCanister(ItemStack canister, IFluidHandler tank, boolean isCreativeMode)
    {
        int currCapacity = GCItemData.variant(canister) - 1;
        if (currCapacity <= 0)
        {
            return ItemStack.EMPTY;
        }
        FluidStack liquid = tank.drain(currCapacity, FluidAction.SIMULATE);
        ItemCanisterGenericHandler handler = new ItemCanisterGenericHandler(canister);
        int transferred = handler.fill(liquid, isCreativeMode ? FluidAction.SIMULATE : FluidAction.EXECUTE);
        if (transferred > 0)
        {
            tank.drain(transferred, FluidAction.EXECUTE);
            return handler.getContainer();
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack tryEmptyCanister(ItemStack canister, IFluidHandler tank, boolean isCreativeMode)
    {
        int currContents = ItemCanisterGeneric.EMPTY - GCItemData.variant(canister);
        if (currContents <= 0)
        {
            return ItemStack.EMPTY;
        }
        ItemCanisterGenericHandler handler = new ItemCanisterGenericHandler(canister);
        FluidStack liquid = handler.drain(currContents, FluidAction.SIMULATE);
        int transferred = tank.fill(liquid, FluidAction.EXECUTE);
        if (transferred > 0)
        {
            handler.drain(transferred, isCreativeMode ? FluidAction.SIMULATE : FluidAction.EXECUTE);
            return handler.getContainer();
        }
        return ItemStack.EMPTY;
    }
}
