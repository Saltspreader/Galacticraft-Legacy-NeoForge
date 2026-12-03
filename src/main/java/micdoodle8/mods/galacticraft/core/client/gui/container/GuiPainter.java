/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerPainter;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class GuiPainter extends GuiContainerGC<ContainerPainter>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/painter.png");

    public GuiPainter(ContainerPainter menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 186);
    }

    @Override
    protected void init()
    {
        super.init();
        this.addPaintButton(0, "gui.button.paintapply.name", 92, 45);
        this.addPaintButton(1, "gui.button.paintmix.name", 8, 45);
        this.addPaintButton(2, "gui.button.paintreset.name", 8, 67);
    }

    private void addPaintButton(int id, String key, int x, int y)
    {
        this.addRenderableWidget(Button.builder(Component.translatable(key), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id))
            .bounds(this.leftPos + x, this.topPos + y, 76, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int x = this.leftPos + 79;
        int y = this.topPos + 24;
        graphics.fill(x, y, x + 18, y + 18, 0xFF000000 | this.menu.getPaintColor());
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.title, 39, 6, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
