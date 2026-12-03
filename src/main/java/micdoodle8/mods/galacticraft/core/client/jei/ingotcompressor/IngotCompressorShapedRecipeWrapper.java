/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.jei.ingotcompressor;

import java.awt.Color;
import java.util.Arrays;
import javax.annotation.Nonnull;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import micdoodle8.mods.galacticraft.api.recipe.ShapedRecipesGC;
import micdoodle8.mods.galacticraft.core.client.jei.GalacticraftJEI;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

public class IngotCompressorShapedRecipeWrapper implements IRecipeWrapper
{

    @Nonnull private final ShapedRecipesGC recipe;

    public IngotCompressorShapedRecipeWrapper(@Nonnull ShapedRecipesGC recipe)
    {
        this.recipe = recipe;
    }

    @Override
    public void getIngredients(IIngredients ingredients)
    {
        ingredients.setInputs(ItemStack.class, Arrays.asList(recipe.recipeItems));
        ingredients.setOutput(ItemStack.class, recipe.getRecipeOutput());
    }

    public void drawInfo(GuiGraphicsExtractor graphics, Minecraft mc, int recipeWidth, int recipeHeight, int mouseX, int mouseY)
    {
        if (GalacticraftJEI.hidden.contains(this))
        {
            Font font = mc.font;
            String experienceString = "Asteroids Challenge";
            GCCoreUtil.drawStringCentered(graphics, font, experienceString, 69, 8, Color.gray.getRGB());
            experienceString = "game mode only!";
            GCCoreUtil.drawStringCentered(graphics, font, experienceString, 69, 20, Color.gray.getRGB());
            return;
        }
        FurnaceRecipes furnaceRecipes = FurnaceRecipes.instance();
        float experience = 0;

        try
        {
            experience = furnaceRecipes.getSmeltingExperience(this.recipe.getRecipeOutput());
        } catch (Exception e)
        {
        }

        if (experience > 0)
        {
            String experienceString = GCCoreUtil.translateWithFormat("gui.jei.category.smelting.experience", experience);
            Font font = mc.font;
            int stringWidth = font.width(experienceString);
            graphics.text(font, experienceString, recipeWidth + 6 - stringWidth, 8, Color.gray.getRGB(), false);
        }
    }

    public boolean matches(ShapedRecipesGC test)
    {
        return this.recipe == test;
    }
}
