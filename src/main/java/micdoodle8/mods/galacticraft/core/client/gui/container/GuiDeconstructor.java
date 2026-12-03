/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.inventory.ContainerDeconstructor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDeconstructor;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiDeconstructor extends GuiContainerGC<ContainerDeconstructor>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/deconstructor.png");
    private final TileEntityDeconstructor machine;
    private GuiElementInfoRegion energy;
    private GuiElementInfoRegion progress;

    public GuiDeconstructor(ContainerDeconstructor menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 199);
        this.machine = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.energy = this.addInfoRegion(17, 95, 56, 9, List.of());
        this.progress = this.addInfoRegion(53, 28, 52, 25, List.of());
        this.addInfoRegion(54, 74, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);

        int duration = Math.max(1, this.machine.processTimeRequired);
        int ticks = Mth.clamp(this.machine.processTicks, 0, duration);
        int progressWidth = ticks * 54 / duration;
        if (progressWidth > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 53, y + 36, 176F, 13F,
                progressWidth, 17, 256, 256);
        }
        this.progress.tooltipStrings = List.of(GCCoreUtil.translate("gui.electric_compressor.desc.0") + ": " + ticks * 100 / duration + "%");

        if (ticks > duration / 2)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 77, y + 28, 176F, 0F, 15, 13, 256, 256);
        }

        if (this.machine.getEnergyStoredGC() > 0)
        {
            int energyWidth = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
            if (energyWidth > 0)
            {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 18, y + 96, 176F, 30F, energyWidth, 7, 256, 256);
            }
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 4, y + 95, 176F, 37F, 11, 10, 256, 256);
        }
        List<String> energyLines = new ArrayList<>();
        energyLines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), energyLines);
        this.energy.tooltipStrings = energyLines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        String state = this.machine.processTicks > 0
            ? EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.running.name")
            : EnumColor.ORANGE + GCCoreUtil.translate("gui.status.idle.name");
        String status = GCCoreUtil.translate("gui.message.status.name") + ": " + state;
        graphics.text(this.font, this.title, 10, 6, color, false);
        graphics.text(this.font, status, 120 - this.font.width(status) / 2, 75, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 93, color, false);
    }
}
