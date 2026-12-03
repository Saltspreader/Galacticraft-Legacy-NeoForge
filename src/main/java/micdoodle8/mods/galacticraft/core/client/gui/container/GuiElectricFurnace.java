/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.inventory.ContainerElectricFurnace;
import micdoodle8.mods.galacticraft.core.tile.TileEntityElectricFurnace;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public final class GuiElectricFurnace extends GuiContainerGC<ContainerElectricFurnace>
{
    private static final Identifier ELECTRIC = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/electric_furnace.png");
    private static final Identifier ARC = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/electric_arc_furnace.png");
    private final TileEntityElectricFurnace machine;
    private final Identifier texture;
    private GuiElementInfoRegion energyInfo;

    public GuiElectricFurnace(ContainerElectricFurnace menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 166);
        this.machine = menu.getTile();
        this.texture = this.machine.getTierGC() == 2 ? ARC : ELECTRIC;
    }

    @Override
    protected void init()
    {
        super.init();
        this.energyInfo = this.addInfoRegion(39, 52, 56, 9, List.of());
        this.addInfoRegion(7, 48, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int duration = Math.max(1, this.machine.processTimeRequired);
        int progress = 23 - Mth.clamp(this.machine.processTicks, 0, duration) * 23 / duration;
        if (this.machine.processTicks > 0 && progress > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 78, y + 24, 176F, 0F, progress, 15, 256, 256);
        }
        int energyWidth = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
        if (energyWidth > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 40, y + 53, 176F, 15F, energyWidth, 7, 256, 256);
        }
        if (this.machine.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 26, y + 52, 176F, 22F, 11, 10, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), lines);
        this.energyInfo.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        String state = this.machine.processTicks > 0
            ? EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.running.name")
            : EnumColor.ORANGE + GCCoreUtil.translate("gui.status.idle.name");
        graphics.text(this.font, this.title, 45, 6, color, false);
        graphics.text(this.font, Component.translatable("gui.message.status.name").append(":"), 97, 52, color, false);
        graphics.text(this.font, this.machine.getGUIstatus(null, state, true), 107, 62, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
