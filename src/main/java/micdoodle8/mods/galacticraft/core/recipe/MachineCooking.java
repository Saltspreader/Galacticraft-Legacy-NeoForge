/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import java.util.Optional;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

public final class MachineCooking
{
    private MachineCooking()
    {
    }

    public static ItemStack smeltingResult(Level level, ItemStack stack)
    {
        if (!(level instanceof ServerLevel serverLevel) || stack.isEmpty())
        {
            return ItemStack.EMPTY;
        }

        SingleRecipeInput input = new SingleRecipeInput(stack);
        return serverLevel.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, serverLevel)
            .map(recipe -> recipe.value().assemble(input))
            .orElse(ItemStack.EMPTY);
    }

    public static boolean canSmelt(Level level, ItemStack stack)
    {
        if (stack.isEmpty() || level == null)
        {
            return false;
        }
        if (level instanceof ServerLevel)
        {
            return !smeltingResult(level, stack).isEmpty();
        }
        return level.recipeAccess().propertySet(RecipePropertySet.FURNACE_INPUT).test(stack);
    }

    public static <T extends BlockEntity & Container> int burnTime(T machine, ItemStack stack)
    {
        if (stack.isEmpty() || !(machine.getLevel() instanceof ServerLevel level))
        {
            return 0;
        }

        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.BLOCK_STATE, machine.getBlockState())
            .withParameter(LootContextParams.BLOCK_ENTITY, machine)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machine.getBlockPos()))
            .withParameter(LootContextParams.CONTAINER, machine)
            .create(LootContextParamSets.CONTAINER_PROCESS);
        LootContext context = new LootContext.Builder(params).create(Optional.empty());
        int vanillaTime = ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
        return ForgeEventFactory.getItemBurnTime(stack, vanillaTime, RecipeType.SMELTING);
    }

    public static <T extends BlockEntity & Container> boolean isFuel(T machine, ItemStack stack)
    {
        if (stack.isEmpty() || machine.getLevel() == null)
        {
            return false;
        }
        if (machine.getLevel() instanceof ServerLevel)
        {
            return burnTime(machine, stack) > 0;
        }
        return stack.has(DataComponents.COOKING_FUEL) || stack.getBurnTime(RecipeType.SMELTING) > 0;
    }
}
