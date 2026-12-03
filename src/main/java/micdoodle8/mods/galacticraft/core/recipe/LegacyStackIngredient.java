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
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class LegacyStackIngredient implements ICustomIngredient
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
    private static final DeferredRegister<IngredientType<?>> SERIALIZERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, Constants.MOD_ID_CORE);
    private static final DeferredHolder<IngredientType<?>, IngredientType<LegacyStackIngredient>> SERIALIZER =
        SERIALIZERS.register("legacy_stack", () ->
            new IngredientType<>(CODEC, ByteBufCodecs.fromCodecWithRegistries(CODEC.codec())));

    private final Either<String, StackVariant> source;

    private LegacyStackIngredient(Either<String, StackVariant> source)
    {
        this.source = source;
    }

    public static void register(IEventBus modBus)
    {
        SERIALIZERS.register(modBus);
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
    public IngredientType<?> getType()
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
