/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import com.mojang.serialization.MapCodec;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemEmergencyKit;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class EmergencyKitRecipe extends CustomRecipe
{
    public static final int SIZE = 3;
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(Registries.RECIPE_SERIALIZER, Constants.MOD_ID_CORE);
    private static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EmergencyKitRecipe>> SERIALIZER =
        SERIALIZERS.register("emergency_kit", () ->
        {
            EmergencyKitRecipe recipe = new EmergencyKitRecipe();
            return new RecipeSerializer<>(MapCodec.unit(recipe), StreamCodec.unit(recipe));
        });

    public static void register(IEventBus modBus)
    {
        SERIALIZERS.register(modBus);
    }

    @Override
    public RecipeSerializer<EmergencyKitRecipe> getSerializer()
    {
        return SERIALIZER.get();
    }

    public static List<ItemStack> ingredients()
    {
        return List.of(
            ItemEmergencyKit.getContents(4), ItemEmergencyKit.getContents(0), ItemEmergencyKit.getContents(1),
            ItemEmergencyKit.getContents(2), ItemEmergencyKit.getContents(8), ItemEmergencyKit.getContents(3),
            ItemEmergencyKit.getContents(5), ItemEmergencyKit.getContents(6), ItemEmergencyKit.getContents(7));
    }

    public static ItemStack output()
    {
        return new ItemStack(GCItems.emergencyKit);
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        if (input.width() != SIZE || input.height() != SIZE || input.ingredientCount() != SIZE * SIZE)
        {
            return false;
        }

        List<ItemStack> ingredients = ingredients();
        return matches(input, ingredients, false) || matches(input, ingredients, true);
    }

    private static boolean matches(CraftingInput input, List<ItemStack> ingredients, boolean mirrored)
    {
        for (int row = 0; row < SIZE; row++)
        {
            for (int column = 0; column < SIZE; column++)
            {
                int expectedColumn = mirrored ? SIZE - 1 - column : column;
                ItemStack expected = ingredients.get(row * SIZE + expectedColumn);
                if (!ItemStack.isSameItemSameComponents(input.getItem(column, row), expected))
                {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        return output();
    }

    @Override
    public List<RecipeDisplay> display()
    {
        return List.of(this.craftingDisplay());
    }

    public ShapedCraftingRecipeDisplay craftingDisplay()
    {
        List<SlotDisplay> slots = ingredients().stream()
            .map(ItemStackTemplate::fromNonEmptyStack)
            .<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new)
            .toList();
        return new ShapedCraftingRecipeDisplay(SIZE, SIZE, slots,
            new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(output())),
            new SlotDisplay.ItemSlotDisplay(Blocks.CRAFTING_TABLE.asItem()));
    }
}
