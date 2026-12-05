/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import micdoodle8.mods.galacticraft.api.vector.Vector2;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientButton;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientList;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientList.ListElement;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementSlider;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

public class GuiNewSpaceRace extends Screen
{


    public enum EnumSpaceRaceGui
    {
        MAIN, ADD_PLAYER, REMOVE_PLAYER, DESIGN_FLAG, CHANGE_TEAM_COLOR
    }

    private int ticksPassed;
    private Player thePlayer;
    private EditBox textBoxRename;
    private enum FlagTool { BRUSH, ERASER, SELECT, PICK }
    private FlagTool flagTool = FlagTool.BRUSH;
    private boolean showGrid;
    private int selectionStartX = -1;
    private int selectionStartY = -1;
    private boolean canvasPressed;
    private boolean initialized;
    private GuiElementGradientButton inviteOrRemove;
    private GuiElementGradientButton serverStats;
    private GuiElementGradientButton globalStats;
    private GuiElementSlider sliderColorR;
    private GuiElementSlider sliderColorG;
    private GuiElementSlider sliderColorB;
    private GuiElementSlider sliderBrushSize;
    private GuiElementSlider sliderEraserSize;
    private GuiElementGradientList gradientListAddPlayers;
    private GuiElementGradientList gradientListRemovePlayers;
    private EnumSpaceRaceGui currentState = EnumSpaceRaceGui.MAIN;

    private int buttonFlag_width;
    private int buttonFlag_height;
    private int buttonFlag_xPosition;
    private int buttonFlag_yPosition;
    private boolean buttonFlag_hover;

    private int buttonTeamColor_width;
    private int buttonTeamColor_height;
    private int buttonTeamColor_xPosition;
    private int buttonTeamColor_yPosition;
    private boolean buttonTeamColor_hover;

    private Vector2 flagDesignerScale = new Vector2();
    private float flagDesignerMinX;
    private float flagDesignerMinY;
    private float flagDesignerWidth;
    private float flagDesignerHeight;

    private int selectionMinX;
    private int selectionMaxX;
    private int selectionMinY;
    private int selectionMaxY;


    private SpaceRace spaceRaceData;
    public Map<String, Integer> recentlyInvited = new HashMap<String, Integer>();

    private boolean isDirty = true;
    private boolean canEdit;

    public GuiNewSpaceRace(Player player)
    {
        super(Component.translatable("gui.space_race.create.title.name"));
        this.thePlayer = player;

        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(player));

        if (race != null)
        {
            this.spaceRaceData = race;
        } else
        {
            List<String> playerList = new ArrayList<String>();
            playerList.add(PlayerUtil.getName(player));
            this.spaceRaceData = new SpaceRace(playerList, SpaceRace.DEFAULT_NAME, new FlagData(48, 32), new Vector3(1, 1, 1));
        }

