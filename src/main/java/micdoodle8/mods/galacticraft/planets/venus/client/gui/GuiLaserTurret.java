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
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementCheckbox;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.inventory.ContainerLaserTurret;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class GuiLaserTurret extends GuiContainerGC<ContainerLaserTurret> implements GuiElementCheckbox.ICheckBoxCallback
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/laser_turret.png");
    private static final int LABEL_COLOR = 0xFF4B4B4B;

    private final TileEntityLaserTurret turret;
    private GuiElementCheckbox blacklistMode;
    private GuiElementCheckbox targetMeteors;
    private Button toggle;
    private Button editList;
    private GuiElementInfoRegion energy;
    private int cannotEditTimer;

    public GuiLaserTurret(ContainerLaserTurret menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 219);
        this.turret = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
        {
            if (this.isOwner(this.minecraft.player))
            {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
            }
            else
            {
                this.onIntruderInteraction();
            }
        }).bounds(this.leftPos + 7, this.topPos + 100, 72, 20).build());

        this.blacklistMode = this.addRenderableWidget(new GuiElementCheckbox(0, this, this.leftPos + 7, this.topPos + 26,
            GCCoreUtil.translate("gui.message.blacklist_mode.name"), LABEL_COLOR));
        this.targetMeteors = this.addRenderableWidget(new GuiElementCheckbox(1, this, this.leftPos + 7, this.topPos + 40,
            GCCoreUtil.translate("gui.message.target_meteors.name"), LABEL_COLOR));
        this.editList = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.openEditor(new GuiLaserTurretEditList(this.turret)))
            .bounds(this.leftPos + 47, this.topPos + 55, 82, 20).build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.button.edit_priority.name"), button ->
            this.openEditor(new GuiLaserTurretEditPriority(this.turret)))
            .bounds(this.leftPos + 47, this.topPos + 78, 82, 20).build());
        this.energy = this.addInfoRegion(112, 106, 56, 9, List.of());
        this.addInfoRegion(81, 102, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.refreshControls();
    }

    private void openEditor(Screen screen)
    {
        if (this.isOwner(this.minecraft.player))
        {
            this.minecraft.gui.setScreen(screen);
        }
        else
        {
            this.onIntruderInteraction();
        }
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        if (this.cannotEditTimer > 0)
        {
            this.cannotEditTimer--;
        }
        this.refreshControls();
    }

    private void refreshControls()
    {
        this.toggle.active = this.turret.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.turret.getDisabled(0) ? "gui.button.enable.name" : "gui.button.disable.name"));
        this.blacklistMode.active = this.cannotEditTimer == 0;
        this.targetMeteors.active = this.cannotEditTimer == 0;
        this.blacklistMode.isSelected = this.turret.blacklistMode;
        this.targetMeteors.isSelected = this.turret.targetMeteors;
        this.editList.setMessage(Component.translatable(this.turret.blacklistMode ? "gui.button.edit_blacklist.name" : "gui.button.edit_whitelist.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 101, y + 106, 176F, 51F, 67, 9, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 81, y + 102, 176F, 33F, 18, 18, 256, 256);
        int width = Mth.clamp(this.turret.getScaledElecticalLevel(54), 0, 54);
        if (width > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 113, y + 107, 176F, 0F, width, 7, 256, 256);
        }
        if (this.turret.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 100, y + 107, 230F, 0F, 11, 8, 256, 256);
        }
        if (!this.isOwner(this.minecraft.player))
        {
            boolean alert = this.cannotEditTimer > 0 && this.cannotEditTimer % 30 < 15;
            int iconX = x + this.imageWidth / 2 + this.font.width(this.title) / 2 + 3;
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, iconX - (alert ? 1 : 0), y + (alert ? 4 : 5),
                alert ? 210F : 202F, 7F, alert ? 10 : 8, alert ? 12 : 10, 256, 256);
        }

        List<String> lines = new ArrayList<>();
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.turret.getEnergyStoredGC(), this.turret.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        String status = this.turret.getDisabled(0) ? EnumColor.ORANGE + GCCoreUtil.translate("gui.status.disabled.name")
            : this.turret.getEnergyStoredGC() < 1000 ? EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingpower.name")
            : this.turret.getGUIstatus();
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 7, LABEL_COLOR);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + status, this.imageWidth / 2, 18, LABEL_COLOR);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, LABEL_COLOR, false);
    }

    @Override
    public void onSelectionChanged(GuiElementCheckbox checkbox, boolean selected)
    {
        if (this.minecraft.level == null || !this.isOwner(this.minecraft.player))
        {
            return;
        }
        if (checkbox == this.blacklistMode)
        {
            this.turret.blacklistMode = selected;
        }
        else if (checkbox == this.targetMeteors)
        {
            this.turret.targetMeteors = selected;
        }
        this.cannotEditTimer = 40;
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleVenus(
            PacketSimpleVenus.EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, GCCoreUtil.getDimensionID(this.minecraft.level),
            new Object[]{checkbox.id, this.turret.getBlockPos(), selected ? 1 : 0}));
    }

    private boolean isOwner(Player player)
    {
        return player != null && player.getUUID().equals(this.turret.getOwnerUUID());
    }

    @Override
    public boolean canPlayerEdit(GuiElementCheckbox checkbox, Player player)
    {
        return this.isOwner(player) && this.cannotEditTimer == 0;
    }

    @Override
    public boolean getInitiallySelected(GuiElementCheckbox checkbox)
    {
        return checkbox == this.blacklistMode ? this.turret.blacklistMode : this.turret.targetMeteors;
    }

    @Override
    public void onIntruderInteraction()
    {
        this.cannotEditTimer = 50;
    }
}
