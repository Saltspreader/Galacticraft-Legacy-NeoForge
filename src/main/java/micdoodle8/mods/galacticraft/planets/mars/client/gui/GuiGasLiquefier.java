/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerGasLiquefier;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityGasLiquefier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

public final class GuiGasLiquefier extends GuiContainerGC<ContainerGasLiquefier>
{
    private static final Identifier PANEL = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/gas_liquefier_m.png");
    private static final Identifier GASES = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/gases_methane_oxygen_nitrogen.png");
    private final TileEntityGasLiquefier tileEntity;
    private Button toggle;
    private GuiElementInfoRegion input;
    private GuiElementInfoRegion output;
    private GuiElementInfoRegion energy;

    public GuiGasLiquefier(ContainerGasLiquefier menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 168);
        this.tileEntity = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 39, this.topPos + 28, 76, 20).build());
        this.input = this.addInfoRegion(7, 28, 16, 38, List.of());
        this.output = this.addInfoRegion(132, 28, 16, 38, List.of());
        this.energy = this.addInfoRegion(42, 16, 56, 9, List.of());
        this.addInfoRegion(33, 49, 18, 18,
            List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"), GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(131, 6, 18, 18, List.of(GCCoreUtil.translate("gui.fuel_output.desc.0"),
            GCCoreUtil.translate("gui.fuel_output.desc.1"), GCCoreUtil.translate("gui.liquid_output.desc.2")));
        List<String> inputLines = new ArrayList<>(GCCoreUtil.translateWithSplit("gui.gas_input.desc.0"));
        inputLines.addAll(GCCoreUtil.translateWithSplit("gui.gas_input.desc.1"));
        this.addInfoRegion(6, 6, 18, 18, inputLines);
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
        this.toggle.active = this.tileEntity.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.tileEntity.processTicks <= -10
            ? "gui.button.liquefy.name" : "gui.button.liquefy_stop.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int inputType = this.tileEntity.gasTankType;
        if (inputType >= 0)
        {
            this.gauge(graphics, GASES, 7, 66, 1 + Math.min(inputType, 2) * 17, this.tileEntity.getScaledGasLevel(38));
        }
        int outputType = this.tileEntity.fluidTankType;
        if (outputType >= 0)
        {
            this.gauge(graphics, outputType == 0 ? PANEL : GASES, 132, 66,
                outputType == 0 ? 192 : (outputType + 2) * 17 + 1, this.tileEntity.getScaledFuelLevel(38));
        }
        if (this.tileEntity.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, x + 28, y + 16, 208F, 0F, 11, 10, 256, 256);
        }
        int stored = Mth.clamp(this.tileEntity.getScaledElecticalLevel(54), 0, 54);
        if (stored > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, x + 42, y + 17, 176F, 38F, stored, 7, 256, 256);
        }
        this.input.tooltipStrings = tankTooltip("gui.gas_tank_compressed.desc.0", this.tileEntity.gasTank);
        this.output.tooltipStrings = tankTooltip("gui.liquid_tank.desc.0", this.tileEntity.liquidTank);
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.tileEntity.getEnergyStoredGC(), this.tileEntity.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

    private void gauge(GuiGraphicsExtractor graphics, Identifier texture, int x, int bottom, int u, int level)
    {
        int amount = Mth.clamp(level, 0, 38);
        if (amount > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos + x, this.topPos + bottom - amount,
                (float) u, 38F - amount, 16, amount, 256, 256);
        }
    }

    private static List<String> tankTooltip(String key, FluidTank tank)
    {
        var fluid = tank.getFluid();
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate(key));
        if (!fluid.isEmpty())
        {
            lines.add("(" + fluid.getHoverName().getString() + ")");
        }
        lines.add(EnumColor.YELLOW + " " + tank.getFluidAmount() + " / " + tank.getCapacity());
        return lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.title, 40, 5, color, false);
        graphics.text(this.font, Component.translatable("gui.message.status.name").append(":"), 56, 50, color, false);
        graphics.text(this.font, this.getStatus(), 62, 60, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 75, color, false);
    }

    private String getStatus()
    {
        if (RedstoneUtil.isBlockReceivingRedstone(this.tileEntity.getLevel(), this.tileEntity.getBlockPos()))
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.status.off.name");
        } else if (!this.tileEntity.hasEnoughEnergyToRun)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.low_energy.name");
        } else if ((this.tileEntity.processTicks > -10 || this.tileEntity.canProcess()))
        {
            return EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.liquefying.name");
        } else if (this.tileEntity.gasTank.isEmpty() || this.tileEntity.gasTank.getFluidAmount() <= 0)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.status.nogas.name");
        } else if (this.tileEntity.gasTank.getFluidAmount() > 0 && this.tileEntity.disabled)
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.ready.name");
        } else if (this.tileEntity.liquidTank.getFluidAmount() == this.tileEntity.liquidTank.getCapacity())
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.status.tanksfull.name");
        } else
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.status.unknown.name");
        }

    }
}