        this.canEdit = canPlayerEdit();
    }

    private boolean canPlayerEdit()
    {
        List<String> members = this.spaceRaceData.getPlayerNames();
        return !members.isEmpty() && PlayerUtil.getName(this.thePlayer).equals(members.getFirst());
    }

    @Override
    protected void init()
    {
        float sliderR = 0;
        float sliderG = 0;
        float sliderB = 0;

        if (this.sliderColorR != null && this.sliderColorG != null && this.sliderColorB != null)
        {
            sliderR = this.sliderColorR.getNormalizedValue();
            sliderG = this.sliderColorG.getNormalizedValue();
            sliderB = this.sliderColorB.getNormalizedValue();
        }

        super.init();
        this.clearWidgets();

        if (this.initialized)
        {
            this.buttonFlag_width = 81;
            this.buttonFlag_height = 58;
            this.buttonFlag_xPosition = this.width / 2 - this.buttonFlag_width / 2;
            this.buttonFlag_yPosition = this.height / 2 - this.height / 3 + 10;

            this.buttonTeamColor_width = 45;
            this.buttonTeamColor_height = 45;
            this.buttonTeamColor_xPosition = this.buttonFlag_xPosition + this.buttonFlag_width + 10;
            this.buttonTeamColor_yPosition = this.buttonFlag_yPosition + this.buttonFlag_height / 2 - this.buttonTeamColor_height / 2;

            GuiElementGradientButton closeButton = this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - this.width / 3 + 15, this.height / 2 - this.height / 4 - 15, 50, 15,
                this.currentState == EnumSpaceRaceGui.MAIN ? GCCoreUtil.translate("gui.space_race.create.close.name") : GCCoreUtil.translate("gui.space_race.create.back.name"), () -> this.actionPerformed(0)));

            switch (this.currentState)
            {
                case MAIN:
                    this.textBoxRename = new EditBox(this.font, this.width / 2 - 75,
                            this.buttonFlag_yPosition + this.buttonFlag_height + 10, 150, 16,
                            Component.translatable("gui.space_race.create.rename.name"));
                    this.textBoxRename.setMaxLength(25);
                    this.textBoxRename.setEditable(this.canEdit);
                    this.textBoxRename.setValue(this.spaceRaceData.getTeamName());
                    this.textBoxRename.setResponder(name -> {
                        if (!name.equals(this.spaceRaceData.getTeamName()))
                        {
                            this.spaceRaceData.setTeamName(name);
                            this.markDirty();
                        }
                    });
                    this.addRenderableWidget(this.textBoxRename);
                    if (this.canEdit)
                    {
                        this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - 120, this.textBoxRename.getY() + this.height / 10, 100, this.height / 10,
                            GCCoreUtil.translate("gui.space_race.create.add_players.name"), () -> this.actionPerformed(2)));
                        this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - 120, this.textBoxRename.getY() + this.height / 10 + this.height / 10 + this.height / 50, 100, this.height / 10,
                            GCCoreUtil.translate("gui.space_race.create.rem_players.name"), () -> this.actionPerformed(3)));
                    }

                    this.serverStats = new GuiElementGradientButton(this.width / 2 + (this.canEdit ? 20 : -50), this.textBoxRename.getY() + this.height / 10, 100, this.height / 10,
                        GCCoreUtil.translate("gui.space_race.create.server_stats.name"), () -> {});
                    this.globalStats = new GuiElementGradientButton(this.width / 2 + (this.canEdit ? 20 : -50),
                        this.textBoxRename.getY() + this.height / 10 + this.height / 10 + this.height / 50, 100, this.height / 10, GCCoreUtil.translate("gui.space_race.create.global_stats.name"), () -> {});
                    this.serverStats.active = false;
                    this.globalStats.active = false;
                    var unavailable = net.minecraft.client.gui.components.Tooltip.create(Component.translatable("gui.space_race.coming_soon"));
                    this.serverStats.setTooltip(unavailable);
                    this.globalStats.setTooltip(unavailable);
                    this.addRenderableWidget(this.serverStats);
                    this.addRenderableWidget(this.globalStats);
                    break;
                case ADD_PLAYER:
                    this.inviteOrRemove = this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - this.width / 3 + 7, this.height / 2 + this.height / 4 - 15, 64, 15,
                        GCCoreUtil.translate("gui.space_race.create.send_invite.name"), () -> this.actionPerformed(2)));
                    int xPos0 = closeButton.getRight() + 10;
                    int xPos1 = this.width / 2 + this.width / 3 - 10;
                    int yPos0 = this.height / 2 - this.height / 3 + 10;
                    int yPos1 = this.height / 2 + this.height / 3 - 10;
                    this.inviteOrRemove.active = false;
                    this.gradientListAddPlayers = this.addRenderableWidget(new GuiElementGradientList(xPos0, yPos0, xPos1 - xPos0, yPos1 - yPos0));
                    break;
                case REMOVE_PLAYER:
                    this.inviteOrRemove = this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - this.width / 3 + 7, this.height / 2 + this.height / 4 - 15, 64, 15,
                        GCCoreUtil.translate("gui.space_race.create.remove.name"), () -> this.actionPerformed(2)));
                    int xPos0b = closeButton.getRight() + 10;
                    int xPos1b = this.width / 2 + this.width / 3 - 10;
                    int yPos0b = this.height / 2 - this.height / 3 + 10;
                    int yPos1b = this.height / 2 + this.height / 3 - 10;
                    this.inviteOrRemove.active = false;
                    this.gradientListRemovePlayers = this.addRenderableWidget(new GuiElementGradientList(xPos0b, yPos0b, xPos1b - xPos0b, yPos1b - yPos0b));
                    break;
                case DESIGN_FLAG:
                    int guiBottom = this.height / 2 + this.height / 4;
                    int guiTop = this.height / 2 - this.height / 4;
                    int guiRight = this.width / 2 + this.width / 3;
                    int guiLeft;
                    this.flagDesignerScale = new Vector2(this.width / 130.0F, this.height / 70.0F);
                    this.flagDesignerMinX = this.width / 2 - this.spaceRaceData.getFlagData().getWidth() * (float) this.flagDesignerScale.x / 2;
                    this.flagDesignerMinY = this.height / 2 - this.spaceRaceData.getFlagData().getHeight() * (float) this.flagDesignerScale.y / 2;
                    this.flagDesignerWidth = this.spaceRaceData.getFlagData().getWidth() * (float) this.flagDesignerScale.x;
                    this.flagDesignerHeight = this.spaceRaceData.getFlagData().getHeight() * (float) this.flagDesignerScale.y;
                    int flagDesignerRight = (int) (this.flagDesignerMinX + this.flagDesignerWidth);
                    int availWidth = (int) ((guiRight - 10 - (this.flagDesignerMinX + this.flagDesignerWidth + 10)) / 3);
                    float x1 = flagDesignerRight + 10;
                    float x2 = guiRight - 10;
                    float y1 = guiBottom - 10 - (x2 - x1);
                    int height = (int) (y1 - 10 - (guiTop + 10));
                    this.sliderColorR = new GuiElementSlider(flagDesignerRight + 10, guiTop + 10, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(1, 0, 0));
                    this.sliderColorG = new GuiElementSlider(flagDesignerRight + 11 + availWidth, guiTop + 10, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(0, 1, 0));
                    this.sliderColorB = new GuiElementSlider(flagDesignerRight + 12 + availWidth * 2, guiTop + 10, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(0, 0, 1));
                    this.sliderColorR.setSliderPos(sliderR);
                    this.sliderColorG.setSliderPos(sliderG);
                    this.sliderColorB.setSliderPos(sliderB);
                    this.addRenderableWidget(this.sliderColorR);
                    this.addRenderableWidget(this.sliderColorG);
                    this.addRenderableWidget(this.sliderColorB);
                    int toolsX = (int) this.flagDesignerMinX - 54;
                    int toolsY = guiTop + 10;
                    this.addRenderableWidget(new GuiElementGradientButton(toolsX, toolsY, 50, 13,
                            GCCoreUtil.translate("gui.space_race.create.tool.brush"), () -> this.selectTool(FlagTool.BRUSH)));
                    this.addRenderableWidget(new GuiElementGradientButton(toolsX, toolsY + 30, 50, 13,
                            GCCoreUtil.translate("gui.space_race.create.tool.eraser"), () -> this.selectTool(FlagTool.ERASER)));
                    this.addRenderableWidget(new GuiElementGradientButton(toolsX, toolsY + 60, 50, 13,
                            GCCoreUtil.translate("gui.space_race.create.tool.select"), () -> this.selectTool(FlagTool.SELECT)));
                    this.addRenderableWidget(new GuiElementGradientButton(toolsX, toolsY + 75, 50, 13,
                            GCCoreUtil.translate("gui.space_race.create.tool.pick"), () -> this.selectTool(FlagTool.PICK)));
                    this.addRenderableWidget(new GuiElementGradientButton(toolsX, toolsY + 90, 50, 13,
                            GCCoreUtil.translate("gui.space_race.create.tool.grid"), () -> this.showGrid = !this.showGrid));
                    Vector3 gray = new Vector3(0.34, 0.34, 0.34);
                    this.sliderBrushSize = this.addRenderableWidget(new GuiElementSlider(toolsX, toolsY + 15, 50, 13, false, gray, gray));
                    this.sliderEraserSize = this.addRenderableWidget(new GuiElementSlider(toolsX, toolsY + 45, 50, 13, false, gray, gray));
                    this.selectTool(this.flagTool);
                    break;
                case CHANGE_TEAM_COLOR:
                    guiBottom = this.height / 2 + this.height / 4;
                    guiTop = this.height / 2 - this.height / 4;
                    guiLeft = this.width / 6;
                    guiRight = this.width / 2 + this.width / 3;
                    flagDesignerRight = guiLeft;
                    availWidth = (guiRight - guiLeft - 100) / 3;
                    x1 = flagDesignerRight + 10;
                    x2 = guiLeft - 10;
                    y1 = guiBottom - 10 - (x2 - x1);
                    height = (int) (y1 - 10 - (guiTop + 30));
                    this.sliderColorR = new GuiElementSlider(flagDesignerRight + 25, guiTop + 30, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(1, 0, 0));
                    this.sliderColorG = new GuiElementSlider(flagDesignerRight + availWidth + 50, guiTop + 30, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(0, 1, 0));
                    this.sliderColorB = new GuiElementSlider(flagDesignerRight + availWidth * 2 + 75, guiTop + 30, availWidth, height, true, new Vector3(0, 0, 0), new Vector3(0, 0, 1));
                    this.sliderColorR.setSliderPos(this.spaceRaceData.getTeamColor().floatX());
                    this.sliderColorG.setSliderPos(this.spaceRaceData.getTeamColor().floatY());
                    this.sliderColorB.setSliderPos(this.spaceRaceData.getTeamColor().floatZ());
                    this.addRenderableWidget(this.sliderColorR);
                    this.addRenderableWidget(this.sliderColorG);
                    this.addRenderableWidget(this.sliderColorB);
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void onClose()
    {
        if (this.currentState == EnumSpaceRaceGui.CHANGE_TEAM_COLOR)
        {
            this.applyTeamColor();
        }
        this.exitCurrentScreen(true);
    }

    @Override
    public void removed()
    {
        if (this.isDirty)
        {
            this.sendSpaceRaceData();
            this.isDirty = false;
        }
        super.removed();
    }

    private void exitCurrentScreen(boolean close)
    {
        if (this.currentState == EnumSpaceRaceGui.MAIN)
        {
            if (this.isDirty)
            {
                this.sendSpaceRaceData();
                this.isDirty = false;
            }

            if (close)
            {
                if (this.canEdit)
                {
                    this.writeFlagToFile();
                }

                super.onClose();
            }
        } else
        {
            this.currentState = EnumSpaceRaceGui.MAIN;
            this.init();
        }
    }

    private void actionPerformed(int buttonId)
    {
        switch (buttonId)
        {
            case 0:
                this.onClose();
                break;
            case 1:
                break;
            case 2:
                if (this.currentState == EnumSpaceRaceGui.MAIN && this.canEdit)
                {
                    this.currentState = EnumSpaceRaceGui.ADD_PLAYER;
                    this.init();
                } else if (this.currentState == EnumSpaceRaceGui.ADD_PLAYER)
                {
                    ListElement playerToInvite = this.gradientListAddPlayers.getSelectedElement();
                    if (playerToInvite != null && !this.recentlyInvited.containsKey(playerToInvite.value))
                    {
                        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(this.thePlayer));
                        if (race != null)
                        {
                            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_INVITE_RACE_PLAYER, GCCoreUtil.getDimensionID(this.thePlayer.level()), new Object[]
                            {playerToInvite.value, race.getSpaceRaceID()}));
                            this.recentlyInvited.put(playerToInvite.value, 20 * 60);
                        }
                    }
                } else if (this.currentState == EnumSpaceRaceGui.REMOVE_PLAYER)
                {
                    ListElement playerToRemove = this.gradientListRemovePlayers.getSelectedElement();
                    if (playerToRemove != null)
                    {
                        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(PlayerUtil.getName(this.thePlayer));
                        if (race != null)
                        {
                            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_REMOVE_RACE_PLAYER, GCCoreUtil.getDimensionID(this.thePlayer.level()), new Object[]
                            {playerToRemove.value, race.getSpaceRaceID()}));
                        }
                    }
                }
                break;
            case 3:
                if (this.currentState == EnumSpaceRaceGui.MAIN && this.canEdit)
                {
                    this.currentState = EnumSpaceRaceGui.REMOVE_PLAYER;
                    this.init();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if (super.mouseClicked(event, doubleClick))
        {
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || !this.initialized || !this.canEdit)
        {
            return false;
        }
        if (this.currentState == EnumSpaceRaceGui.MAIN)
        {
            if (contains(event.x(), event.y(), this.buttonFlag_xPosition, this.buttonFlag_yPosition, this.buttonFlag_width, this.buttonFlag_height))
            {
                this.currentState = EnumSpaceRaceGui.DESIGN_FLAG;
                this.init();
                return true;
            }
            if (contains(event.x(), event.y(), this.buttonTeamColor_xPosition, this.buttonTeamColor_yPosition,
                    this.buttonTeamColor_width, this.buttonTeamColor_height))
            {
                this.currentState = EnumSpaceRaceGui.CHANGE_TEAM_COLOR;
                this.init();
                return true;
            }
        }
        if (this.currentState == EnumSpaceRaceGui.DESIGN_FLAG && this.isOnCanvas(event))
        {
            this.canvasPressed = true;
            if (this.flagTool == FlagTool.SELECT)
            {
                this.selectionStartX = this.pixelX(event.x());
                this.selectionStartY = this.pixelY(event.y());
            }
            this.editCanvas(event);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
    {
        if (this.canvasPressed)
        {
            if (this.isOnCanvas(event) || this.flagTool == FlagTool.SELECT)
            {
                this.editCanvas(event);
            }
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.canvasPressed)
        {
            this.canvasPressed = false;
            this.selectionStartX = this.selectionStartY = -1;
            return true;
        }
        return super.mouseReleased(event);
    }

    private boolean isOnCanvas(MouseButtonEvent event)
    {
        return contains(event.x(), event.y(), this.flagDesignerMinX, this.flagDesignerMinY,
                this.flagDesignerWidth, this.flagDesignerHeight);
    }

    private static boolean contains(double x, double y, float left, float top, float width, float height)
    {
        return x >= left && x < left + width && y >= top && y < top + height;
    }

    private int pixelX(double x)
    {
        return Mth.clamp(Mth.floor((x - this.flagDesignerMinX) / this.flagDesignerScale.x), 0,
                this.spaceRaceData.getFlagData().getWidth() - 1);
    }

    private int pixelY(double y)
    {
        return Mth.clamp(Mth.floor((y - this.flagDesignerMinY) / this.flagDesignerScale.y), 0,
                this.spaceRaceData.getFlagData().getHeight() - 1);
    }

    private void editCanvas(MouseButtonEvent event)
    {
        int x = this.pixelX(event.x());
        int y = this.pixelY(event.y());
        switch (this.flagTool)
        {
            case BRUSH -> this.setColorWithBrushSize(x, y,
                    new Vector3(this.sliderColorR.getColorValueD(), this.sliderColorG.getColorValueD(), this.sliderColorB.getColorValueD()),
                    toolSize(this.sliderBrushSize));
            case ERASER -> this.setColorWithBrushSize(x, y, new Vector3(255, 255, 255), toolSize(this.sliderEraserSize));
            case PICK -> {
                Vector3 color = this.spaceRaceData.getFlagData().getColorAt(x, y);
                this.sliderColorR.setSliderPos(color.floatX());
                this.sliderColorG.setSliderPos(color.floatY());
                this.sliderColorB.setSliderPos(color.floatZ());
            }
            case SELECT -> {
                this.selectionMinX = Math.min(this.selectionStartX, x);
                this.selectionMaxX = Math.max(this.selectionStartX, x) + 1;
                this.selectionMinY = Math.min(this.selectionStartY, y);
                this.selectionMaxY = Math.max(this.selectionStartY, y) + 1;
            }
        }
    }

    private static int toolSize(GuiElementSlider slider)
    {
        return 1 + Mth.floor(slider.getNormalizedValue() * 10);
    }

    private void selectTool(FlagTool tool)
    {
        this.flagTool = tool;
        this.sliderBrushSize.visible = tool == FlagTool.BRUSH;
        this.sliderEraserSize.visible = tool == FlagTool.ERASER;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (this.ticksPassed % 100 == 0)
        {
            if (this.isDirty || this.ticksPassed == 0)
            {
                this.sendSpaceRaceData();
                this.isDirty = false;
            } else
            {
                this.updateSpaceRaceData();
            }
        }

        ++this.ticksPassed;

        for (Entry<String, Integer> e : new HashSet<Entry<String, Integer>>(this.recentlyInvited.entrySet()))
        {
            int timeLeft = e.getValue();
            if (--timeLeft < 0)
            {
                this.recentlyInvited.remove(e.getKey());
            } else
            {
                this.recentlyInvited.put(e.getKey(), timeLeft);
            }
        }

        if (this.currentState == EnumSpaceRaceGui.ADD_PLAYER && this.gradientListAddPlayers != null && this.ticksPassed % 20 == 0)
        {
            List<ListElement> playerNames = new ArrayList<ListElement>();
            for (Player player : this.thePlayer.level().players())
            {

                if (player.distanceToSqr(this.thePlayer) <= 25 * 25)
                {
                    String username = PlayerUtil.getName(player);

                    if (!this.spaceRaceData.getPlayerNames().contains(username))
                    {
                        playerNames.add(new ListElement(username, this.recentlyInvited.containsKey(username) ? ColorUtil.to32BitColor(255, 250, 120, 0) : ColorUtil.to32BitColor(255, 190, 190, 190)));
                    }
                }
            }

            this.gradientListAddPlayers.updateListContents(playerNames);

            this.inviteOrRemove.active = this.gradientListAddPlayers.getSelectedElement() != null;
        }

        if (this.currentState == EnumSpaceRaceGui.REMOVE_PLAYER && this.gradientListRemovePlayers != null && this.ticksPassed % 20 == 0)
        {
            List<ListElement> playerNames = new ArrayList<ListElement>();
            for (int i = 1; i < this.spaceRaceData.getPlayerNames().size(); i++)
            {
                String playerName = this.spaceRaceData.getPlayerNames().get(i);
                playerNames.add(new ListElement(playerName, ColorUtil.to32BitColor(255, 190, 190, 190)));
            }

            this.gradientListRemovePlayers.updateListContents(playerNames);

            this.inviteOrRemove.active = this.gradientListRemovePlayers.getSelectedElement() != null;
        }



        if (!this.initialized && this.ticksPassed * 14 >= Math.max(this.width, this.height) / 3)
        {
            this.initialized = true;
            this.init();
        }

        if (this.currentState == EnumSpaceRaceGui.DESIGN_FLAG)
        {
            this.sliderBrushSize.setDescription(GCCoreUtil.translate("gui.space_race.create.brush_radius.name") + ": " + toolSize(this.sliderBrushSize));
            this.sliderEraserSize.setDescription(GCCoreUtil.translate("gui.space_race.create.eraser_radius.name") + ": " + toolSize(this.sliderEraserSize));
            for (GuiElementSlider channel : new GuiElementSlider[]{this.sliderColorR, this.sliderColorG, this.sliderColorB})
            {
                channel.setDescription(Integer.toString(Mth.floor(channel.getColorValueD())));
            }
        }
        else if (this.currentState == EnumSpaceRaceGui.CHANGE_TEAM_COLOR)
        {
            this.applyTeamColor();
        }
    }

    private void applyTeamColor()
    {
        float red = this.sliderColorR.getNormalizedValue();
        float green = this.sliderColorG.getNormalizedValue();
        float blue = this.sliderColorB.getNormalizedValue();
        Vector3 current = this.spaceRaceData.getTeamColor();
        if (current.floatX() != red || current.floatY() != green || current.floatZ() != blue)
        {
            this.spaceRaceData.setTeamColor(new Vector3(red, green, blue));
            this.markDirty();
        }
    }

    private void setColor(int unScaledX, int unScaledY, Vector3 color)
    {
        if (this.selectionMaxX - this.selectionMinX > 0 && this.selectionMaxY - this.selectionMinY > 0)
        {
            if (unScaledX >= this.selectionMinX && unScaledX <= this.selectionMaxX - 1 && unScaledY >= this.selectionMinY && unScaledY <= this.selectionMaxY - 1)
            {
                this.markDirty();
                this.spaceRaceData.getFlagData().setColorAt(unScaledX, unScaledY, color);
            }
        } else
        {
            this.markDirty();
            this.spaceRaceData.getFlagData().setColorAt(unScaledX, unScaledY, color);
        }
    }

    private void setColorWithBrushSize(int unScaledX, int unScaledY, Vector3 color, int brushSize)
    {
        for (int x = unScaledX - brushSize + 1; x < unScaledX + brushSize; x++)
        {
            for (int y = unScaledY - brushSize + 1; y < unScaledY + brushSize; y++)
            {
                if (x >= 0 && x < this.spaceRaceData.getFlagData().getWidth() && y >= 0 && y < this.spaceRaceData.getFlagData().getHeight())
                {
                    float relativeX = x + 0.5F - (unScaledX + 0.5F);
                    float relativeY = y + 0.5F - (unScaledY + 0.5F);

                    if (Math.sqrt(relativeX * relativeX + relativeY * relativeY) <= brushSize)
                    {
                        this.setColor(x, y, color);
                    }
                }
            }
        }
    }

    public void updateSpaceRaceData()
    {
        String playerName = PlayerUtil.getName(this.minecraft.player);
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(playerName);

        if (race != null && !this.isDirty)
        {
            this.spaceRaceData = race;
            this.canEdit = canPlayerEdit();

            if (this.textBoxRename != null && !this.textBoxRename.getValue().equals(race.getTeamName()))
            {
                this.textBoxRename.setValue(race.getTeamName());
            }
        }
    }

    public void sendSpaceRaceData()
    {
        if (this.canEdit)
        {
            List<Object> objList = new ArrayList<Object>();
            objList.add(this.spaceRaceData.getSpaceRaceID());
            objList.add(this.spaceRaceData.getTeamName());
            objList.add(this.spaceRaceData.getFlagData());
            objList.add(this.spaceRaceData.getTeamColor());
            objList.add(this.spaceRaceData.getPlayerNames().toArray(new String[this.spaceRaceData.getPlayerNames().size()]));
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_START_NEW_SPACE_RACE, GCCoreUtil.getDimensionID(this.thePlayer.level()), objList));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int x, int y, float partialTick)
    {
        if (this.initialized)
        {
            String heading = switch (this.currentState)
            {
                case MAIN -> "gui.space_race.create.title.name";
                case ADD_PLAYER -> "gui.space_race.create.invite_player.name";
                case REMOVE_PLAYER -> "gui.space_race.create.remove_player.name";
                default -> null;
            };
            if (heading != null)
            {
                graphics.centeredText(this.font, Component.translatable(heading), this.width / 2, this.height / 6 - 15, -1);
            }

            switch (this.currentState)
            {
                case MAIN -> this.drawPreviews(graphics, x, y);
                case ADD_PLAYER -> graphics.centeredText(this.font, Component.translatable("gui.space_race.create.player_radius.name"),
                        this.width / 2, this.height / 2 + this.height / 3 + 3, 0xFFB42828);
                case DESIGN_FLAG -> {
                    this.drawCanvas(graphics);
                    int left = this.sliderColorR.getX();
                    int right = this.width / 2 + this.width / 3 - 10;
                    int bottom = this.height / 2 + this.height / 4 - 10;
                    this.drawColor(graphics, left, bottom - (right - left), right - left);
                }
                case CHANGE_TEAM_COLOR -> {
                    int size = Math.min(this.sliderColorG.getWidth(), this.sliderColorG.getY() - this.height / 6 - 10);
                    this.drawColor(graphics, this.sliderColorG.getX() + (this.sliderColorG.getWidth() - size) / 2, this.height / 6 + 5, size);
                }
                default -> { }
            }
        }
        super.extractRenderState(graphics, x, y, partialTick);
    }

    private void drawPreviews(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int flagX = this.buttonFlag_xPosition;
        int flagY = this.buttonFlag_yPosition;
        int flagWidth = this.buttonFlag_width;
        int flagHeight = this.buttonFlag_height;
        GuiJoinSpaceRace.drawFlag(graphics, this.spaceRaceData.getFlagData(), flagX + 2, flagY + 2, flagWidth - 4, flagHeight - 4);
        this.buttonFlag_hover = this.canEdit && contains(mouseX, mouseY, flagX, flagY, flagWidth, flagHeight);
        graphics.outline(flagX, flagY, flagWidth, flagHeight, this.buttonFlag_hover ? -1 : 0xFF000000);
        if (this.canEdit)
        {
            graphics.centeredText(this.font, Component.translatable("gui.space_race.create.customize.name"),
                    flagX + flagWidth / 2, flagY + flagHeight / 2 - 4, -1);
        }
        int colorX = this.buttonTeamColor_xPosition;
        int colorY = this.buttonTeamColor_yPosition;
        int size = this.buttonTeamColor_width;
        Vector3 color = this.spaceRaceData.getTeamColor();
        graphics.fill(colorX, colorY, colorX + size, colorY + size, ARGB.colorFromFloat(1F, color.floatX(), color.floatY(), color.floatZ()));
        this.buttonTeamColor_hover = this.canEdit && contains(mouseX, mouseY, colorX, colorY, size, size);
        graphics.outline(colorX, colorY, size, size, this.buttonTeamColor_hover ? -1 : 0xFF000000);
        graphics.centeredText(this.font, Component.translatable("gui.space_race.create.change_color.name.1"),
                colorX + size / 2, colorY + size / 2 - 7, -1);
        graphics.centeredText(this.font, Component.translatable("gui.space_race.create.change_color.name.2"),
                colorX + size / 2, colorY + size / 2 + 3, -1);
    }

    private void drawCanvas(GuiGraphicsExtractor graphics)
    {
        int left = Math.round(this.flagDesignerMinX);
        int top = Math.round(this.flagDesignerMinY);
        int width = Math.round(this.flagDesignerWidth);
        int height = Math.round(this.flagDesignerHeight);
        FlagData flag = this.spaceRaceData.getFlagData();
        GuiJoinSpaceRace.drawFlag(graphics, flag, left, top, width, height);
        if (this.showGrid)
        {
            for (int col = 0; col <= flag.getWidth(); col++)
            {
                int x = left + col * width / flag.getWidth();
                graphics.fill(x, top, x + 1, top + height, 0x80000000);
            }
            for (int row = 0; row <= flag.getHeight(); row++)
            {
                int y = top + row * height / flag.getHeight();
                graphics.fill(left, y, left + width, y + 1, 0x80000000);
            }
        }
        if (this.selectionMaxX > this.selectionMinX && this.selectionMaxY > this.selectionMinY)
        {
            int x = left + this.selectionMinX * width / flag.getWidth();
            int y = top + this.selectionMinY * height / flag.getHeight();
            int right = left + this.selectionMaxX * width / flag.getWidth();
            int bottom = top + this.selectionMaxY * height / flag.getHeight();
            graphics.outline(x, y, right - x, bottom - y, 0xFF666666);
        }
    }

    private void drawColor(GuiGraphicsExtractor graphics, int x, int y, int size)
    {
        int color = ARGB.colorFromFloat(1F, this.sliderColorR.getNormalizedValue(), this.sliderColorG.getNormalizedValue(),
                this.sliderColorB.getNormalizedValue());
        graphics.fill(x, y, x + size, y + size, color);
        graphics.outline(x, y, size, size, 0xFF000000);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int scaleX = Math.min(this.ticksPassed * 14, this.width / 3);
        int scaleY = Math.min(this.ticksPassed * 14, this.height / 3);
        graphics.fillGradient(this.width / 2 - scaleX, this.height / 2 - scaleY, this.width / 2 + scaleX,
                this.height / 2 + scaleY, 0xC0101010, 0xD0101010);
    }

    private void markDirty()
    {
        this.isDirty = true;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    private File writeFlagToFile()
    {
        try
        {
            String dirName = Minecraft.getInstance().gameDirectory.getAbsolutePath();
            File directory = new File(dirName, "assets");
            boolean success = true;
            if (!directory.exists())
            {
                success = directory.mkdir();
            }
            if (success)
            {
                directory = new File(directory, "flagCache");
                if (!directory.exists())
                {
                    success = directory.mkdir();
                }

                if (success)
                {
                    File file = new File(directory, this.spaceRaceData.getSpaceRaceID() + ".png");
                    ImageIO.write(this.spaceRaceData.getFlagData().toBufferedImage(), "png", file);
                    return file;
                }
            }
        } catch (IOException e)
        {
            e.printStackTrace();
        }

        return null;
    }
}
