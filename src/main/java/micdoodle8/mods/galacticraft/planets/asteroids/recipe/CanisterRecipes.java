/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.recipe;

import com.mojang.serialization.MapCodec;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterGeneric;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.asteroids.items.ItemCanisterLiquidOxygen;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CanisterRecipes extends CustomRecipe
{
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Constants.MOD_ID_CORE);

    private static final RegistryObject<RecipeSerializer<CanisterRecipes>> SERIALIZER =
        SERIALIZERS.register("refill_oxygen_tank", () ->
        {
            CanisterRecipes recipe = new CanisterRecipes();
            return new RecipeSerializer<>(MapCodec.unit(recipe), StreamCodec.unit(recipe));
        });

    public static void register(FMLJavaModLoadingContext context)
    {
        SERIALIZERS.register(context.getModBusGroup());
    }

    @Override
    public RecipeSerializer<CanisterRecipes> getSerializer()
    {
        return SERIALIZER.get();
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        return findRefill(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        Refill refill = findRefill(input);
        if (refill == null)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = refill.tank.copyWithCount(1);
        GCItemData.setLegacyMetadata(result, (refill.needed - refill.transferred) * 54 / 5);
        return result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input)
    {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        Refill refill = findRefill(input);
        if (refill == null)
        {
            return remaining;
        }

        ItemStack canister = input.getItem(refill.canisterSlot);
        ItemStack returned = canister.copyWithCount(1);
        if (canister.getItem() != GCItems.oxygenCanisterInfinite)
        {
            int damage = GCItemData.variant(canister) + refill.transferred;
            if (damage >= canister.getMaxDamage())
            {
                returned = GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, ItemCanisterGeneric.EMPTY);
            }
            else
            {
                GCItemData.setLegacyMetadata(returned, damage);
            }
        }
        remaining.set(refill.canisterSlot, returned);
        return remaining;
    }

    private static Refill findRefill(CraftingInput input)
    {
        if (input.ingredientCount() != 2)
        {
            return null;
        }

        int canisterSlot = -1;
        ItemStack tank = ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++)
        {
            ItemStack stack = input.getItem(slot);
            if (stack.getItem() instanceof ItemOxygenTank)
            {
                tank = stack;
            }
            else if (stack.getItem() instanceof ItemCanisterLiquidOxygen || stack.getItem() == GCItems.oxygenCanisterInfinite)
            {
                canisterSlot = slot;
            }
        }
        int tankDamage = GCItemData.variant(tank);
        if (canisterSlot < 0 || tank.isEmpty() || tankDamage <= 0)
        {
            return null;
        }

        ItemStack canister = input.getItem(canisterSlot);
        int needed = tankDamage * 5 / 54;
        if (canister.getItem() == GCItems.oxygenCanisterInfinite)
        {
            return new Refill(tank, canisterSlot, needed, needed);
        }

        int available = canister.getMaxDamage() - GCItemData.variant(canister);
        return available > 0 ? new Refill(tank, canisterSlot, needed, Math.min(needed, available)) : null;
    }

    private record Refill(ItemStack tank, int canisterSlot, int needed, int transferred)
    {
    }
}
