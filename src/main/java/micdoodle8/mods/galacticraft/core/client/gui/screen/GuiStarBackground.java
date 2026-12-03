/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** An optional star field for space-themed screens. */
public abstract class GuiStarBackground extends Screen
{
    protected GuiStarBackground()
    {
        this(Component.empty());
    }

    protected GuiStarBackground(Component title)
    {
        super(title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        this.drawBlackBackground(graphics);
        this.renderSkybox(graphics, mouseX, mouseY);
    }

    public void drawBlackBackground(GuiGraphicsExtractor graphics)
    {
        graphics.fill(0, 0, this.width, this.height, 0xFF000000);
    }

    public void renderSkybox(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        if (this.width <= 0 || this.height <= 0)
        {
            return;
        }
        Random stars = new Random(10842L);
        int offsetX = (mouseX - this.width / 2) / 24;
        int offsetY = (mouseY - this.height / 2) / 24;
        for (int i = 0; i < 160; i++)
        {
            int x = Math.floorMod((int) (stars.nextFloat() * this.width) + offsetX, this.width);
            int y = Math.floorMod((int) (stars.nextFloat() * this.height) + offsetY, this.height);
            int light = 80 + stars.nextInt(176);
            int color = 0xFF000000 | light << 16 | light << 8 | light;
            graphics.fill(x, y, x + 1, y + 1, color);
        }
    }
}
