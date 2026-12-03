/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerSolarArrayController;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntitySolarArrayController;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiSolarArrayController extends GuiContainerGC<ContainerSolarArrayController>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/gui/solar_array_controller.png");
    private final TileEntitySolarArrayController panel;
    private GuiElementInfoRegion energyInfo;
    private GuiElementInfoRegion sunlightInfo;
    private Button toggle;

    public GuiSolarArrayController(ContainerSolarArrayController menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 209);
        this.panel = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.energyInfo = this.addInfoRegion(96, 24, 56, 9, List.of());
        this.sunlightInfo = this.addInfoRegion(47, 20, 18, 18, List.of());
        this.addInfoRegion(151, 90, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 52, this.topPos + 93, 72, 20).build());
        this.refreshToggle();
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshToggle();
    }

    private void refreshToggle()
    {
        this.toggle.active = this.panel.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.panel.getDisabled(0) ? "gui.button.enable.name" : "gui.button.disable.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.panel.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 83, y + 24, 176F, 0F, 11, 10, 256, 256);
        }
        if (this.panel.getActualArraySize() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 48, y + 21, 176F, 10F, 16, 16, 256, 256);
        }
        int energyWidth = Mth.clamp(this.panel.getScaledElecticalLevel(54), 0, 54);
        if (energyWidth > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 97, y + 25, 187F, 0F, energyWidth, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.panel.getEnergyStoredGC(), this.panel.getMaxEnergyStoredGC(), lines);
        this.energyInfo.tooltipStrings = lines;
        int connected = this.panel.getPossibleArraySize();
        float visible = connected == 0 ? 0F : Math.round(this.panel.getActualArraySize() * 1000F / connected) / 10F;
        this.sunlightInfo.tooltipStrings = List.of(this.panel.getActualArraySize() > 0
            ? GCCoreUtil.translate("gui.status.sun_visible.name") + ": " + visible + "%"
            : GCCoreUtil.translate("gui.status.blockedfully.name"));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        int center = this.imageWidth / 2;
        Component generation = this.panel.generateWatts > 0
            ? Component.literal(EnergyDisplayHelper.getEnergyDisplayS(this.panel.generateWatts) + "/t")
            : Component.translatable("gui.status.not_generating.name");
        float boost = Math.round((this.panel.getSolarBoost() - 1) * 1000) / 10F;
        graphics.centeredText(this.font, this.title, center, 7, color);
        graphics.centeredText(this.font, Component.translatable("gui.message.generating.name").append(": ").append(generation), center, 46, color);
        graphics.centeredText(this.font, Component.translatable("gui.message.status.name").append(": ").append(this.status()), center, 57, color);
        graphics.centeredText(this.font, Component.translatable("gui.message.environment.name").append(": " + boost + "%"), center, 68, color);
        graphics.centeredText(this.font, GCCoreUtil.translateWithFormat("gui.message.connected_solar_controller.name",
            this.panel.getPossibleArraySize()), center, 79, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }

    private Component status()
    {
        if (this.panel.getDisabled(0))
        {
            return Component.translatable("gui.status.disabled.name").withStyle(ChatFormatting.GOLD);
        }
        if (!this.panel.getLevel().isBrightOutside())
        {
            return Component.translatable("gui.status.blockedfully.name").withStyle(ChatFormatting.DARK_RED);
        }
        if (this.panel.getLevel().isRaining() || this.panel.getLevel().isThundering())
        {
            return Component.translatable("gui.status.raining.name").withStyle(ChatFormatting.DARK_RED);
        }
        if (this.panel.getActualArraySize() == 0 || this.panel.getActualArraySize() < this.panel.getPossibleArraySize())
        {
            return Component.translatable(this.panel.getActualArraySize() == 0 ? "gui.status.blockedfully.name"
                : "gui.status.blockedpartial.name").withStyle(ChatFormatting.DARK_RED);
        }
        return this.panel.generateWatts > 0
            ? Component.translatable("gui.status.collectingenergy.name").withStyle(ChatFormatting.DARK_GREEN)
            : Component.translatable("gui.status.unknown.name").withStyle(ChatFormatting.GOLD);
    }
}
