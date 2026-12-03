/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.api.recipe.SchematicEvent.FlipPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicEvent.Unlock;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

public class SchematicRegistry
{

    public static ArrayList<ISchematicPage> schematicRecipes = new ArrayList<ISchematicPage>();
    public static ArrayList<ItemStack> schematicItems = new ArrayList<>();
    public static ArrayList<Identifier> textures = new ArrayList<>();

    /**
     * Register a new schematic page
     */
    public static void registerSchematicRecipe(ISchematicPage page)
    {
        if (!SchematicRegistry.schematicRecipes.contains(page))
        {
            SchematicRegistry.schematicRecipes.add(page);
        }
    }

    /**
     * Finds the recipe for the given itemstack
     *
     * @param stack the itemstack to be searched with
     * @return the recipe that requires the provided itemstack
     */
    public static ISchematicPage getMatchingRecipeForItemStack(ItemStack stack)
    {
        for (final ISchematicPage schematic : SchematicRegistry.schematicRecipes)
        {
            final ItemStack requiredItem = schematic.getRequiredItem();

            if (requiredItem != null && stack != null && GCItemData.sameItemAndMetadata(requiredItem, stack))
            {
                return schematic;
            }
        }

        return null;
    }

    /**
     * Finds the recipe for the given recipe ID
     *
     * @param id the ID to be searched with
     * @return the recipe that has and ID equal to the one provided
     */
    public static ISchematicPage getMatchingRecipeForID(int id)
    {
        for (final ISchematicPage schematic : SchematicRegistry.schematicRecipes)
        {
            if (schematic.getPageID() == id)
            {
                return schematic;
            }
        }

        return null;
    }

    /**
     * Called when a player unlocks a page. Used internally.
     *
     * @param player the player that unlocked the schematic
     * @param page the schematic page to be unlocked
     */
    public static void addUnlockedPage(ServerPlayer player, ISchematicPage page)
    {
        // Used internally to add page to player's list of unlocked schematics.
        // No need to subscribe to this event
        if (page != null)
            NeoForge.EVENT_BUS.post(new Unlock(player, page));
    }

    /**
     * Called when a player unlocks a page. Used internally.
     *
     * @param player the player that unlocked the schematic
     * @param stack the itemstack the player has provided
     * @return the schematic page that was unlocked
     */
    public static ISchematicPage unlockNewPage(ServerPlayer player, ItemStack stack)
    {
        if (stack != null)
        {
            final ISchematicPage schematic = SchematicRegistry.getMatchingRecipeForItemStack(stack);

            if (schematic != null)
            {
                SchematicRegistry.addUnlockedPage(player, schematic);

                return schematic;
            }
        }

        return null;
    }

    /**
     * Finds the correct schematic when player presses NEXT
     *
     * @param currentIndex the current index of unlocked schematics the player
     *        is viewing
     * @return the schematic page that will be shown when the player clicks NEXT
     */
    public static void flipToNextPage(Screen cs, int currentIndex)
    {
        // Used internally inside Galacticraft to flip to the next page. No need
        // to subscribe to this event.
        NeoForge.EVENT_BUS.post(new FlipPage(cs, null, currentIndex, 1));
    }

    /**
     * Finds the correct schematic when player presses BACK
     *
     * @param currentIndex the current index of unlocked schematics the player
     *        is viewing
     * @return the schematic page that will be shown when the player clicks BACK
     */
    public static void flipToLastPage(Screen cs, int currentIndex)
    {
        // Used internally inside Galacticraft to flip to the last page. No need
        // to subscribe to this event.
        NeoForge.EVENT_BUS.post(new FlipPage(cs, null, currentIndex, -1));
    }

    public static void registerTexture(Identifier loc)
    {
        textures.add(loc);
    }

    public static Identifier getSchematicTexture(int index)
    {
        if (index >= 0 && index < textures.size())
            return textures.get(index);

        GalacticraftCore.logger.debug("couldn't find render texture for " + index);
        return textures.isEmpty() ? Identifier.withDefaultNamespace("textures/misc/unknown_pack.png") : textures.get(0);
    }

    public static int registerSchematicItem(ItemStack item)
    {
        int index = schematicItems.size();
        schematicItems.add(item);
        return index;
    }

    public static ItemStack getSchematicItem(int index)
    {
        if (index >= 0 && index < schematicItems.size())
            return schematicItems.get(index).copy();

        GalacticraftCore.logger.debug("couldn't find schematic item for " + index);
        return schematicItems.isEmpty() ? ItemStack.EMPTY : schematicItems.get(0).copy();
    }
}
