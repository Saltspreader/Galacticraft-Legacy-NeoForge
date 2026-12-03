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
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.crafting.ingredients.IIngredientSerializer;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class IngredientSilicon extends AbstractIngredient
{
    private static final IngredientSilicon INSTANCE = new IngredientSilicon();

    private static final DeferredRegister<IIngredientSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.INGREDIENT_SERIALIZERS, Constants.MOD_ID_CORE);
    private static final RegistryObject<IIngredientSerializer<IngredientSilicon>> SERIALIZER =
        SERIALIZERS.register("item_silicon", () ->
            IIngredientSerializer.simple(MapCodec.unit(INSTANCE), StreamCodec.unit(INSTANCE)));

    private IngredientSilicon()
    {
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        SERIALIZERS.register(context.getModBusGroup());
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
    public IIngredientSerializer<? extends Ingredient> serializer()
    {
        return SERIALIZER.get();
    }
}
