/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.gui;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiPositionedContainer;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerSchematicAstroMiner;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiSchematicAstroMiner extends GuiPositionedContainer<ContainerSchematicAstroMiner> implements ISchematicResultPage
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS,
        "textures/gui/schematic_astro_miner.png");
    private int pageIndex = ConfigManagerAsteroids.idSchematicRocketT3 + 1;

    public GuiSchematicAstroMiner(Inventory inventory, BlockPos pos)
    {
        this(new ContainerSchematicAstroMiner(inventory, pos), inventory, Component.translatable("schematic.astro_miner.name"));
    }

    public GuiSchematicAstroMiner(ContainerSchematicAstroMiner menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getWorkbenchPos(), 176, 221);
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
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 26F,
            this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        graphics.text(this.font, this.title, 7, 5, 0xFF404040, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 102, 0xFF404040, false);
    }

    @Override
    public void setPageIndex(int index)
    {
        this.pageIndex = index;
    }
}
