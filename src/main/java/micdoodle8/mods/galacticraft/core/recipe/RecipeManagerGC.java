/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.fluid.FluidRegistryLookup;
import net.minecraftforge.fml.LogicalSide;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.CircuitFabricatorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.api.recipe.SpaceStationRecipe;
import micdoodle8.mods.galacticraft.api.world.SpaceStationType;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.items.ItemBasic;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;


public class RecipeManagerGC
{

    public static ArrayList<ItemStack> aluminumIngots              = new ArrayList<>();
    private static boolean             configSaved_RequireGCmetals = true;
    private static String              configSaved_Silicon         = "-";

    public static void loadCompatibilityRecipes()
    {
        if (CompatibilityManager.modAALoaded)
        {
            CompatModuleActuallyAdditions.addRecipes();
        }

        RecipeManagerGC.addExNihiloHeatSource();
    }

    public static void addUniversalRecipes()
    {
        // Look im just following orders here

        Object meteoricIronIngot = new ItemStack(GCItems.itemBasicMoon, 1);
        Object meteoricIronPlate = GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, 1, 1);
        Object deshIngot = GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2);

        aluminumIngots.addAll(RecipeItemTags.getOres("ingotAluminum"));
        ArrayList<ItemStack> addedList = new ArrayList<>();
        for (ItemStack ingotNew : RecipeItemTags.getOres("ingotAluminium"))
        {
            boolean flag = false;
            for (ItemStack ingotDone : aluminumIngots)
            {
                if (ItemStack.matches(ingotNew, ingotDone))
                {
                    flag = true;
                    break;
                }
            }
            if (!flag)
            {
                addedList.add(ingotNew);
                RecipeItemTags.registerOre("ingotAluminum", ingotNew);
            }
        }
        if (addedList.size() > 0)
        {
            aluminumIngots.addAll(addedList);
            addedList.clear();
        }
        for (ItemStack ingotNew : RecipeItemTags.getOres("ingotNaturalAluminum"))
        {
            for (ItemStack ingotDone : aluminumIngots)
            {
                if (!ItemStack.matches(ingotNew, ingotDone))
                {
                    addedList.add(ingotNew);
                }
            }
        }
        if (addedList.size() > 0)
        {
            aluminumIngots.addAll(addedList);
        }

        final HashMap<Object, Integer> spaceStationRequirements = new HashMap<>(4, 1.0F);
        spaceStationRequirements.put("ingotTin", 32);
        spaceStationRequirements.put(aluminumIngots, 16);
        spaceStationRequirements.put(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, ItemBasic.WAFER_ADVANCED), 1);
        spaceStationRequirements.put(Items.IRON_INGOT, 24);
        GalacticraftRegistry.registerSpaceStation(new SpaceStationType(ConfigManagerCore.idDimensionOverworldOrbit, ConfigManagerCore.idDimensionOverworld, new SpaceStationRecipe(spaceStationRequirements)));

        // EmergencyKit

        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 6), "ingotCopper", "ingotCopper");
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 7), "ingotTin", "ingotTin");
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 8), "ingotAluminum", "ingotAluminum");

        /*
         * // Support for all the spellings of Aluminum for (ItemStack stack :
         * aluminumIngots) { CompressorRecipes.addShapelessRecipe(new
         * ItemStack(GCItems.basicItem, 1, 8), stack, stack); }
         */
        if (RecipeItemTags.getOres("ingotBronze").size() > 0)
        {
            CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 10), "ingotBronze", "ingotBronze");
        }
        if (RecipeItemTags.getOres("ingotSteel").size() > 0)
        {
            CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 9), "ingotSteel", "ingotSteel");
            CompressorRecipes.steelIngotsPresent = true;
        }
        CompressorRecipes.steelRecipeGC = Arrays.asList(new ItemStack(Items.COAL), GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 11), new ItemStack(Items.COAL));
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 9), Items.COAL, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 11), Items.COAL);
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 10), GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 6), GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 7));
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 11), Items.IRON_INGOT, Items.IRON_INGOT);
        CompressorRecipes.addShapelessRecipe(GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, 1, 1), meteoricIronIngot);
        CompressorRecipes.addRecipe(new ItemStack(GCItems.heavyPlatingTier1, 2), "XYZ", "XYZ", 'X', GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 9), 'Y', GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 8), 'Z', GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 10));

        ItemStack solarPanels = GCItemData.fromLegacyMetadata(GCItems.basicItem, 9, 12);
        ItemStack basicWafers = GCItemData.fromLegacyMetadata(GCItems.basicItem, 3, 13);
        ItemStack advancedWafers = GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 14);
        ItemStack silicon = GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 2);
        CircuitFabricatorRecipes.addRecipe(solarPanels, Arrays.asList(new ItemStack(Items.DIAMOND), silicon, silicon, new ItemStack(Items.REDSTONE), new ItemStack(Items.LAPIS_LAZULI)));
        CircuitFabricatorRecipes.addRecipe(basicWafers, Arrays.asList(new ItemStack(Items.DIAMOND), silicon, silicon, new ItemStack(Items.REDSTONE), new ItemStack(Blocks.REDSTONE_TORCH)));
        CircuitFabricatorRecipes.addRecipe(advancedWafers, Arrays.asList(new ItemStack(Items.DIAMOND), silicon, silicon, new ItemStack(Items.REDSTONE), new ItemStack(Items.REPEATER)));
    }

    public static void setConfigurableRecipes()
    {
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.CLIENT && CompatibilityManager.modJEILoaded)
            TickHandlerClient.updateJEIhiding = true;

        ItemStack meteoricIronIngot = new ItemStack(GCItems.itemBasicMoon, 1);
        boolean doMetalsToOreDict = configSaved_RequireGCmetals && !ConfigManagerCore.recipesRequireGCAdvancedMetals;
        boolean doMetalsToGC = !configSaved_RequireGCmetals && ConfigManagerCore.recipesRequireGCAdvancedMetals;
        configSaved_RequireGCmetals = ConfigManagerCore.recipesRequireGCAdvancedMetals;

        boolean doSilicon = !ConfigManagerCore.otherModsSilicon.equals(configSaved_Silicon);
        configSaved_Silicon = ConfigManagerCore.otherModsSilicon;

        if (doSilicon)
        {
            ItemStack siliconGC = GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 2);
            boolean needNewList = true;
            List<ItemStack> silicons = RecipeItemTags.getOres(ConfigManagerCore.otherModsSilicon);
            if (silicons.size() > 0)
            {
                for (ItemStack s : silicons)
                {
                    if (GCItemData.sameItemAndMetadata(s, siliconGC))
                    {
                        needNewList = false;
                        break;
                    }
                }
            }
            if (needNewList)
            {
                List<ItemStack> newList = new ArrayList<>(1 + silicons.size());
                newList.add(siliconGC);
                if (silicons.size() > 0)
                    newList.addAll(silicons);
                silicons = newList;
            }
            CircuitFabricatorRecipes.replaceRecipeIngredient(siliconGC, silicons);
        }

        if (doMetalsToOreDict || doMetalsToGC)
        {
            if (ConfigManagerCore.recipesRequireGCAdvancedMetals)
            {
                CompressorRecipes.replaceRecipeIngredient(meteoricIronIngot);
            }
            else
            {
                CompressorRecipes.replaceRecipeIngredient(meteoricIronIngot, RecipeItemTags.getOres("ingotMeteoricIron"));
            }
            setConfigurableRecipesPlanets();

            // Update Advanced Wafer in space station recipe
            ItemStack sswafer = GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, ItemBasic.WAFER_ADVANCED);
            for (SpaceStationType station : GalacticraftRegistry.getSpaceStationData())
            {
                HashMap<Object, Integer> ssrecipe = station.getRecipeForSpaceStation().getInput();
                if (doMetalsToOreDict)
                {
                    ItemStack found = null;
                    for (Object test : ssrecipe.keySet())
                    {
                        if (test instanceof ItemStack && GCItemData.sameItemAndMetadata((ItemStack) test, sswafer))
                        {
                            found = (ItemStack) test;
                            break;
                        }
                    }
                    if (found != null)
                    {
                        ssrecipe.remove(found);
                        ssrecipe.put(RecipeItemTags.getOres("waferAdvanced"), 1);
                    }
                }
                else if (doMetalsToGC)
                {
                    Object found = null;
                    for (Object test : ssrecipe.keySet())
                    {
                        if (test instanceof List<?> ingredients && ingredients.stream().anyMatch(ingredient ->
                            ingredient instanceof ItemStack stack && GCItemData.sameItemAndMetadata(stack, sswafer)
                                && RecipeUtil.areItemStackTagsEqual(stack, sswafer)))
                        {
                            found = test;
                            break;
                        }
                    }
                    if (found != null)
                    {
                        ssrecipe.remove(found);
                        ssrecipe.put(sswafer, 1);
                    }
                }
            }
        }
    }

    private static void setConfigurableRecipesPlanets()
    {
        if (ConfigManagerCore.recipesRequireGCAdvancedMetals)
        {
            CompressorRecipes.replaceRecipeIngredient(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2));
            CompressorRecipes.replaceRecipeIngredient(new ItemStack(AsteroidsItems.basicItem, 1));
        }
        else
        {
            CompressorRecipes.replaceRecipeIngredient(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2), RecipeItemTags.getOres("ingotDesh"));
            CompressorRecipes.replaceRecipeIngredient(new ItemStack(AsteroidsItems.basicItem, 1), RecipeItemTags.getOres("ingotTitanium"));
        }
    }

    private static void addExNihiloHeatSource()
    {
        try
        {
            Class<?> registry = Class.forName("exnihilo.registries.HeatRegistry");
            Method m = registry.getMethod("register", Block.class, float.class);
            m.invoke(null, GCBlocks.unlitTorchLit, 0.1F);
            for (Block torch : GCBlocks.otherModTorchesLit)
            {
                m.invoke(null, torch, 0.1F);
            }
            GalacticraftCore.logger.info("Successfully added space torches as heat sources for Ex Nihilo crucibles etc");
        } catch (Throwable e)
        {}
    }
}
