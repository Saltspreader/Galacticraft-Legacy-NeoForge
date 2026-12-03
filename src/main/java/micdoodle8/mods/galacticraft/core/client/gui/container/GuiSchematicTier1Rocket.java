/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematicTier1Rocket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiSchematicTier1Rocket extends GuiPositionedContainer<ContainerSchematicTier1Rocket> implements ISchematicResultPage
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/rocketbench.png");
    private int pageIndex = micdoodle8.mods.galacticraft.core.util.ConfigManagerCore.idSchematicRocketT1;

    public GuiSchematicTier1Rocket(Inventory inventory, BlockPos pos)
    {
        this(new ContainerSchematicTier1Rocket(inventory, pos), inventory, Component.translatable("schematic.rocket_t1.name"));
    }

    public GuiSchematicTier1Rocket(ContainerSchematicTier1Rocket menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getWorkbenchPos(), 176, 221);
    }

    @Override
    protected void init()
    {
        super.init();
        Button back = Button.builder(Component.translatable("gui.button.back.name"), button ->
            SchematicRegistry.flipToLastPage(this, this.pageIndex)).bounds(this.leftPos - 42, this.topPos, 40, 20).build();
        back.active = false;
        this.addRenderableWidget(back);
        this.addRenderableWidget(Button.builder(Component.translatable("gui.button.next.name"), button ->
            SchematicRegistry.flipToNextPage(this, this.pageIndex)).bounds(this.leftPos - 42, this.topPos + 25, 40, 20).build());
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
