/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import java.util.HashMap;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

public final class NasaWorkbenchRecipes
{
    private NasaWorkbenchRecipes()
    {
    }

    public static void registerCoreRecipes()
    {
        HashMap<Integer, ItemStack> rocket = new HashMap<>();
        rocket.put(1, new ItemStack(GCItems.partNoseCone));
        for (int slot = 2; slot <= 9; slot++)
        {
            rocket.put(slot, new ItemStack(GCItems.heavyPlatingTier1));
        }
        for (int slot : new int[] {10, 11, 13, 14})
        {
            rocket.put(slot, new ItemStack(GCItems.partFins));
        }
        rocket.put(12, new ItemStack(GCItems.rocketEngine));
        for (ItemStack chest : RecipeItemTags.getOres("chestWood"))
        {
            registerStorageVariants(rocket, 15, chest, GCItems.rocketTier1, 0, false, GalacticraftRegistry::addT1RocketRecipe);
        }

        HashMap<Integer, ItemStack> buggy = new HashMap<>();
        for (int slot = 1; slot <= 12; slot++)
        {
            buggy.put(slot, new ItemStack(GCItems.heavyPlatingTier1));
        }
        buggy.put(6, GCItemData.fromLegacyMetadata(GCItems.partBuggy, 1, 1));
        for (int slot = 13; slot <= 16; slot++)
        {
            buggy.put(slot, new ItemStack(GCItems.partBuggy));
        }
        registerStorageVariants(buggy, 17, GCItemData.fromLegacyMetadata(GCItems.partBuggy, 1, 2),
            GCItems.buggy, 0, false, GalacticraftRegistry::addMoonBuggyRecipe);
    }

    public static void registerMarsRecipes()
    {
        HashMap<Integer, ItemStack> input = new HashMap<>();
        input.put(1, new ItemStack(GCItems.partNoseCone));
        input.put(2, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(3, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(4, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(5, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(6, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(7, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(8, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(9, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(10, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(11, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(12, GCItemData.fromLegacyMetadata(GCItems.rocketEngine, 1, 1));
        input.put(13, new ItemStack(GCItems.partFins));
        input.put(14, new ItemStack(GCItems.partFins));
        input.put(15, new ItemStack(GCItems.rocketEngine));
        input.put(16, GCItemData.fromLegacyMetadata(GCItems.rocketEngine, 1, 1));
        input.put(17, new ItemStack(GCItems.partFins));
        input.put(18, new ItemStack(GCItems.partFins));
        var woodChests = RecipeItemTags.getOres("chestWood");
        for (ItemStack chest : woodChests)
        {
            registerStorageVariants(input, 19, chest, MarsItems.rocketMars, 0, false, GalacticraftRegistry::addT2RocketRecipe);
        }

        input = new HashMap<>();
        input.put(1, new ItemStack(GCItems.partNoseCone));
        input.put(2, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 14));
        input.put(3, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(4, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(5, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(6, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(7, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(8, GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3));
        input.put(9, new ItemStack(GCItems.partFins));
        input.put(10, new ItemStack(GCItems.partFins));
        input.put(11, new ItemStack(GCItems.rocketEngine));
        input.put(12, new ItemStack(GCItems.partFins));
        input.put(13, new ItemStack(GCItems.partFins));

        for (ItemStack chest : woodChests)
        {
            registerStorageVariants(input, 14, chest, MarsItems.rocketMars, 10, true, GalacticraftRegistry::addCargoRocketRecipe);
        }
    }

    public static void registerAsteroidsRecipes()
    {
        HashMap<Integer, ItemStack> input = new HashMap<>();
        ItemStack plateTier3 = GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 5);
        ItemStack rocketFinsTier2 = GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 2);
        input.put(1, new ItemStack(AsteroidsItems.heavyNoseCone));
        input.put(2, plateTier3);
        input.put(3, plateTier3);
        input.put(4, plateTier3);
        input.put(5, plateTier3);
        input.put(6, plateTier3);
        input.put(7, plateTier3);
        input.put(8, plateTier3);
        input.put(9, plateTier3);
        input.put(10, plateTier3);
        input.put(11, plateTier3);
        input.put(12, GCItemData.fromLegacyMetadata(GCItems.rocketEngine, 1, 1));
        input.put(13, rocketFinsTier2);
        input.put(14, rocketFinsTier2);
        input.put(15, GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 1));
        input.put(16, GCItemData.fromLegacyMetadata(GCItems.rocketEngine, 1, 1));
        input.put(17, rocketFinsTier2);
        input.put(18, rocketFinsTier2);
        var woodChests = RecipeItemTags.getOres("chestWood");
        for (ItemStack chest : woodChests)
        {
            registerStorageVariants(input, 19, chest, AsteroidsItems.tier3Rocket, 0, false, GalacticraftRegistry::addT3RocketRecipe);
        }

        for (ItemStack woodChest : woodChests)
        {
            input = new HashMap<Integer, ItemStack>();
            input.put(1, new ItemStack(GCItems.heavyPlatingTier1));
            input.put(3, new ItemStack(GCItems.heavyPlatingTier1));
            input.put(5, new ItemStack(GCItems.heavyPlatingTier1));
            input.put(11, new ItemStack(GCItems.heavyPlatingTier1));
            input.put(2, new ItemStack(AsteroidsItems.orionDrive));
            input.put(4, new ItemStack(AsteroidsItems.orionDrive));
            input.put(9, new ItemStack(AsteroidsItems.orionDrive));
            input.put(10, new ItemStack(AsteroidsItems.orionDrive));
            input.put(12, new ItemStack(AsteroidsItems.orionDrive));
            input.put(6, GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 14));
            input.put(7, woodChest);
            input.put(8, woodChest);
            input.put(13, GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 8));
            input.put(14, new ItemStack(GCItems.flagPole));
            GalacticraftRegistry.addAstroMinerRecipe(new NasaWorkbenchRecipe(new ItemStack(AsteroidsItems.astroMiner, 1), input));
        }
    }

    private static void registerStorageVariants(HashMap<Integer, ItemStack> base, int firstStorageSlot,
        ItemStack storage, Item output, int baseVariant, boolean requiresStorage, Consumer<NasaWorkbenchRecipe> register)
    {
        for (int mask = requiresStorage ? 1 : 0; mask < 8; mask++)
        {
            HashMap<Integer, ItemStack> input = new HashMap<>(base);
            for (int index = 0; index < 3; index++)
            {
                input.put(firstStorageSlot + index, (mask & (1 << index)) == 0 ? ItemStack.EMPTY : storage);
            }
            ItemStack result = GCItemData.variantStack(output, 1, baseVariant + Integer.bitCount(mask));
            register.accept(new NasaWorkbenchRecipe(result, input));
        }
    }
}
