/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerParaChest;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class GuiParaChest extends GuiContainerGC<ContainerParaChest>
{
    private final Identifier texture;

    public GuiParaChest(ContainerParaChest menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, menu.numRows == 0 ? 145 : Math.min(147 + menu.numRows * 18, 255));
        this.texture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/chest_" + menu.numRows * 9 + ".png");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.leftPos, this.topPos, 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
        int fuel = Mth.clamp(this.menu.getFuel(), 0, 28);
        if (fuel > 0)
        {
            int gaugeBottom = (this.menu.numRows == 0 ? 46 : 48) + this.menu.numRows * 18;
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.leftPos + 17, this.topPos + gaugeBottom - fuel,
                176F, 28F - fuel, 34, fuel, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        graphics.text(this.font, this.title, 8, 6, 0xFF404040, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, (this.menu.numRows == 0 ? 53 : 55) + this.menu.numRows * 18,
            0xFF404040, false);
    }
}
