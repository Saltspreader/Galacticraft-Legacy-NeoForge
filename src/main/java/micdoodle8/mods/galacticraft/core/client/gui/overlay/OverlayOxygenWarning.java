/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class OverlayOxygenWarning
{
    static void draw(GuiGraphicsExtractor graphics, Minecraft minecraft, float ticks)
    {
        int centerX = graphics.guiWidth() / 4;
        int y = graphics.guiHeight() / 8;
        int alpha = (int) (200 * (Math.sin(ticks / 1.5F) * 0.5F + 0.5F)) + 5;
        graphics.pose().pushMatrix().scale(2, 2);
        graphics.centeredText(minecraft.font, Component.translatable("gui.warning"), centerX, y - 20, 0xFFFF0000);
        graphics.centeredText(minecraft.font, Component.translatable("gui.oxygen.warning"), centerX, y,
                (alpha << 24) | 0x00FF0000);
        graphics.pose().popMatrix();
    }
}
