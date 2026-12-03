/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.gui;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiCargoLoader;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerAstroMinerDock;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiAstroMinerDock extends GuiContainerGC<ContainerAstroMinerDock>
{
    private static final Identifier DOCK_TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS,
        "textures/gui/gui_astro_miner_dock.png");
    private Button recall;
    private GuiElementInfoRegion energy;

    public GuiAstroMinerDock(ContainerAstroMinerDock menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 256, 221);
    }

    @Override
    protected void init()
    {
        super.init();
        this.recall = this.addRenderableWidget(Button.builder(Component.translatable("gui.button.recall.name"),
            button -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 173, this.topPos + 195, 76, 20).build());
        this.recall.active = this.menu.canRecall();
        this.energy = this.addInfoRegion(233, 29, 10, 68, List.of());
        this.addInfoRegion(230, 108, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.recall.active = this.menu.canRecall();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, DOCK_TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int stored = this.menu.getEnergy();
        int capacity = this.menu.getCapacity();
        if (stored > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, GuiCargoLoader.loaderTexture, x + 233, y + 17, 176F, 0F, 11, 10, 256, 256);
        }
        int height = capacity <= 0 ? 0 : Mth.clamp((int) (66L * stored / capacity), 0, 66);
        if (height > 0)
        {
            graphics.fill(x + 234, y + 95 - height, x + 242, y + 95, 0xFFC1AA24);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(stored, capacity, lines);
        this.energy.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        graphics.text(this.font, this.title, 7, 6, 0xFF404040, false);
        graphics.text(this.font, this.playerInventoryTitle, 7, this.imageHeight - 92, 0xFF404040, false);

        int state = this.menu.getMinerStatus();
        String key = switch (state)
        {
            case -2 -> "out_of_range";
            case EntityAstroMiner.AISTATE_OFFLINE -> "offline";
            case EntityAstroMiner.AISTATE_STUCK -> "stuck";
            case EntityAstroMiner.AISTATE_ATBASE -> "docked";
            case EntityAstroMiner.AISTATE_TRAVELLING -> "travelling";
            case EntityAstroMiner.AISTATE_MINING -> "mining";
            case EntityAstroMiner.AISTATE_RETURNING -> "returning";
            case EntityAstroMiner.AISTATE_DOCKING -> "docking";
            default -> "";
        };
        if (!key.isEmpty())
        {
            int color = switch (state)
            {
                case -2, EntityAstroMiner.AISTATE_OFFLINE -> 0xFFFFAA00;
                case EntityAstroMiner.AISTATE_STUCK -> 0xFFFF5555;
                default -> 0xFF55FF55;
            };
            graphics.text(this.font, Component.translatable("gui.miner." + key), 177, 141, color, false);
        }
        if (state == EntityAstroMiner.AISTATE_STUCK || state == EntityAstroMiner.AISTATE_RETURNING || this.menu.canRecall())
        {
            int color = 0xFF26B51F;
            graphics.text(this.font, "Δx: " + delta(this.menu.getOffsetX()), 186, 152, color, false);
            graphics.text(this.font, "Δy: " + delta(this.menu.getOffsetY()), 186, 162, color, false);
            graphics.text(this.font, "Δz: " + delta(this.menu.getOffsetZ()), 186, 172, color, false);
            graphics.text(this.font, GCCoreUtil.translate("gui.miner.mined") + ": " + this.menu.getMinedCount(), 177, 183, color, false);
        }
    }

    private static String delta(int value)
    {
        return value > 0 ? "+" + value : Integer.toString(value);
    }
}
