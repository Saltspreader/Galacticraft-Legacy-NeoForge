/*
 * Copyright (c) 2023 Team Galacticraft
 * Licensed under the MIT license.
 */

package micdoodle8.mods.galacticraft.core.client.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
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
import micdoodle8.mods.galacticraft.core.recipe.EmergencyKitRecipe;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

@JeiPlugin
public final class GalacticraftJEI implements IModPlugin
{
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "jei");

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
            Layout layout = category.layout();
            registration.addRecipeCategories(new MachineCategory(category,
                    gui.createDrawableItemStack(category.stations().get().getFirst()),
                    gui.createDrawable(layout.texture(), layout.u(), layout.v(), layout.width(), layout.height())));
        }
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration)
    {
        registration.getCraftingCategory().addExtension(EmergencyKitRecipe.class, new ICraftingCategoryExtension<EmergencyKitRecipe>()
        {
            @Override
            public List<SlotDisplay> getIngredients(RecipeHolder<EmergencyKitRecipe> recipe)
            {
                return recipe.value().craftingDisplay().ingredients();
            }

            @Override
            public int getWidth(RecipeHolder<EmergencyKitRecipe> recipe)
            {
                return EmergencyKitRecipe.SIZE;
            }

            @Override
            public int getHeight(RecipeHolder<EmergencyKitRecipe> recipe)
            {
                return EmergencyKitRecipe.SIZE;
            }
        });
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
                    var slots = recipe.getRecipeInput();
                    int lastSlot = slots.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
                    var inputs = IntStream.rangeClosed(1, lastSlot)
                            .mapToObj(slot -> slots.getOrDefault(slot, ItemStack.EMPTY)).toList();
                    return display(inputs, recipe.getRecipeOutput());
                }).toList());
    }

    private static Category category(String path, String title, Supplier<List<ItemStack>> stations, Supplier<List<DisplayRecipe>> recipes)
    {
        return new Category(IRecipeType.create(Constants.MOD_ID_CORE, path, DisplayRecipe.class), Component.translatable(title), stations, recipes, Layout.forCategory(path));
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
            Supplier<List<ItemStack>> stations, Supplier<List<DisplayRecipe>> recipes, Layout layout) {}

    private record MachineCategory(Category category, IDrawable icon, IDrawable background) implements IRecipeCategory<DisplayRecipe>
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
            return background.getWidth();
        }

        @Override
        public int getHeight()
        {
            return background.getHeight();
        }

        @Override
        public void draw(DisplayRecipe recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY)
        {
            background.draw(graphics);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, DisplayRecipe recipe, IFocusGroup focuses)
        {
            Layout layout = category.layout();
            for (int index = 0; index < Math.min(recipe.inputs().size(), layout.inputs().size()); index++)
            {
                List<ItemStack> stacks = recipe.inputs().get(index);
                if (!stacks.isEmpty())
                {
                    SlotPosition position = layout.inputs().get(index);
                    builder.addSlot(RecipeIngredientRole.INPUT, position.x() + 1, position.y() + 1).addItemStacks(stacks);
                }
            }
            SlotPosition output = layout.output();
            builder.addSlot(RecipeIngredientRole.OUTPUT, output.x() + 1, output.y() + 1).addItemStack(recipe.output());
        }
    }

    private record SlotPosition(int x, int y) {}

    private record Layout(Identifier texture, int u, int v, int width, int height,
            List<SlotPosition> inputs, SlotPosition output)
    {
        private static Layout forCategory(String path)
        {
            return switch (path)
            {
                case "rocket_t1" -> layout(Constants.MOD_ID_CORE, "rocketbench.png", 3, 4, 168, 130, 138, 91,
                        44, 14, 35, 32, 35, 50, 35, 68, 35, 86, 53, 32, 53, 50,
                        53, 68, 53, 86, 17, 104, 17, 86, 44, 104, 71, 86, 71, 104,
                        89, 7, 115, 7, 141, 7);
                case "rocket_t2" -> layout(Constants.MOD_ID_PLANETS, "schematic_rocket_t2_recipe.png", 0, 0, 168, 126, 138, 95,
                        44, 0, 35, 18, 35, 36, 35, 54, 35, 72, 35, 90, 53, 18,
                        53, 36, 53, 54, 53, 72, 53, 90, 17, 72, 17, 90, 71, 90,
                        44, 108, 71, 72, 17, 108, 71, 108, 89, 7, 115, 7, 141, 7);
                case "rocket_t3" -> layout(Constants.MOD_ID_PLANETS, "schematic_rocket_t3_recipe.png", 0, 0, 168, 126, 138, 95,
                        44, 0, 35, 18, 35, 36, 35, 54, 35, 72, 35, 90, 53, 18,
                        53, 36, 53, 54, 53, 72, 53, 90, 17, 72, 17, 90, 71, 90,
                        44, 108, 71, 72, 17, 108, 71, 108, 89, 7, 115, 7, 141, 7);
                case "cargo_rocket" -> layout(Constants.MOD_ID_PLANETS, "schematic_rocket_cargo.png", 3, 4, 168, 125, 138, 91,
                        44, 13, 44, 31, 35, 49, 35, 67, 35, 85, 53, 49, 53, 67,
                        53, 85, 17, 85, 71, 85, 44, 103, 17, 103, 71, 103, 89, 7,
                        115, 7, 141, 7);
                case "buggy" -> layout(Constants.MOD_ID_CORE, "buggybench.png", 3, 4, 168, 130, 138, 102,
                        35, 36, 53, 36, 71, 36, 35, 54, 71, 54, 53, 54, 35, 72,
                        53, 72, 71, 72, 35, 90, 53, 90, 71, 90, 17, 36, 17, 90,
                        89, 36, 89, 90, 89, 7, 115, 7, 141, 7);
                case "astro_miner" -> layout(Constants.MOD_ID_PLANETS, "schematic_astro_miner.png", 3, 39, 168, 91, 138, 58,
                        23, 21, 41, 21, 59, 21, 77, 21, 12, 39, 30, 39, 48, 39,
                        66, 39, 84, 39, 40, 57, 58, 57, 76, 57, 4, 63, 22, 63);
                case "circuit_fabricator" -> layout(Constants.MOD_ID_CORE, "circuit_fabricator.png", 3, 4, 168, 101, 148, 81,
                        11, 12, 70, 41, 70, 59, 118, 41, 141, 15);
                case "ingot_compressor" -> layout(Constants.MOD_ID_CORE, "ingot_compressor.png", 18, 17, 137, 78, 119, 20,
                        0, 0, 18, 0, 36, 0, 0, 18, 18, 18, 36, 18, 0, 36,
                        18, 36, 36, 36);
                case "oxygen_compressor" -> layout(Constants.MOD_ID_CORE, "compressor.png", 3, 4, 168, 80, 129, 61);
                case "refinery" -> layout(Constants.MOD_ID_CORE, "refinery_recipe.png", 3, 4, 168, 64, 113, 2,
                        39, 2);
                case "gas_liquefier" -> layout(Constants.MOD_ID_PLANETS, "gas_liquefier_recipe.png", 3, 4, 168, 64, 104, 2,
                        39, 2);
                case "methane_synthesizer" -> layout(Constants.MOD_ID_PLANETS, "methane_synthesizer_recipe.png", 3, 4, 168, 66, 113, 2,
                        49, 2);
                default -> throw new IllegalArgumentException("Unknown Galacticraft JEI category: " + path);
            };
        }

        private static Layout layout(String namespace, String image, int u, int v, int width, int height,
                int outputX, int outputY, int... inputCoordinates)
        {
            List<SlotPosition> inputs = new ArrayList<>();
            for (int index = 0; index < inputCoordinates.length; index += 2)
            {
                inputs.add(new SlotPosition(inputCoordinates[index], inputCoordinates[index + 1]));
            }
            return new Layout(Identifier.fromNamespaceAndPath(namespace, "textures/gui/" + image),
                    u, v, width, height, List.copyOf(inputs), new SlotPosition(outputX, outputY));
        }
    }
}
