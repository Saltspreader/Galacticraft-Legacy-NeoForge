/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCoalGenerator;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCoalGenerator;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class GuiCoalGenerator extends GuiContainerGC<ContainerCoalGenerator>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/coal_generator.png");

    public GuiCoalGenerator(ContainerCoalGenerator menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        float heat = this.menu.getHeat();
        int minimum = TileEntityCoalGenerator.MIN_GENERATE_GJ_PER_TICK;
        boolean generating = heat >= minimum;
        Component status = Component.translatable(generating ? "gui.status.generating.name" : "gui.status.not_generating.name");
        Component output = generating
            ? Component.literal(EnergyDisplayHelper.getEnergyDisplayS(heat - minimum) + "/t")
            : Component.translatable("gui.status.hull_heat.name").append(": " + (int) (heat * 100 / minimum) + "%");

        graphics.text(this.font, this.title, 55, 6, color, false);
        graphics.centeredText(this.font, status, 122, 33, color);
        graphics.centeredText(this.font, output, 122, 45, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
