package micdoodle8.mods.galacticraft.core.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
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

public final class LegacyStackIngredient extends AbstractIngredient
{
    private record StackVariant(Holder<Item> item, int variant)
    {
        private static final MapCodec<StackVariant> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Item.CODEC.fieldOf("item").forGetter(StackVariant::item),
            Codec.intRange(0, RecipeItemTags.WILDCARD_VALUE).fieldOf("variant").forGetter(StackVariant::variant)
        ).apply(instance, StackVariant::new));
    }

    private static final MapCodec<LegacyStackIngredient> CODEC = Codec.mapEither(Codec.STRING.fieldOf("ore"), StackVariant.CODEC)
        .xmap(LegacyStackIngredient::new, ingredient -> ingredient.source);
    private static final DeferredRegister<IIngredientSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.INGREDIENT_SERIALIZERS, Constants.MOD_ID_CORE);
    private static final RegistryObject<IIngredientSerializer<LegacyStackIngredient>> SERIALIZER =
        SERIALIZERS.register("legacy_stack", () ->
            IIngredientSerializer.simple(CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec())));

    private final Either<String, StackVariant> source;

    private LegacyStackIngredient(Either<String, StackVariant> source)
    {
        this.source = source;
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        SERIALIZERS.register(context.getModBusGroup());
    }

    private List<ItemStack> examples()
    {
        return this.source.map(RecipeItemTags::getOres, stack -> List.of(GCItemData.fromLegacyMetadata(
            stack.item.value(), 1, stack.variant == RecipeItemTags.WILDCARD_VALUE ? 0 : stack.variant)));
    }

    @Override
    public Stream<Holder<Item>> items()
    {
        return this.examples().stream().map(ItemStack::typeHolder).distinct();
    }

    @Override
    public boolean test(ItemStack stack)
    {
        return stack != null && !stack.isEmpty() && this.source.map(
            ore -> RecipeItemTags.getOres(ore).stream().anyMatch(candidate -> ItemStack.isSameItem(candidate, stack)
                && matchesVariant(GCItemData.variant(candidate), stack)),
            variant -> stack.is(variant.item) && matchesVariant(variant.variant, stack));
    }

    private static boolean matchesVariant(int variant, ItemStack stack)
    {
        return variant == RecipeItemTags.WILDCARD_VALUE || variant == GCItemData.variant(stack);
    }

    @Override
    public boolean isSimple()
    {
        return false;
    }

    @Override
    public SlotDisplay display()
    {
        List<SlotDisplay> displays = this.examples().stream().map(ItemStackTemplate::fromNonEmptyStack)
            .<SlotDisplay>map(SlotDisplay.ItemStackSlotDisplay::new).toList();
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
        return other instanceof LegacyStackIngredient ingredient && this.source.equals(ingredient.source);
    }

    @Override
    public int hashCode()
    {
        return this.source.hashCode();
    }
}
