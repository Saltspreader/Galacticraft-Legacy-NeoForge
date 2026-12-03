/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import java.util.List;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class GuiElementInfoRegion
{
    private final int width;
    private final int height;
    public int xPosition;
    public int yPosition;
    public boolean enabled = true;
    public boolean drawRegion;
    public boolean withinRegion;
    public List<String> tooltipStrings;
    public int parentWidth;
    public int parentHeight;

    public GuiElementInfoRegion(int x, int y, int width, int height, List<String> tooltipStrings,
            int parentWidth, int parentHeight, GuiContainerGC parent)
    {
        this.xPosition = x;
        this.yPosition = y;
        this.width = width;
        this.height = height;
        this.tooltipStrings = tooltipStrings;
        this.parentWidth = parentWidth;
        this.parentHeight = parentHeight;
    }

    public void extract(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, boolean showTooltip)
    {
        this.withinRegion = mouseX >= this.xPosition && mouseX < this.xPosition + this.width
                && mouseY >= this.yPosition && mouseY < this.yPosition + this.height;
        if (this.enabled && this.drawRegion)
        {
            graphics.fill(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height,
                    this.withinRegion ? 0xC8FF0000 : 0x64FF0000);
        }
        if (showTooltip && this.enabled && this.withinRegion && this.tooltipStrings != null && !this.tooltipStrings.isEmpty())
        {
            List<Component> lines = this.tooltipStrings.stream().<Component>map(Component::literal).toList();
            graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
    }
}
