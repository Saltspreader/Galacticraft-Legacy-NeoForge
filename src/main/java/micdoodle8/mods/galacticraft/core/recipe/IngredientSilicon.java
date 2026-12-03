/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class IngredientSilicon implements ICustomIngredient
{
    private static final IngredientSilicon INSTANCE = new IngredientSilicon();

    private static final DeferredRegister<IngredientType<?>> SERIALIZERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredHolder<IngredientType<?>, IngredientType<IngredientSilicon>> SERIALIZER =
        SERIALIZERS.register("item_silicon", () ->
            new IngredientType<>(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE)));

    private IngredientSilicon()
    {
    }

    public static void register(IEventBus modBus)
    {
        SERIALIZERS.register(modBus);
    }

    private static List<ItemStack> stacks()
    {
        String name = ConfigManagerCore.otherModsSilicon;
        return RecipeItemTags.getOres(name == null ? "itemSilicon" : name);
    }

    @Override
    public Stream<Holder<Item>> items()
    {
        return stacks().stream().map(ItemStack::typeHolder).distinct();
    }

    @Override
    public boolean test(ItemStack stack)
    {
        return stack != null && !stack.isEmpty() && stacks().stream().anyMatch(candidate ->
            ItemStack.isSameItem(candidate, stack)
                && (GCItemData.variant(candidate) == RecipeItemTags.WILDCARD_VALUE
                    || GCItemData.variant(candidate) == GCItemData.variant(stack)));
    }

    @Override
    public boolean isSimple()
    {
        return false;
    }

    @Override
    public SlotDisplay display()
    {
        List<SlotDisplay> displays = stacks().stream()
            .map(ItemStackTemplate::fromNonEmptyStack)
            .<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new)
            .toList();
        return displays.isEmpty() ? SlotDisplay.Empty.INSTANCE : new SlotDisplay.Composite(displays);
    }

    @Override
    public IngredientType<?> getType()
    {
        return SERIALIZER.get();
    }
}
