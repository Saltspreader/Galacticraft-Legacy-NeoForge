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
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerTerraformer;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiTerraformer extends GuiContainerGC<ContainerTerraformer>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/terraformer.png");
    private final TileEntityTerraformer terraformer;
    private Button trees;
    private Button grass;
    private CycleButton<Boolean> bubble;
    private GuiElementInfoRegion energyInfo;
    private GuiElementInfoRegion waterInfo;

    public GuiTerraformer(ContainerTerraformer menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 237);
        this.terraformer = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        this.trees = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.send(0))
            .bounds(x + 98, y + 85, 72, 20).build());
        this.grass = this.addRenderableWidget(Button.builder(Component.empty(), button -> this.send(1))
            .bounds(x + 98, y + 109, 72, 20).build());
        this.bubble = this.addRenderableWidget(CycleButton.onOffBuilder(this.terraformer.getBubbleVisible())
            .create(x + 85, y + 132, 85, 16, Component.translatable("gui.message.bubble_visible.name"),
                (button, selected) -> {
                    this.terraformer.setBubbleVisible(selected);
                    this.send(selected ? 3 : 2);
                }));
        this.energyInfo = this.addInfoRegion(44, 47, 52, 9, List.of());
        this.waterInfo = this.addInfoRegion(55, 17, 41, 28, List.of());
        this.addInfoRegion(24, 38, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(85, 132, 85, 16, List.of(GCCoreUtil.translate("gui.show_bubble.desc.0")));
        this.refreshControls();
    }

    private void send(int button)
    {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshControls();
    }

    private void refreshControls()
    {
        this.trees.active = this.grass.active = this.terraformer.disableCooldown <= 0;
        this.trees.setMessage(toggleLabel(this.terraformer.treesDisabled, "gui.message.trees.name"));
        this.grass.setMessage(toggleLabel(this.terraformer.grassDisabled, "gui.message.grass.name"));
        this.bubble.setValue(this.terraformer.getBubbleVisible());
    }

    private static Component toggleLabel(boolean disabled, String key)
    {
        return Component.translatable(disabled ? "gui.button.enable.name" : "gui.button.disable.name")
            .append(" ").append(Component.translatable(key));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int energy = Mth.clamp(this.terraformer.getScaledElecticalLevel(54), 0, 54);
        if (energy > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 45, y + 48, 176F, 26F, energy, 7, 256, 256);
        }
        int water = Mth.clamp(this.terraformer.getScaledWaterLevel(26), 0, 26);
        if (water > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 56, y + 44 - water, 176F, 26F - water, 39, water, 256, 256);
        }
        List<String> energyLines = new ArrayList<>();
        energyLines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.terraformer.getEnergyStoredGC(), this.terraformer.getMaxEnergyStoredGC(), energyLines);
        this.energyInfo.tooltipStrings = energyLines;
        this.waterInfo.tooltipStrings = List.of(GCCoreUtil.translate("gui.terraformer.desc.0") + ": "
            + this.terraformer.getScaledWaterLevel(100) + "%");
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 5, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, 144, color, false);
        int y = 24;
        for (var line : this.font.split(Component.literal(this.getStatus()), 67))
        {
            graphics.text(this.font, line, 105, y, color, false);
            y += 9;
        }
    }

    private String getStatus()
    {
        if (RedstoneUtil.isBlockReceivingRedstone(this.terraformer.getLevel(), this.terraformer.getBlockPos()))
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.status.off.name");
        }

        if (this.terraformer.getEnergyStoredGC() <= 0.0F)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_energy.name");
        }

        if (this.terraformer.grassDisabled && this.terraformer.treesDisabled)
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.disabled.name");
        }

        if (this.terraformer.waterTank.isEmpty())
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_water.name");
        }

        if (this.terraformer.getFirstBonemealStack().isEmpty())
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_bonemeal.name");
        }

        if (!this.terraformer.grassDisabled && this.terraformer.getFirstSeedStack().isEmpty())
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_seeds.name");
        }

        if (!this.terraformer.treesDisabled && this.terraformer.getFirstSaplingStack().isEmpty())
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_saplings.name");
        }

        if (this.terraformer.getBubbleSize() < this.terraformer.MAX_SIZE - 0.5)
        {
            return EnumColor.YELLOW + GCCoreUtil.translate("gui.message.bubble_exp.name");
        }

        if (!this.terraformer.treesDisabled && this.terraformer.grassBlocksListSize <= 0)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.trees.name") + ": " + GCCoreUtil.translate("gui.message.no_valid_blocks.name");
        } else if (!this.terraformer.grassDisabled && this.terraformer.terraformableBlocksListSize <= 0)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.grass.name") + ": " + GCCoreUtil.translate("gui.message.no_valid_blocks.name");
        }

        return EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.message.terraforming.name");
    }
}
