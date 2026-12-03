/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public abstract class GuiContainerGC<M extends AbstractContainerMenu> extends AbstractContainerScreen<M>
{
    public final List<GuiElementInfoRegion> infoRegions = new ArrayList<>();

    public GuiContainerGC(M menu)
    {
        this(menu, Minecraft.getInstance().player.getInventory(), Component.empty(), 176, 166);
    }

    protected GuiContainerGC(M menu, Inventory inventory, Component title, int width, int height)
    {
        super(menu, inventory, title, width, height);
    }

    @Override
    protected void init()
    {
        super.init();
        this.infoRegions.clear();
    }

    protected GuiElementInfoRegion addInfoRegion(int x, int y, int width, int height, List<String> lines)
    {
        var region = new GuiElementInfoRegion(this.leftPos + x, this.topPos + y, width, height, lines, this.width, this.height, this);
        this.infoRegions.add(region);
        return region;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        boolean showRegionTooltip = this.hoveredSlot == null || !this.hoveredSlot.hasItem();
        for (GuiElementInfoRegion region : this.infoRegions)
        {
            region.extract(graphics, this.font, mouseX, mouseY, showRegionTooltip);
        }
    }
}
