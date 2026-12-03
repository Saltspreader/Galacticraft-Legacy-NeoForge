/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;

public class GuiElementDropdown extends AbstractButton
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/gui.png");
    private static final int ROW_HEIGHT = 15;
    public final int id;
    public boolean dropdownClicked;
    public final String[] optionStrings;
    public int selectedOption = -1;
    private final IDropboxCallback parentClass;

    public GuiElementDropdown(int id, IDropboxCallback parentClass, int x, int y, String... text)
    {
        super(x, y, widthFor(text), ROW_HEIGHT, Component.empty());
        this.id = id;
        this.parentClass = parentClass;
        this.optionStrings = text.clone();
        this.active = text.length > 0;
    }

    private static int widthFor(String[] options)
    {
        var font = Minecraft.getInstance().font;
        int width = 0;
        for (String option : options)
        {
            width = Math.max(width, font.width(option));
        }
        return width + 23;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        if (this.optionStrings.length == 0)
        {
            return;
        }
        if (this.selectedOption == -1)
        {
            this.selectedOption = Mth.clamp(this.parentClass.getInitialSelection(this), 0, this.optionStrings.length - 1);
            this.setMessage(Component.literal(this.optionStrings[this.selectedOption]));
        }

        int x = this.getX();
        int y = this.getY();
        int rows = this.dropdownClicked ? this.optionStrings.length : 1;
        int textRight = this.getRight() - ROW_HEIGHT;
        graphics.fill(x, y, textRight, y + rows * ROW_HEIGHT, 0xFF000000);
        graphics.fill(x + 1, y + 1, textRight - 1, y + rows * ROW_HEIGHT - 1, 0xFF969696);
        graphics.fill(textRight, y, this.getRight() - 1, y + ROW_HEIGHT, 0xFF000000);
        graphics.fill(textRight, y + 1, this.getRight() - 2, y + ROW_HEIGHT - 1, 0xFF969696);

        var font = Minecraft.getInstance().font;
        for (int row = 0; row < rows; row++)
        {
            int top = y + row * ROW_HEIGHT;
            if (this.dropdownClicked && this.isMouseOver(mouseX, mouseY) && mouseY >= top && mouseY < top + ROW_HEIGHT)
            {
                graphics.fill(x + 1, top + 1, textRight - 1, top + ROW_HEIGHT - 1, 0xFFAFAFAF);
            }
            String label = this.optionStrings[this.dropdownClicked ? row : this.selectedOption];
            graphics.centeredText(font, label, x + (textRight - x) / 2, top + (ROW_HEIGHT - font.lineHeight) / 2, 0xFFFFFFFF);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.getRight() - 12, y + 5, 185F, 0F, 7, 4, 256, 256);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY)
    {
        int rows = this.dropdownClicked ? this.optionStrings.length : 1;
        return this.active && this.visible && mouseX >= this.getX() && mouseX < this.getRight()
            && mouseY >= this.getY() && mouseY < this.getY() + rows * ROW_HEIGHT;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if (this.dropdownClicked && !this.isMouseOver(event.x(), event.y()))
        {
            this.dropdownClicked = false;
            return false;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        if (this.optionStrings.length == 0)
        {
            return;
        }
        if (!this.parentClass.canBeClickedBy(this, Minecraft.getInstance().player))
        {
            this.parentClass.onIntruderInteraction();
            return;
        }
        if (!this.dropdownClicked)
        {
            this.dropdownClicked = true;
            return;
        }
        int selected = input instanceof MouseButtonEvent mouse
            ? (int) ((mouse.y() - this.getY()) / ROW_HEIGHT) : this.selectedOption + 1;
        this.selectedOption = Math.floorMod(selected, this.optionStrings.length);
        this.setMessage(Component.literal(this.optionStrings[this.selectedOption]));
        this.dropdownClicked = false;
        this.parentClass.onSelectionChanged(this, this.selectedOption);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }

    public interface IDropboxCallback
    {

        boolean canBeClickedBy(GuiElementDropdown dropdown, Player player);

        void onSelectionChanged(GuiElementDropdown dropdown, int selection);

        int getInitialSelection(GuiElementDropdown dropdown);

        void onIntruderInteraction();
    }
}
