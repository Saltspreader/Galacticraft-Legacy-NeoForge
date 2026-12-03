/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.gui;

import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientButton;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTextBox;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.inventory.ContainerShortRangeTelepad;
import micdoodle8.mods.galacticraft.planets.asteroids.network.PacketSimpleAsteroids;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

public class GuiShortRangeTelepad extends GuiContainerGC<ContainerShortRangeTelepad> implements GuiElementTextBox.ITextBoxCallback
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/short_range_telepad.png");
    private static final Component ENABLE = Component.translatable("gui.button.enable.name");
    private static final Component DISABLE = Component.translatable("gui.button.disable.name");
    private final TileEntityShortRangeTelepad telepad;
    private GuiElementGradientButton toggle;
    private GuiElementTextBox address;
    private GuiElementTextBox targetAddress;
    private GuiElementInfoRegion energyRegion;
    private int editWarningTicks;

    public GuiShortRangeTelepad(Inventory inventory, TileEntityShortRangeTelepad telepad)
    {
        this(new ContainerShortRangeTelepad(0, inventory, telepad), inventory, Component.translatable("container.short_range_telepad.name"));
    }

    public GuiShortRangeTelepad(ContainerShortRangeTelepad menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 209);
        this.telepad = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        this.toggle = this.addRenderableWidget(new GuiElementGradientButton(x + 122, y + 16, 48, 20, ENABLE.getString(), this::toggle));
        this.address = new GuiElementTextBox(this, x + 66, y + 16, 48, 20, true, 6, false, Component.translatable("gui.message.address.name"));
        this.targetAddress = new GuiElementTextBox(this, x + 122, y + 38, 48, 20, true, 6, false, Component.translatable("gui.message.dest_address.name"));
        this.address.refreshValue();
        this.targetAddress.refreshValue();
        this.addRenderableWidget(this.address);
        this.addRenderableWidget(this.targetAddress);
        this.energyRegion = this.addInfoRegion(98, 113, 52, 9, List.of());
        this.addInfoRegion(151, 104, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
                GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(5, 20, 59, 13, GCCoreUtil.translateWithSplit("gui.telepad.desc.0"));
        this.addInfoRegion(5, 42, 117, 13, GCCoreUtil.translateWithSplit("gui.telepad.desc.1"));
        this.refreshToggle();
    }

    private boolean isOwner(Player player)
    {
        return player != null && PlayerUtil.getName(player).equals(this.telepad.getOwner());
    }

    private void toggle()
    {
        if (this.isOwner(this.minecraft.player) && this.telepad.disableCooldown == 0)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_UPDATE_DISABLEABLE_BUTTON,
                    GCCoreUtil.getDimensionID(this.telepad.getLevel()), new Object[]{this.telepad.getBlockPos(), 0}));
        }
    }

    private void refreshToggle()
    {
        this.toggle.active = this.telepad.disableCooldown <= 0 && this.isOwner(this.minecraft.player);
        this.toggle.setMessage(this.telepad.getDisabled(0) ? ENABLE : DISABLE);
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshToggle();
        if (this.editWarningTicks > 0)
        {
            this.editWarningTicks--;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int energy = Math.min(this.telepad.getScaledElecticalLevel(54), 54);
        if (energy > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 99, y + 114, 176F, 0F, energy, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.telepad.getEnergyStoredGC(), this.telepad.getMaxEnergyStoredGC(), lines);
        this.energyRegion.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 5, this.editWarningTicks > 0 ? 0xFFAA2222 : color);
        graphics.text(this.font, Component.translatable("container.inventory"), 8, 115, color, false);
        graphics.text(this.font, Component.translatable("gui.message.address.name").append(":"), 7, 22, color, false);
        graphics.text(this.font, Component.translatable("gui.message.dest_address.name").append(":"), 7, 44, color, false);
        String receiving = this.telepad.getReceivingStatus();
        String sending = this.telepad.getSendingStatus();
        graphics.text(this.font, receiving, 7, 66, color, false);
        if (!receiving.equals(sending))
        {
            graphics.text(this.font, sending, 7, 88, color, false);
        }
    }

    @Override
    public boolean canPlayerEdit(GuiElementTextBox textBox, Player player)
    {
        return this.isOwner(player);
    }

    @Override
    public void onTextChanged(GuiElementTextBox textBox, String newText)
    {
        if (textBox.equals(this.address))
        {
            this.telepad.address = textBox.getIntegerValue();
            GalacticraftCore.packetPipeline
                .sendToServer(new PacketSimpleAsteroids(PacketSimpleAsteroids.EnumSimplePacketAsteroids.S_UPDATE_ADVANCED_GUI, GCCoreUtil.getDimensionID(this.telepad.getLevel()), new Object[]
                {0, this.telepad.getBlockPos(), this.telepad.address}));
        } else if (textBox.equals(this.targetAddress))
        {
            this.telepad.targetAddress = textBox.getIntegerValue();
            GalacticraftCore.packetPipeline
                .sendToServer(new PacketSimpleAsteroids(PacketSimpleAsteroids.EnumSimplePacketAsteroids.S_UPDATE_ADVANCED_GUI, GCCoreUtil.getDimensionID(this.telepad.getLevel()), new Object[]
                {1, this.telepad.getBlockPos(), this.telepad.targetAddress}));
        }
    }

    @Override
    public String getInitialText(GuiElementTextBox textBox)
    {
        if (textBox.equals(this.address))
        {
            return String.valueOf(this.telepad.address);
        } else if (textBox.equals(this.targetAddress))
        {
            return String.valueOf(this.telepad.targetAddress);
        }

        return "";
    }

    @Override
    public int getTextColor(GuiElementTextBox textBox)
    {
        if (textBox.equals(this.address))
        {
            return this.telepad.addressValid ? ColorUtil.to32BitColor(255, 20, 255, 20) : ColorUtil.to32BitColor(255, 255, 25, 25);
        } else if (textBox.equals(this.targetAddress))
        {
            if (this.telepad.targetAddressResult == TileEntityShortRangeTelepad.EnumTelepadSearchResult.VALID)
            {
                return ColorUtil.to32BitColor(255, 20, 255, 20);
            } else if (this.telepad.targetAddressResult == TileEntityShortRangeTelepad.EnumTelepadSearchResult.TARGET_DISABLED)
            {
                return ColorUtil.to32BitColor(255, 255, 170, 25);
            } else
            {
                return ColorUtil.to32BitColor(255, 255, 25, 25);
            }
        }

        return 0;
    }

    @Override
    public void onIntruderInteraction(GuiElementTextBox textBox)
    {
        this.editWarningTicks = 50;
    }
}
