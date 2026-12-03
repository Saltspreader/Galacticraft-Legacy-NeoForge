/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientButton;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTextBox;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class GuiLaunchController extends GuiContainerGC<ContainerLaunchController> implements GuiElementTextBox.ITextBoxCallback
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/launch_controller.png");
    private final TileEntityLaunchController launchController;
    private GuiElementGradientButton enable;
    private GuiElementGradientButton hideDestination;
    private GuiElementGradientButton advanced;
    private GuiElementTextBox frequency;
    private GuiElementTextBox destinationFrequency;
    private GuiElementInfoRegion energyRegion;
    private int editWarningTicks;

    public GuiLaunchController(Inventory inventory, TileEntityLaunchController controller)
    {
        this(new ContainerLaunchController(0, inventory, controller), inventory, Component.translatable("tile.launch_controller.name"));
    }

    public GuiLaunchController(ContainerLaunchController menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 209);
        this.launchController = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        this.enable = this.addRenderableWidget(new GuiElementGradientButton(x + 122, y + 16, 48, 20,
                GCCoreUtil.translate("gui.button.enable.name"), () -> this.toggleSetting(0)));
        this.hideDestination = this.addRenderableWidget(new GuiElementGradientButton(x + 95, y + 38, 39, 20,
                GCCoreUtil.translate("gui.button.hide_dest.name"), () -> this.toggleSetting(2)));
        this.advanced = this.addRenderableWidget(new GuiElementGradientButton(x + 48, y + 62, 80, 20,
                GCCoreUtil.translate("gui.launch_controller.advanced") + "...", this::openAdvanced));
        this.frequency = new GuiElementTextBox(this, x + 66, y + 16, 48, 20, true, 6, false, Component.translatable("gui.message.frequency.name"));
        this.destinationFrequency = new GuiElementTextBox(this, x + 45, y + 38, 48, 20, true, 6, false, Component.translatable("gui.message.dest_frequency.name"));
        this.frequency.refreshValue();
        this.destinationFrequency.refreshValue();
        this.addRenderableWidget(this.frequency);
        this.addRenderableWidget(this.destinationFrequency);
        this.energyRegion = this.addInfoRegion(98, 113, 52, 9, List.of());
        this.addInfoRegion(151, 104, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
                GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(5, 20, 109, 13, GCCoreUtil.translateWithSplit("gui.launch_controller.desc.0"));
        this.addInfoRegion(5, 42, 87, 13, GCCoreUtil.translateWithSplit("gui.launch_controller.desc.1"));
        this.addInfoRegion(95, 38, 38, 20, GCCoreUtil.translateWithSplit("gui.launch_controller.desc.4"));
        this.refreshButtons();
    }

    private void toggleSetting(int setting)
    {
        if (this.isOwner(this.minecraft.player) && this.launchController.disableCooldown <= 0)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_UPDATE_DISABLEABLE_BUTTON,
                    GCCoreUtil.getDimensionID(this.launchController.getLevel()), new Object[]{this.launchController.getBlockPos(), setting}));
        }
    }

    private void openAdvanced()
    {
        if (this.isOwner(this.minecraft.player))
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_SWITCH_LAUNCH_CONTROLLER_GUI,
                    GCCoreUtil.getDimensionID(this.launchController.getLevel()), new Object[]{this.launchController.getBlockPos(), 0}));
        }
    }

    private void refreshButtons()
    {
        boolean owner = this.isOwner(this.minecraft.player);
        boolean canToggle = owner && this.launchController.disableCooldown <= 0;
        this.enable.active = canToggle;
        this.hideDestination.active = canToggle;
        this.advanced.active = owner;
        this.enable.setMessage(Component.translatable(this.launchController.getDisabled(0) ? "gui.button.enable.name" : "gui.button.disable.name"));
        this.hideDestination.setMessage(Component.translatable(this.launchController.getDisabled(2) ? "gui.button.hide_dest.name" : "gui.button.unhide_dest.name"));
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshButtons();
        if (this.editWarningTicks > 0)
        {
            this.editWarningTicks--;
        }
        if (!this.destinationFrequency.isFocused())
        {
            this.destinationFrequency.refreshValue();
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int energy = Math.min(this.launchController.getScaledElecticalLevel(54), 54);
        if (energy > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 99, y + 114, 176F, 0F, energy, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.launchController.getEnergyStoredGC(), this.launchController.getMaxEnergyStoredGC(), lines);
        this.energyRegion.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.launchController.getOwnerName() + "'s " + this.launchController.getName(),
                this.imageWidth / 2, 5, this.editWarningTicks > 0 && this.editWarningTicks % 30 < 15 ? 0xFFFF6464 : color);
        graphics.text(this.font, Component.translatable("container.inventory"), 8, 115, color, false);
        graphics.text(this.font, Component.translatable("gui.message.frequency.name").append(":"), 7, 22, color, false);
        graphics.text(this.font, Component.translatable("gui.message.dest_frequency.name").append(":"), 7, 44, color, false);
        graphics.centeredText(this.font, this.getStatus(), this.imageWidth / 2, 86, color);
    }

    private String getStatus()
    {
        if (!this.launchController.frequencyValid)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.invalid_freq.name");
        }

        if (this.launchController.getEnergyStoredGC() <= 0.0F)
        {
            return EnumColor.RED + GCCoreUtil.translate("gui.message.no_energy.name");
        }

        if (this.launchController.getDisabled(0))
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.disabled.name");
        }

        return EnumColor.BRIGHT_GREEN + GCCoreUtil.translate("gui.status.active.name");
    }

    private boolean isOwner(Player player)
    {
        return player != null && PlayerUtil.getName(player).equals(this.launchController.getOwnerName());
    }

    @Override
    public boolean canPlayerEdit(GuiElementTextBox textBox, Player player)
    {
        return this.isOwner(player);
    }

    @Override
    public void onTextChanged(GuiElementTextBox textBox, String newText)
    {
        if (!this.isOwner(this.minecraft.player))
        {
            return;
        }
        int value = textBox.getIntegerValue();
        int operation = textBox == this.frequency ? 0 : 2;
        if (textBox == this.frequency)
        {
            this.launchController.frequency = value;
        }
        else
        {
            this.launchController.destFrequency = value;
        }
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_ADVANCED_GUI,
                GCCoreUtil.getDimensionID(this.launchController.getLevel()), new Object[]{operation, this.launchController.getBlockPos(), value}));
    }

    @Override
    public String getInitialText(GuiElementTextBox textBox)
    {
        if (textBox == this.frequency)
        {
            return Integer.toString(this.launchController.frequency);
        }
        if (this.isOwner(this.minecraft.player) || this.launchController.getDisabled(2))
        {
            return Integer.toString(this.launchController.destFrequency);
        }
        StringBuilder mask = new StringBuilder(textBox.getMaxLength());
        for (int i = 0; i < textBox.getMaxLength(); i++)
        {
            mask.append((char) ThreadLocalRandom.current().nextInt(33, 126));
        }
        return mask.toString();
    }

    @Override
    public int getTextColor(GuiElementTextBox textBox)
    {
        if (textBox.equals(this.frequency))
        {
            return this.launchController.frequencyValid ? ColorUtil.to32BitColor(255, 20, 255, 20) : ColorUtil.to32BitColor(255, 255, 25, 25);
        } else if (textBox.equals(this.destinationFrequency))
        {
            return this.launchController.destFrequencyValid ? ColorUtil.to32BitColor(255, 20, 255, 20) : ColorUtil.to32BitColor(255, 255, 25, 25);
        }

        return 0;
    }

    @Override
    public void onIntruderInteraction(GuiElementTextBox textBox)
    {
        this.editWarningTicks = 50;
    }
}
