/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.client.gui;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientButton;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientList;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementTextBox;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus;
import micdoodle8.mods.galacticraft.planets.venus.network.PacketSimpleVenus.EnumSimplePacketVenus;
import micdoodle8.mods.galacticraft.planets.venus.tile.TileEntityLaserTurret;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public class GuiLaserTurretEditList extends Screen implements GuiElementTextBox.ITextBoxCallback
{
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/laser_turret_edit.png");
    private final TileEntityLaserTurret laserTurret;
    private GuiElementGradientList targets;
    private GuiElementGradientButton remove;
    private GuiElementTextBox name;
    private Identifier enteredEntity;
    private Mode mode = Mode.MAIN;
    private int panelWidth;
    private int panelHeight;

    private enum Mode { MAIN, ADD_PLAYER, ADD_ENTITY }

    public GuiLaserTurretEditList(TileEntityLaserTurret turret)
    {
        super(Component.translatable(turret.blacklistMode ? "gui.button.edit_blacklist.name" : "gui.button.edit_whitelist.name"));
        this.laserTurret = turret;
    }

    @Override
    protected void init()
    {
        this.clearWidgets();
        boolean main = this.mode == Mode.MAIN;
        this.panelWidth = main ? 222 : 148;
        this.panelHeight = main ? 144 : 70;
        int x = (this.width - this.panelWidth) / 2;
        int y = (this.height - this.panelHeight) / 2;
        if (main)
        {
            this.addAction(x + 4, y + 5, 62, "gui.button.add_player.name", () -> this.changeMode(Mode.ADD_PLAYER));
            this.addAction(x + 66, y + 5, 62, "gui.button.add_entity.name", () -> this.changeMode(Mode.ADD_ENTITY));
            this.remove = this.addAction(x + 128, y + 5, 90, "gui.button.remove_selected.name", this::removeSelected);
            this.remove.active = false;
            this.targets = this.addRenderableWidget(new GuiElementGradientList(x + 4, y + 26, this.panelWidth - 8, this.panelHeight - 45));
            var names = Stream.concat(this.laserTurret.getPlayers().stream().map(this::playerLabel),
                    this.laserTurret.getEntities().stream().map(Identifier::toString));
            this.targets.updateListContents(names.sorted(Comparator.naturalOrder())
                    .map(value -> new GuiElementGradientList.ListElement(value, 0xFFF0F0F0)).toList());
            var ignoreTeam = Checkbox.builder(Component.translatable("gui.button.never_fire_team.name"), this.font)
                    .pos(x + 5, y + 125).selected(this.laserTurret.alwaysIgnoreSpaceRace)
                    .onValueChange((checkbox, selected) -> {
                        this.laserTurret.alwaysIgnoreSpaceRace = selected;
                        this.send(EnumSimplePacketVenus.S_UPDATE_ADVANCED_GUI, 2, selected ? 1 : 0);
                    }).build();
            ignoreTeam.active = this.isOwner(this.minecraft.player);
            this.addRenderableWidget(ignoreTeam);
        }
        else
        {
            this.enteredEntity = null;
            this.name = new GuiElementTextBox(this, x + 4, y + 16, 140, 20, false, 64, false,
                    Component.translatable(this.prompt()));
            this.name.setResetOnClick(false);
            this.name.refreshValue();
            this.addRenderableWidget(this.name);
            this.setInitialFocus(this.name);
            this.addAction(x + 43, y + 40, 62,
                    this.laserTurret.blacklistMode ? "gui.button.add_blacklist.name" : "gui.button.add_whitelist.name", this::addTarget);
        }
    }

    private GuiElementGradientButton addAction(int x, int y, int width, String key, Runnable action)
    {
        var button = new GuiElementGradientButton(x, y, width, 20, GCCoreUtil.translate(key), action);
        button.active = this.isOwner(this.minecraft.player);
        return this.addRenderableWidget(button);
    }

    private void changeMode(Mode mode)
    {
        this.mode = mode;
        this.init();
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.mode == Mode.MAIN)
        {
            this.remove.active = this.isOwner(this.minecraft.player) && this.targets.getSelectedElement() != null;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int x = (this.width - this.panelWidth) / 2;
        int y = (this.height - this.panelHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0F, this.mode == Mode.MAIN ? 0F : 144F,
                this.panelWidth, this.panelHeight, 256, 256);
        if (this.mode != Mode.MAIN)
        {
            graphics.centeredText(this.font, Component.translatable(this.prompt()), this.width / 2, y + 5, 0xFF404040);
        }
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private String prompt()
    {
        return this.mode == Mode.ADD_PLAYER ? "gui.message.enter_player.name" : "gui.message.enter_entity.name";
    }

    private String playerLabel(String player)
    {
        return GCCoreUtil.translate("gui.message.player.name") + ": " + player;
    }

    private void removeSelected()
    {
        var selected = this.targets.getSelectedElement();
        if (selected == null || !this.isOwner(this.minecraft.player))
        {
            return;
        }
        for (String player : List.copyOf(this.laserTurret.getPlayers()))
        {
            if (this.playerLabel(player).equals(selected.value))
            {
                this.send(EnumSimplePacketVenus.S_MODIFY_LASER_TARGET, 2, player);
                this.laserTurret.removePlayer(player);
                this.init();
                return;
            }
        }
        Identifier entity = Identifier.tryParse(selected.value);
        if (entity != null)
        {
            this.send(EnumSimplePacketVenus.S_MODIFY_LASER_TARGET, 3, entity.toString());
            this.laserTurret.removeEntity(entity);
            this.init();
        }
    }

    private void addTarget()
    {
        if (!this.isOwner(this.minecraft.player))
        {
            return;
        }
        String value = this.name.getValue().trim();
        if (this.mode == Mode.ADD_PLAYER && !value.isEmpty())
        {
            this.send(EnumSimplePacketVenus.S_MODIFY_LASER_TARGET, 0, value);
            this.laserTurret.addPlayer(value);
        }
        else if (this.mode == Mode.ADD_ENTITY)
        {
            Identifier entity = this.enteredEntity;
            if (entity == null)
            {
                return;
            }
            this.send(EnumSimplePacketVenus.S_MODIFY_LASER_TARGET, 1, entity.toString());
            this.laserTurret.addEntity(entity);
        }
        this.changeMode(Mode.MAIN);
    }

    private Identifier findEntity(String text)
    {
        Identifier id = Identifier.tryParse(text.toLowerCase(Locale.ROOT));
        if (id != null && BuiltInRegistries.ENTITY_TYPE.getOptional(id).isPresent())
        {
            return id;
        }
        return BuiltInRegistries.ENTITY_TYPE.entrySet().stream()
                .filter(entry -> entry.getKey().identifier().getPath().equalsIgnoreCase(text)
                        || entry.getValue().getDescription().getString().equalsIgnoreCase(text))
                .map(entry -> entry.getKey().identifier()).sorted().findFirst().orElse(null);
    }

    private void send(EnumSimplePacketVenus packet, int operation, Object value)
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleVenus(packet, GCCoreUtil.getDimensionID(this.laserTurret.getLevel()),
                new Object[]{operation, this.laserTurret.getBlockPos(), value}));
    }

    @Override
    public void onClose()
    {
        if (this.mode == Mode.MAIN)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleVenus(EnumSimplePacketVenus.S_OPEN_LASER_TURRET_GUI,
                    GCCoreUtil.getDimensionID(this.laserTurret.getLevel()), new Object[]{this.laserTurret.getBlockPos()}));
        }
        else
        {
            this.changeMode(Mode.MAIN);
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    private boolean isOwner(Player player)
    {
        return player != null && player.getUUID().equals(this.laserTurret.getOwnerUUID());
    }

    @Override
    public boolean canPlayerEdit(GuiElementTextBox textBox, Player player)
    {
        return this.isOwner(player);
    }

    @Override
    public void onTextChanged(GuiElementTextBox textBox, String newText)
    {
        if (this.mode == Mode.ADD_ENTITY)
        {
            this.enteredEntity = this.findEntity(newText.trim());
        }
    }

    @Override
    public String getInitialText(GuiElementTextBox textBox)
    {
        return "";
    }

    @Override
    public int getTextColor(GuiElementTextBox textBox)
    {
        if (this.mode == Mode.ADD_ENTITY)
        {
            return this.enteredEntity != null ? 0xFF50C850 : 0xFFC85050;
        }
        return 0xFFC8C8C8;
    }

    @Override
    public void onIntruderInteraction(GuiElementTextBox textBox)
    {
    }
}
