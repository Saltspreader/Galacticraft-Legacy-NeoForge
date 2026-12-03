/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementSpinner;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class GuiLaserTurretEditPriority extends Screen implements GuiElementSpinner.ISpinnerCallback
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/laser_turret_edit.png");
    private static final int PANEL_WIDTH = 222;
    private static final int PANEL_HEIGHT = 95;
    private static final int LABEL_COLOR = 0xFF4B4B4B;
    private static final List<String> LABELS = List.of("gui.message.priority_closest.name",
        "gui.message.priority_health_low.name", "gui.message.priority_health_high.name");

    private final TileEntityLaserTurret laserTurret;
    private List<GuiElementSpinner> priorities = List.of();

    public GuiLaserTurretEditPriority(TileEntityLaserTurret turret)
    {
        super(Component.translatable("gui.button.edit_priority.name"));
        this.laserTurret = turret;
    }

    @Override
    protected void init()
    {
        var controls = new ArrayList<GuiElementSpinner>(LABELS.size());
        int x = this.width / 2 - 95;
        int y = (this.height - PANEL_HEIGHT) / 2 + 21;
        for (int id = 0; id < LABELS.size(); id++)
        {
            var spinner = new GuiElementSpinner(id, this, x, y + id * 22, 0xFFDCDCDC);
            spinner.setMessage(Component.translatable(LABELS.get(id)));
            controls.add(this.addRenderableWidget(spinner));
        }
        this.priorities = List.copyOf(controls);
    }

    @Override
    public void onClose()
    {
        if (this.minecraft.level != null && this.minecraft.level == this.laserTurret.getLevel())
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_OPEN_LASER_TURRET_GUI,
                GCCoreUtil.getDimensionID(this.minecraft.level), new Object[]{this.laserTurret.getBlockPos()}));
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, PANEL_WIDTH, 85, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + 85, 0F, 134F, PANEL_WIDTH, 10, 256, 256);
        graphics.text(this.font, Component.translatable("gui.message.priority_low.name"), x + 6, y + 8, LABEL_COLOR, false);
        for (GuiElementSpinner spinner : this.priorities)
        {
            graphics.text(this.font, spinner.getMessage(), spinner.getX() + 35,
                spinner.getY() + 10 - this.font.lineHeight / 2, LABEL_COLOR, false);
        }
    }

    @Override
    public void onIntruderInteraction()
    {
    }

    @Override
    public void onSelectionChanged(GuiElementSpinner spinner, int newValue)
    {
        int previous = this.getInitialValue(spinner);
        int selected = Math.max(0, newValue);
        spinner.value = selected;
        if (selected == previous || this.minecraft.level == null)
        {
            return;
        }

        for (GuiElementSpinner other : this.priorities)
        {
            if (other != spinner && other.getValue() == selected)
            {
                other.value = previous;
            }
        }

        this.laserTurret.priorityClosest = this.priorities.get(0).getValue();
        this.laserTurret.priorityLowestHealth = this.priorities.get(1).getValue();
        this.laserTurret.priorityHighestHealth = this.priorities.get(2).getValue();
        int dimension = GCCoreUtil.getDimensionID(this.minecraft.level);
        for (GuiElementSpinner priority : this.priorities)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleVenus(
                PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, dimension,
                new Object[]{priority.id + 3, this.laserTurret.getBlockPos(), priority.getValue()}));
        }
    }

    @Override
    public boolean canPlayerEdit(GuiElementSpinner spinner, Player player)
    {
        return player != null && player.getUUID().equals(this.laserTurret.getOwnerUUID());
    }

    @Override
    public int getInitialValue(GuiElementSpinner spinner)
    {
        return switch (spinner.id)
        {
            case 0 -> this.laserTurret.priorityClosest;
            case 1 -> this.laserTurret.priorityLowestHealth;
            case 2 -> this.laserTurret.priorityHighestHealth;
            default -> 0;
        };
    }
}
