/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.recipe;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

public class ShapelessOreRecipeGC implements IRecipeUpdatable
{

    protected ItemStack output = null;
    protected ArrayList<Object> input = new ArrayList<Object>();

    public ShapelessOreRecipeGC(Block result, Object... recipe)
    {
        this(new ItemStack(result), recipe);
    }

    public ShapelessOreRecipeGC(Item result, Object... recipe)
    {
        this(new ItemStack(result), recipe);
    }

    public ShapelessOreRecipeGC(ItemStack result, Object... recipe)
    {
        output = result.copy();
        for (Object in : recipe)
        {
            if (in instanceof ItemStack)
            {
                input.add(((ItemStack) in).copy());
            } else if (in instanceof Item)
            {
                input.add(new ItemStack((Item) in));
            } else if (in instanceof Block)
            {
                input.add(new ItemStack((Block) in));
            } else if (in instanceof String name)
            {
                // Copper alternatives depend on the loaded tags and the server's config.
                input.add(RecipeItemTags.isCopperIngotName(name) ? name : RecipeItemTags.getOres(name));
            } else
            {
                StringBuilder ret = new StringBuilder("Invalid compressor shapeless ore recipe: ");
                for (Object tmp : recipe)
                {
                    ret.append(tmp).append(", ");
                }
                ret.append(output);
                throw new RuntimeException(ret.toString());
            }
        }
    }

    @Override
    public boolean canFit(int width, int height)
    {
        return width * height >= input.size();
    }

    @Override
    public ItemStack getRecipeOutput()
    {
        return output;
    }

    @Override
    public ItemStack getCraftingResult(CraftingContainer var1)
    {
        return output.copy();
    }

    @SuppressWarnings("unchecked")
    @Override
    public boolean matches(CraftingContainer var1, Level world)
    {
        List<Object> required = new LinkedList<>(getInput());

        for (int x = 0; x < var1.getContainerSize(); x++)
        {
            ItemStack slot = var1.getItem(x);

            if (!slot.isEmpty())
            {
                boolean inRecipe = false;
                Iterator<Object> req = required.iterator();

                while (req.hasNext())
                {
                    boolean match = false;

                    Object next = req.next();

                    if (next instanceof ItemStack)
                    {
                        match = RecipeItemTags.itemMatches((ItemStack) next, slot, false);
                    } else if (next instanceof List)
                    {
                        Iterator<ItemStack> itr = ((List<ItemStack>) next).iterator();
                        while (itr.hasNext() && !match)
                        {
                            match = RecipeItemTags.itemMatches(itr.next(), slot, false);
                        }
                    }

                    if (match)
                    {
                        inRecipe = true;
                        required.remove(next);
                        break;
                    }
                }

                if (!inRecipe)
                {
                    return false;
                }
            }
        }

        return required.isEmpty();
    }

    @SuppressWarnings("unchecked")
    public boolean matches(List<ItemStack> var1)
    {
        List<Object> required = new LinkedList<>(getInput());

        for (ItemStack slot : var1)
        {
            if (slot != null)
            {
                boolean inRecipe = false;
                Iterator<Object> req = required.iterator();

                while (req.hasNext())
                {
                    boolean match = false;

                    Object next = req.next();

                    if (next instanceof ItemStack)
                    {
                        match = RecipeItemTags.itemMatches((ItemStack) next, slot, false);
                    } else if (next instanceof List)
                    {
                        Iterator<ItemStack> itr = ((List<ItemStack>) next).iterator();
                        while (itr.hasNext() && !match)
                        {
                            match = RecipeItemTags.itemMatches(itr.next(), slot, false);
                        }
                    }

                    if (match)
                    {
                        inRecipe = true;
                        required.remove(next);
                        break;
                    }
                }

                if (!inRecipe)
                {
                    return false;
                }
            }
        }

        return required.isEmpty();
    }

    public ArrayList<Object> getInput()
    {
        ArrayList<Object> resolved = new ArrayList<>(this.input.size());
        for (Object ingredient : this.input)
        {
            resolved.add(resolveIngredient(ingredient));
        }
        return resolved;
    }

    private static Object resolveIngredient(Object ingredient)
    {
        return ingredient instanceof String name ? RecipeItemTags.getOres(name) : ingredient;
    }

    @Override
    public void replaceInput(ItemStack inputA, List<ItemStack> inputB)
    {
        for (int i = 0; i < this.input.size(); i++)
        {
            Object test = resolveIngredient(this.input.get(i));
            if (test instanceof ItemStack && GCItemData.sameItemAndMetadata(inputA, (ItemStack) test) && RecipeUtil.areItemStackTagsEqual(inputA, (ItemStack) test))
            {
                this.input.set(i, inputB);
            } else if (test instanceof List<?> && itemListContains((List<?>) test, inputA))
            {
                this.input.set(i, inputB);
            }
        }
    }

    @Override
    public void replaceInput(ItemStack inputB)
    {
        for (int i = 0; i < this.input.size(); i++)
        {
            Object test = resolveIngredient(this.input.get(i));
            if (test instanceof List<?> && itemListContains((List<?>) test, inputB))
            {
                this.input.set(i, inputB);
            }
        }
    }

    private static boolean itemListContains(List<?> test, ItemStack stack)
    {
        for (Object b : test)
        {
            if (b instanceof ItemStack && GCItemData.sameItemAndMetadata(stack, (ItemStack) b) && RecipeUtil.areItemStackTagsEqual(stack, (ItemStack) b))
                return true;
        }
        return false;
    }
}
