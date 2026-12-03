/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.StringRepresentable;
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

public final class IngredientAdvancedMetal extends AbstractIngredient
{
    private static final DeferredRegister<IIngredientSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.INGREDIENT_SERIALIZERS, Constants.MOD_ID_CORE);
    private static final RegistryObject<IIngredientSerializer<IngredientAdvancedMetal>> SERIALIZER =
        SERIALIZERS.register("advanced_metal", () -> IIngredientSerializer.simple(
            Metal.CODEC.fieldOf("metal").xmap(IngredientAdvancedMetal::new, ingredient -> ingredient.metal),
            ByteBufCodecs.fromCodec(Metal.CODEC)
                .map(IngredientAdvancedMetal::new, ingredient -> ingredient.metal)
                .cast()));

    private final Metal metal;

    private IngredientAdvancedMetal(Metal metal)
    {
        this.metal = metal;
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        SERIALIZERS.register(context.getModBusGroup());
    }

    private List<ItemStack> alternatives()
    {
        if (this.metal == Metal.COPPER_INGOT || this.metal == Metal.TIN_INGOT || !ConfigManagerCore.recipesRequireGCAdvancedMetals)
        {
            List<ItemStack> substitutes = RecipeItemTags.getOres(this.metal.ore);
            if (!substitutes.isEmpty())
            {
                if (this.metal == Metal.COPPER_INGOT || this.metal == Metal.TIN_INGOT)
                {
                    Item nativeItem = this.metal.item.get();
                    if (nativeItem != null)
                    {
                        substitutes.add(GCItemData.fromLegacyMetadata(nativeItem, 1, this.metal.metadata));
                    }
                }
                return substitutes;
            }
        }

        Item item = this.metal.item.get();
        return item == null ? List.of() : List.of(GCItemData.fromLegacyMetadata(item, 1, this.metal.metadata));
    }

    @Override
    public Stream<Holder<Item>> items()
    {
        return this.alternatives().stream().map(ItemStack::typeHolder).distinct();
    }

    @Override
    public boolean test(ItemStack stack)
    {
        return stack != null && !stack.isEmpty() && this.alternatives().stream().anyMatch(candidate ->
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
        List<SlotDisplay> displays = this.alternatives().stream()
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

    @Override
    public boolean equals(Object other)
    {
        return other instanceof IngredientAdvancedMetal ingredient && this.metal == ingredient.metal;
    }

    @Override
    public int hashCode()
    {
        return this.metal.hashCode();
    }

    private enum Metal implements StringRepresentable
    {
        METEORIC_IRON_INGOT(() -> GCItems.itemBasicMoon, 0, "ingotMeteoricIron"),
        METEORIC_IRON_PLATE(() -> GCItems.itemBasicMoon, 1, "compressedMeteoricIron"),
        DESH_INGOT(() -> MarsItems.marsItemBasic, 2, "ingotDesh"),
        DESH_PLATE(() -> MarsItems.marsItemBasic, 5, "compressedDesh"),
        TITANIUM_INGOT(() -> AsteroidsItems.basicItem, 0, "ingotTitanium"),
        TITANIUM_PLATE(() -> AsteroidsItems.basicItem, 6, "compressedTitanium"),
        LEAD_INGOT(() -> VenusItems.basicItem, 1, "ingotLead"),
        COPPER_INGOT(() -> GCItems.basicItem, 3, "ingotCopper"),
        TIN_INGOT(() -> GCItems.basicItem, 4, "ingotTin");

        private static final EnumCodec<Metal> CODEC = StringRepresentable.fromEnum(Metal::values);

        private final Supplier<Item> item;
        private final int metadata;
        private final String ore;

        Metal(Supplier<Item> item, int metadata, String ore)
        {
            this.item = item;
            this.metadata = metadata;
            this.ore = ore;
        }

        @Override
        public String getSerializedName()
        {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
