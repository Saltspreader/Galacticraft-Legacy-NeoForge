/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTextBox;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAirLockController;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import micdoodle8.mods.galacticraft.core.inventory.ContainerAirLockController;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class GuiAirLockController extends GuiContainerGC<ContainerAirLockController> implements GuiElementTextBox.ITextBoxCallback
{
    private static final int PANEL_WIDTH = 181;
    private static final int PANEL_HEIGHT = 139;
    private static final int PANEL_TEXT = 0xFF404040;
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/air_lock_controller.png");

    private final TileEntityAirLockController controller;
    private int cannotEditTimer;

    public GuiAirLockController(ContainerAirLockController menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, PANEL_WIDTH, PANEL_HEIGHT);
        this.controller = menu.getController();
    }

    @Override
    protected void init()
    {
        super.init();
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        this.addSetting(left + 6, top + 17, "gui.checkbox.redstone_signal.name", this.controller.redstoneActivation,
                0, selected -> this.controller.redstoneActivation = selected);
        this.addSetting(left + 6, top + 33, "gui.checkbox.player_within.name", this.controller.playerDistanceActivation,
                1, selected -> this.controller.playerDistanceActivation = selected);
        var distance = CycleButton.builder(index -> Component.translatable("gui.dropbox.player_distance.name." + index),
                        Mth.clamp(this.controller.playerDistanceSelection, 0, 3))
                .withValues(0, 1, 2, 3)
                .displayOnlyValue()
                .create(left + 99, top + 31, 76, 16, Component.translatable("gui.checkbox.player_within.name"), (button, selection) -> {
                    if (this.isOwner(this.minecraft.player))
                    {
                        this.controller.playerDistanceSelection = selection;
                        this.send(EnumSimplePacket.S_ON_ADVANCED_GUI_CLICKED_INT, 2, selection);
                    }
                });
        distance.active = this.isOwner(this.minecraft.player);
        this.addRenderableWidget(distance);
        this.addSetting(left + 22, top + 49, "gui.checkbox.player_name.name", this.controller.playerNameMatches,
                3, selected -> this.controller.playerNameMatches = selected);
        var name = new GuiElementTextBox(this, left + 29, top + 64, 110, 15, false, 16, false,
                Component.translatable("gui.checkbox.player_name.name"));
        name.refreshValue();
        this.addRenderableWidget(name);
        this.addSetting(left + 6, top + 80, "gui.checkbox.invert.name", this.controller.invertSelection,
                4, selected -> this.controller.invertSelection = selected);
        this.addSetting(left + 6, top + 96, "gui.checkbox.horizontal.name", this.controller.horizontalModeEnabled, 5, selected -> {
            this.controller.lastHorizontalModeEnabled = this.controller.horizontalModeEnabled;
            this.controller.horizontalModeEnabled = selected;
        });
    }

    private void addSetting(int x, int y, String label, boolean initial, int operation, Consumer<Boolean> update)
    {
        var setting = Checkbox.builder(Component.translatable(label), this.font).pos(x, y).selected(initial)
                .onValueChange((button, selected) -> {
                    if (this.isOwner(this.minecraft.player))
                    {
                        update.accept(selected);
                        this.send(EnumSimplePacket.S_ON_ADVANCED_GUI_CLICKED_INT, operation, selected ? 1 : 0);
                    }
                }).build();
        setting.active = this.isOwner(this.minecraft.player);
        this.addRenderableWidget(setting);
    }

    private void send(EnumSimplePacket packet, int operation, Object value)
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(packet, GCCoreUtil.getDimensionID(this.controller.getLevel()),
                new Object[]{operation, this.controller.getBlockPos(), value}));
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        if (this.cannotEditTimer > 0)
        {
            this.cannotEditTimer--;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0F, 0F, PANEL_WIDTH, PANEL_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left + 11, top + 51, 181F, 0F, 7, 9, 256, 256);
        int titleColor = this.cannotEditTimer > 0 && this.cannotEditTimer % 30 < 15 ? 0xFFFF6464 : PANEL_TEXT;
        graphics.centeredText(this.font, this.title, this.width / 2, top + 4, titleColor);
        graphics.centeredText(this.font, Component.translatable("gui.message.status.name").append(":"),
                this.width / 2, top + 114, PANEL_TEXT);
        boolean closed = this.menu.isActive();
        graphics.centeredText(this.font, Component.translatable(closed ? "gui.status.air_lock_closed.name" : "gui.status.air_lock_open.name"),
                this.width / 2, top + 124, closed ? 0xFFAA0000 : 0xFF008800);

    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    private boolean isOwner(Player player)
    {
        return player != null && PlayerUtil.getName(player).equals(this.controller.ownerName);
    }

    @Override
    public boolean canPlayerEdit(GuiElementTextBox textBox, Player player)
    {
        return this.isOwner(player);
    }

    @Override
    public void onTextChanged(GuiElementTextBox textBox, String newText)
    {
        this.controller.playerToOpenFor = newText;
        this.send(EnumSimplePacket.S_ON_ADVANCED_GUI_CLICKED_STRING, 0, newText);
    }

    @Override
    public String getInitialText(GuiElementTextBox textBox)
    {
        return this.controller.playerToOpenFor;
    }

    @Override
    public int getTextColor(GuiElementTextBox textBox)
    {
        return 0xFFC8C8C8;
    }

    @Override
    public void onIntruderInteraction(GuiElementTextBox textBox)
    {
        this.cannotEditTimer = 50;
    }
}
