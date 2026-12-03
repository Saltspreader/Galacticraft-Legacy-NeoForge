package micdoodle8.mods.galacticraft.core.recipe;

import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ConfigurableOutputRecipe extends CustomRecipe
{
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Constants.MOD_ID_CORE);
    private static final RegistryObject<RecipeSerializer<ConfigurableOutputRecipe>> SERIALIZER =
        SERIALIZERS.register("configurable_output", () -> new RecipeSerializer<>(
            ShapedRecipe.MAP_CODEC.xmap(ConfigurableOutputRecipe::new, recipe -> recipe.shaped),
            ShapedRecipe.STREAM_CODEC.map(ConfigurableOutputRecipe::new, recipe -> recipe.shaped)));

    private final ShapedRecipe shaped;

    private ConfigurableOutputRecipe(ShapedRecipe shaped)
    {
        this.shaped = shaped;
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        SERIALIZERS.register(context.getModBusGroup());
    }

    @Override
    public RecipeSerializer<ConfigurableOutputRecipe> getSerializer()
    {
        return SERIALIZER.get();
    }

    @Override
    public boolean isSpecial()
    {
        return this.shaped.isSpecial();
    }

    @Override
    public boolean showNotification()
    {
        return this.shaped.showNotification();
    }

    @Override
    public String group()
    {
        return this.shaped.group();
    }

    @Override
    public CraftingBookCategory category()
    {
        return this.shaped.category();
    }

    @Override
    public PlacementInfo placementInfo()
    {
        return this.shaped.placementInfo();
    }

    @Override
    public boolean matches(CraftingInput input, Level level)
    {
        return this.shaped.matches(input, level);
    }

    @Override
    public ItemStack assemble(CraftingInput input)
    {
        ItemStack result = this.shaped.assemble(input);
        if (ConfigManagerCore.quickMode)
        {
            if (result.is(GCItems.battery))
            {
                result.setCount(3);
            }
            else if (result.is(GCBlocks.aluminumWire.asItem()))
            {
                result.setCount(9);
            }
        }
        return result;
    }

    @Override
    public List<RecipeDisplay> display()
    {
        return this.shaped.display().stream().<RecipeDisplay>map(display ->
        {
            if (display instanceof ShapedCraftingRecipeDisplay shapedDisplay)
            {
                ItemStack result = this.assemble(CraftingInput.EMPTY);
                return new ShapedCraftingRecipeDisplay(shapedDisplay.width(), shapedDisplay.height(), shapedDisplay.ingredients(),
                    new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(result)), shapedDisplay.craftingStation());
            }
            return display;
        }).toList();
    }
}
