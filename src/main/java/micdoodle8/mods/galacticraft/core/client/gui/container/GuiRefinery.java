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
import micdoodle8.mods.galacticraft.core.inventory.ContainerRefinery;
import micdoodle8.mods.galacticraft.core.tile.TileEntityRefinery;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

public final class GuiRefinery extends GuiContainerGC<ContainerRefinery>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/refinery.png");
    private final TileEntityRefinery machine;
    private Button toggle;
    private GuiElementInfoRegion oil;
    private GuiElementInfoRegion fuel;
    private GuiElementInfoRegion energy;

    public GuiRefinery(ContainerRefinery menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 168);
        this.machine = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 49, this.topPos + 28, 76, 20).build());
        this.oil = this.addInfoRegion(7, 28, 16, 38, List.of());
        this.fuel = this.addInfoRegion(153, 28, 16, 38, List.of());
        this.energy = this.addInfoRegion(62, 16, 56, 9, List.of());
        this.addInfoRegion(37, 50, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(152, 6, 18, 18, List.of(GCCoreUtil.translate("gui.fuel_output.desc.0"),
            GCCoreUtil.translate("gui.fuel_output.desc.1"), GCCoreUtil.translate("gui.fuel_output.desc.2")));
        this.refreshControls();
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshControls();
    }

    private void refreshControls()
    {
        this.toggle.active = this.machine.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.machine.processTicks == 0
            ? "gui.button.refine.name" : "gui.button.stoprefine.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        this.drawTank(graphics, 7, 176, this.machine.getScaledOilLevel(38));
        this.drawTank(graphics, 153, 192, this.machine.getScaledFuelLevel(38));
        if (this.machine.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 49, y + 16, 208F, 0F, 11, 10, 256, 256);
        }
        int level = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
        if (level > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 63, y + 17, 176F, 38F, level, 7, 256, 256);
        }
        this.oil.tooltipStrings = List.of(GCCoreUtil.translate("gui.oil_tank.desc.0"), GCCoreUtil.translate("gui.oil_tank.desc.1"),
            tankAmount("gui.message.oil.name", this.machine.oilTank));
        this.fuel.tooltipStrings = List.of(GCCoreUtil.translate("gui.fuel_tank.desc.4"), tankAmount("gui.message.fuel.name", this.machine.fuelTank));
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

    private void drawTank(GuiGraphicsExtractor graphics, int x, int u, int level)
    {
        int height = Mth.clamp(level, 0, 38);
        if (height > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + x, this.topPos + 66 - height,
                (float) u, 38F - height, 16, height, 256, 256);
        }
    }

    private static String tankAmount(String key, FluidTank tank)
    {
        return EnumColor.YELLOW + GCCoreUtil.translate(key) + ": " + tank.getFluidAmount() + " / " + tank.getCapacity();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        String missingInput = this.machine.oilTank.isEmpty() ? EnumColor.RED + GCCoreUtil.translate("gui.status.nooil.name") : null;
        String active = this.machine.canProcess() ? EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.refining.name") : null;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 5, color);
        graphics.text(this.font, Component.translatable("gui.message.status.name").append(":"), 60, 50, color, false);
        graphics.text(this.font, this.machine.getGUIstatus(missingInput, active, false), 60, 61, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 75, color, false);
    }
}
