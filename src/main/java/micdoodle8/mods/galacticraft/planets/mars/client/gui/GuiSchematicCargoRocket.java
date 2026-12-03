/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiPositionedContainer;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerSchematicCargoRocket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiSchematicCargoRocket extends GuiPositionedContainer<ContainerSchematicCargoRocket> implements ISchematicResultPage
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS,
        "textures/gui/schematic_rocket_cargo.png");
    private int pageIndex = ConfigManagerMars.idSchematicCargoRocket;

    public GuiSchematicCargoRocket(Inventory inventory, BlockPos pos)
    {
        this(new ContainerSchematicCargoRocket(inventory, pos), inventory, Component.translatable("schematic.cargo_rocket.name"));
    }

    public GuiSchematicCargoRocket(ContainerSchematicCargoRocket menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getWorkbenchPos(), 176, 220);
    }

    @Override
    protected void init()
    {
        super.init();
        this.addPageButtons(this.pageIndex, true, true);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        graphics.text(this.font, this.title, 7, 7, 0xFF404040, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 127, 0xFF404040, false);
    }

    @Override
    public void setPageIndex(int index)
    {
        this.pageIndex = index;
    }
}
