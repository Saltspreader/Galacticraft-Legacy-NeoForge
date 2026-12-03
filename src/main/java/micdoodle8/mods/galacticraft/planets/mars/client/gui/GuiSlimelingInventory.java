/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSlimeling;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiSlimelingInventory extends GuiContainerGC<ContainerSlimeling>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/slimeling_panel2.png");

    private final EntitySlimeling slimeling;

    public GuiSlimelingInventory(ContainerSlimeling menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 210);
        this.slimeling = menu.getSlimeling();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
            this.onClose();
            this.minecraft.gui.setScreen(new GuiSlimeling(this.slimeling));
        }).bounds(this.leftPos + 151, this.topPos + 108, 18, 18).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        GuiSlimeling.extractPreview(graphics, this.font, this.slimeling, TEXTURE, x, y, mouseX, mouseY);
        this.extractSlot(graphics, x + 8, y + 8);
        this.extractSlot(graphics, x + 8, y + 29);
        if (this.menu.hasBag())
        {
            for (int row = 0; row < 3; row++)
            {
                for (int column = 0; column < 9; column++)
                {
                    this.extractSlot(graphics, x + 7 + column * 18, y + 53 + row * 18);
                }
            }
        }
    }

    private void extractSlot(GuiGraphicsExtractor graphics, int x, int y)
    {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 176F, 9F, 18, 18, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
    }
}
