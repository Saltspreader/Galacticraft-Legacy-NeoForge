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
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerGeothermal;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityGeothermalGenerator;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiGeothermal extends GuiContainerGC<ContainerGeothermal>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/gui/geothermal.png");
    private final TileEntityGeothermalGenerator generator;
    private GuiElementInfoRegion energyInfo;
    private Button toggle;

    public GuiGeothermal(ContainerGeothermal menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 201);
        this.generator = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.energyInfo = this.addInfoRegion(96, 24, 56, 9, List.of());
        this.addInfoRegion(151, 82, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 52, this.topPos + 81, 72, 20).build());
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
        this.toggle.active = this.generator.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.generator.getDisabled(0) ? "gui.button.enable.name" : "gui.button.disable.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.generator.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 83, y + 24, 176F, 0F, 11, 10, 256, 256);
        }
        if (this.generator.hasValidSpout())
        {
            int vapor = Mth.clamp(16 * this.generator.generateWatts / (TileEntityGeothermalGenerator.MAX_GENERATE_GJ_PER_TICK - 1), 0, 16);
            int frame = (int) (this.generator.ticks / 3 % 7);
            if (vapor > 0)
            {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 33, y + 37 - vapor,
                    176F, 26F + frame * 16 - vapor, 46, vapor, 256, 256);
            }
        }
        int energyWidth = Mth.clamp(this.generator.getScaledElecticalLevel(54), 0, 54);
        if (energyWidth > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 97, y + 25, 187F, 0F, energyWidth, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.generator.getEnergyStoredGC(), this.generator.getMaxEnergyStoredGC(), lines);
        this.energyInfo.tooltipStrings = lines;

    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        int center = this.imageWidth / 2;
        Component generation = this.generator.generateWatts > 0
            ? Component.literal(EnergyDisplayHelper.getEnergyDisplayS(this.generator.generateWatts) + "/t")
            : Component.translatable("gui.status.not_generating.name");
        graphics.centeredText(this.font, this.title, center, 7, color);
        graphics.centeredText(this.font, Component.translatable("gui.message.generating.name").append(": ").append(generation), center, 46, color);
        graphics.centeredText(this.font, Component.translatable("gui.message.status.name").append(": ").append(this.status()), center, 57, color);
        if (!this.generator.getDisabled(0) && this.generator.generateWatts == 0 && !this.generator.hasValidSpout())
        {
            graphics.centeredText(this.font, Component.translatable("gui.status.invalid_spout_2.name").withStyle(ChatFormatting.RED), center, 68, color);
        }
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }

    private Component status()
    {
        if (this.generator.getDisabled(0))
        {
            return Component.translatable("gui.status.disabled.name").withStyle(ChatFormatting.GOLD);
        }
        if (this.generator.generateWatts > 0)
        {
            return Component.translatable("gui.status.collectingenergy.name").withStyle(ChatFormatting.DARK_GREEN);
        }
        return this.generator.hasValidSpout()
            ? Component.translatable("gui.status.unknown.name").withStyle(ChatFormatting.GOLD)
            : Component.translatable("gui.status.invalid_spout_1.name").withStyle(ChatFormatting.RED);
    }
}
