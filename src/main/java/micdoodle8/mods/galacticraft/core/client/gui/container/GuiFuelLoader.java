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
import micdoodle8.mods.galacticraft.core.inventory.ContainerFuelLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFuelLoader;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiFuelLoader extends GuiContainerGC<ContainerFuelLoader>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/fuel_loader.png");
    private final TileEntityFuelLoader machine;
    private Button toggle;
    private GuiElementInfoRegion energy;

    public GuiFuelLoader(ContainerFuelLoader menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 180);
        this.machine = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 90, this.topPos + 41, 76, 20).build());
        this.addInfoRegion(7, 33, 16, 38, List.of(GCCoreUtil.translate("gui.fuel_tank.desc.2"),
            GCCoreUtil.translate("gui.fuel_tank.desc.3")));
        this.addInfoRegion(50, 54, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.energy = this.addInfoRegion(112, 65, 56, 9, List.of());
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
        this.toggle.active = this.machine.disableCooldown == 0 && !this.machine.fuelTank.isEmpty();
        this.toggle.setMessage(Component.translatable(this.machine.getDisabled(0)
            ? "gui.button.loadfuel.name" : "gui.button.stoploading.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + 5, 0F, 0F, this.imageWidth, 181, 256, 256);
        int fuel = Mth.clamp(this.machine.getScaledFuelLevel(38), 0, 38);
        if (fuel > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 7, y + 71 - fuel, 176F, 38F - fuel, 16, fuel, 256, 256);
        }
        if (this.machine.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 99, y + 65, 192F, 7F, 11, 10, 256, 256);
        }
        int stored = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
        if (stored > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 113, y + 66, 192F, 0F, stored, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 10, color);
        String status = this.machine.fuelTank.isEmpty()
            ? EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.nofuel.name") : this.machine.getGUIstatus();
        graphics.text(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + status, 28, 22, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 75, color, false);
    }
}
