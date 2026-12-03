/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.inventory.ContainerIngotCompressor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityIngotCompressor;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public final class GuiIngotCompressor extends GuiContainerGC<ContainerIngotCompressor>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/ingot_compressor.png");
    private GuiElementInfoRegion progress;

    public GuiIngotCompressor(ContainerIngotCompressor menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 192);
    }

    @Override
    protected void init()
    {
        super.init();
        this.progress = this.addInfoRegion(77, 30, 52, 25, List.of());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);

        int duration = TileEntityIngotCompressor.PROCESS_TIME_REQUIRED;
        int ticks = this.menu.getProcessTicks();
        int progressWidth = ticks * 54 / duration;
        if (progressWidth > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 77, y + 36, 176F, 13F, progressWidth, 17, 256, 256);
        }
        this.progress.tooltipStrings = List.of(GCCoreUtil.translate("gui.electric_compressor.desc.0") + ": " + ticks * 100 / duration + "%");

        int flameHeight = this.menu.getFlameHeight();
        if (flameHeight > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 81, y + 41 - flameHeight,
                176F, 44F - flameHeight, 14, flameHeight, 256, 256);
        }
        if (ticks > duration / 2)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 101, y + 28, 176F, 0F, 15, 13, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        Component fuel = Component.translatable("gui.message.fuel.name").append(":");
        String state = this.menu.getProcessTicks() > 0
            ? EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.compressing.name")
            : EnumColor.ORANGE + GCCoreUtil.translate("gui.status.idle.name");
        graphics.text(this.font, this.title, 10, 6, color, false);
        graphics.text(this.font, fuel, 50 - this.font.width(fuel), 79, color, false);
        graphics.centeredText(this.font, Component.translatable("gui.message.status.name").append(":"), 120, 70, color);
        graphics.text(this.font, state, 120 - this.font.width(state) / 2, 80, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
