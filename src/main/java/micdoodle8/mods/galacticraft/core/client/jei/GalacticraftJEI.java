/*
 * Copyright (c) 2023 Team Galacticraft
 * Licensed under the MIT license.
 */

package micdoodle8.mods.galacticraft.core.client.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.api.recipe.ShapedRecipesGC;
import micdoodle8.mods.galacticraft.api.recipe.ShapelessOreRecipeGC;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCrafting;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class GalacticraftJEI implements IModPlugin
{
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "jei");
    private static final int COLUMNS = 5;
    private static final int ROWS = 5;
    private static final int SLOT_SIZE = 18;

    private static final List<Category> CATEGORIES = List.of(
            workbench("rocket_t1", "item.rocket_t1.name", GalacticraftRegistry::getRocketT1Recipes),
            workbench("rocket_t2", "schematic.rocket_t2.name", GalacticraftRegistry::getRocketT2Recipes),
            workbench("rocket_t3", "schematic.rocket_t3.name", GalacticraftRegistry::getRocketT3Recipes),
            workbench("cargo_rocket", "item.cargo_rocket.name", GalacticraftRegistry::getCargoRocketRecipes),
            workbench("buggy", "item.buggy.name", GalacticraftRegistry::getBuggyBenchRecipes),
            workbench("astro_miner", "item.astro_miner.name", GalacticraftRegistry::getAstroMinerRecipes),
            category("circuit_fabricator", "tile.machine2.5.name",
                    () -> List.of(GCItemData.fromLegacyMetadata(GCBlocks.machineBase2, 1, 4)), GalacticraftJEI::circuits),
            category("ingot_compressor", "tile.machine.3.name",
                    () -> List.of(GCItemData.fromLegacyMetadata(GCBlocks.machineBase, 1, 12),
                            new ItemStack(GCBlocks.machineBase2)), GalacticraftJEI::compressor),
            category("oxygen_compressor", "tile.oxygen_compressor.0.name",
                    () -> List.of(new ItemStack(GCBlocks.oxygenCompressor)), GalacticraftJEI::oxygen),
            category("refinery", "tile.refinery.name",
                    () -> List.of(new ItemStack(GCBlocks.refinery)), GalacticraftJEI::refinery),
            category("gas_liquefier", "tile.mars_machine.4.name",
                    () -> List.of(new ItemStack(MarsBlocks.machineT2)), GalacticraftJEI::liquefier),
            category("methane_synthesizer", "tile.mars_machine.5.name",
                    () -> List.of(GCItemData.fromLegacyMetadata(MarsBlocks.machineT2, 1, 4)), GalacticraftJEI::methane));

    @Override
    public Identifier getPluginUid()
    {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration)
    {
        for (var item : BuiltInRegistries.ITEM)
        {
            String namespace = BuiltInRegistries.ITEM.getKey(item).getNamespace();
            if (namespace.equals(Constants.MOD_ID_CORE) || namespace.equals(Constants.MOD_ID_PLANETS))
            {
                registration.registerSubtypeInterpreter(item, (stack, context) -> GCItemData.variant(stack));
            }
        }
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration)
    {
        var gui = registration.getJeiHelpers().getGuiHelper();
        for (Category category : CATEGORIES)
        {
            registration.addRecipeCategories(new MachineCategory(category,
                    gui.createDrawableItemStack(category.stations().get().getFirst())));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration)
    {
        GalacticraftCore.initializeItemData();
        for (Category category : CATEGORIES)
        {
            registration.addRecipes(category.type(), category.recipes().get());
        }
        registration.addItemStackInfo(new ItemStack(GCBlocks.oxygenPipe), Component.translatable("jei.fluid_pipe.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.fuelLoader), Component.translatable("jei.fuel_loader.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.oxygenCollector), Component.translatable("jei.oxygen_collector.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.oxygenDistributor), Component.translatable("jei.oxygen_distributor.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.oxygenSealer), Component.translatable("jei.oxygen_sealer.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.crafting), Component.translatable("jei.magnetic_crafting.info"));
        registration.addItemStackInfo(new ItemStack(GCBlocks.brightLamp), Component.translatable("jei.arc_lamp.info"));
        registration.addItemStackInfo(new ItemStack(GCItems.wrench), Component.translatable("jei.wrench.info"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
    {
        for (Category category : CATEGORIES)
        {
            registration.addCraftingStations(category.type(), VanillaTypes.ITEM_STACK, category.stations().get());
        }
        registration.addCraftingStation(RecipeTypes.CRAFTING, GCBlocks.crafting);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration)
    {
        registration.addRecipeTransferHandler(ContainerCrafting.class, GCMachineMenus.MAGNETIC_CRAFTING_TABLE.get(),
                RecipeTypes.CRAFTING, 1, 9, 10, 36);
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime)
    {
        List<ItemStack> hidden = new ArrayList<>();
        GCItems.hideItemsJEI(hidden::add);
        runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hidden);
    }

    private static Category workbench(String path, String title, Supplier<List<INasaWorkbenchRecipe>> recipes)
    {
        return category(path, title, () -> List.of(new ItemStack(GCBlocks.nasaWorkbench), new ItemStack(GCBlocks.compactNasaWorkbench)),
                () -> recipes.get().stream().map(recipe -> {
                    var inputs = recipe.getRecipeInput().entrySet().stream().sorted(Map.Entry.comparingByKey())
                            .<Object>map(Map.Entry::getValue).toList();
                    return display(inputs, recipe.getRecipeOutput());
                }).toList());
    }

    private static Category category(String path, String title, Supplier<List<ItemStack>> stations, Supplier<List<DisplayRecipe>> recipes)
    {
        return new Category(IRecipeType.create(Constants.MOD_ID_CORE, path, DisplayRecipe.class), Component.translatable(title), stations, recipes);
    }

    private static List<DisplayRecipe> circuits()
    {
        List<DisplayRecipe> displays = new ArrayList<>();
        var recipes = CircuitFabricatorRecipes.getRecipes();
        for (int index = 0; index < recipes.size(); index++)
        {
            displays.add(display(recipes.get(index), CircuitFabricatorRecipes.getOutput(index)));
        }
        return displays;
    }

    private static List<DisplayRecipe> compressor()
    {
        List<DisplayRecipe> displays = new ArrayList<>();
        for (var recipe : CompressorRecipes.getRecipeList())
        {
            if (recipe instanceof ShapedRecipesGC shaped)
            {
                displays.add(display(Arrays.asList(shaped.recipeItems), recipe.getRecipeOutput()));
            }
            else if (recipe instanceof ShapelessOreRecipeGC shapeless)
            {
                displays.add(display(shapeless.getInput(), recipe.getRecipeOutput()));
            }
        }
        return displays;
    }

    private static List<DisplayRecipe> oxygen()
    {
        return GalacticraftRegistry.listAllGearForSlot(micdoodle8.mods.galacticraft.api.item.EnumExtendedInventorySlot.LEFT_TANK)
                .stream().filter(stack -> stack != null && stack.getItem() instanceof ItemOxygenTank)
                .map(stack -> display(List.of(), stack)).toList();
    }

    private static List<DisplayRecipe> refinery()
    {
        ItemStack oil = GCItemData.fromLegacyMetadata(GCItems.oilCanister, 1, 1);
        ItemStack fuel = GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 1);
        ItemStack oilBucket = new ItemStack(GCFluids.OIL.bucket.get());
        ItemStack fuelBucket = new ItemStack(GCFluids.FUEL.bucket.get());
        return List.of(display(List.of(List.of(oil, oilBucket)), fuel), display(List.of(List.of(oil, oilBucket)), fuelBucket));
    }

    private static List<DisplayRecipe> liquefier()
    {
        ItemStack valve = new ItemStack(AsteroidsItems.atmosphericValve);
        return List.of(
                display(List.of(GCItemData.fromLegacyMetadata(AsteroidsItems.methaneCanister, 1, 1)),
                        GCItemData.fromLegacyMetadata(GCItems.fuelCanister, 1, 1)),
                display(List.of(valve), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 1)),
                display(List.of(valve), GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 1)),
                display(List.of(GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 501)),
                        GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLN2, 1, 1)),
                display(List.of(GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 501)),
                        GCItemData.fromLegacyMetadata(AsteroidsItems.canisterLOX, 1, 1)));
    }

    private static List<DisplayRecipe> methane()
    {
        ItemStack methane = GCItemData.fromLegacyMetadata(AsteroidsItems.methaneCanister, 1, 1);
        return List.of(display(List.of(new ItemStack(AsteroidsItems.atmosphericValve)), methane),
                display(List.of(new ItemStack(MarsItems.carbonFragments, 25)), methane));
    }

    private static DisplayRecipe display(List<?> ingredients, ItemStack output)
    {
        return new DisplayRecipe(ingredients.stream().map(GalacticraftJEI::alternatives).toList(), output.copy());
    }

    private static List<ItemStack> alternatives(Object value)
    {
        if (value instanceof ItemStack stack)
        {
            return stack.isEmpty() ? List.of() : List.of(stack.copy());
        }
        if (value instanceof List<?> list)
        {
            return list.stream().filter(ItemStack.class::isInstance).map(ItemStack.class::cast)
                    .filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
        }
        return List.of();
    }

    private record DisplayRecipe(List<List<ItemStack>> inputs, ItemStack output) {}

    private record Category(IRecipeType<DisplayRecipe> type, Component title,
            Supplier<List<ItemStack>> stations, Supplier<List<DisplayRecipe>> recipes) {}

    private record MachineCategory(Category category, IDrawable icon) implements IRecipeCategory<DisplayRecipe>
    {
        @Override
        public IRecipeType<DisplayRecipe> getRecipeType()
        {
            return category.type();
        }

        @Override
        public Component getTitle()
        {
            return category.title();
        }

        @Override
        public IDrawable getIcon()
        {
            return icon;
        }

        @Override
        public int getWidth()
        {
            return (COLUMNS + 2) * SLOT_SIZE;
        }

        @Override
        public int getHeight()
        {
            return ROWS * SLOT_SIZE;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, DisplayRecipe recipe, IFocusGroup focuses)
        {
            for (int index = 0; index < recipe.inputs().size(); index++)
            {
                List<ItemStack> stacks = recipe.inputs().get(index);
                if (!stacks.isEmpty())
                {
                    builder.addSlot(RecipeIngredientRole.INPUT, index % COLUMNS * SLOT_SIZE, index / COLUMNS * SLOT_SIZE)
                            .addItemStacks(stacks);
                }
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, (COLUMNS + 1) * SLOT_SIZE, 2 * SLOT_SIZE)
                    .addItemStack(recipe.output());
        }
    }
}
