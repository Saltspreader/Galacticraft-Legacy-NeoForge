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

public class GuiElementCheckboxPreLaunch extends AbstractButton
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/checklist_book.png");
    public final int id;
    public Boolean isSelected;
    private final ICheckBoxCallback parentGui;
    private final int textColor;

    public GuiElementCheckboxPreLaunch(int id, ICheckBoxCallback parentGui, int x, int y, String text)
    {
        this(id, parentGui, x, y, text, 4210752);
    }

    public GuiElementCheckboxPreLaunch(int id, ICheckBoxCallback parentGui, int x, int y, String text, int textColor)
    {
        super(x, y, 9, 9, Component.literal(text));
        this.id = id;
        this.parentGui = parentGui;
        this.textColor = textColor == 0 ? 0xFF050505 : textColor | 0xFF000000;
    }

    public int willFit(int max)
    {
        var font = Minecraft.getInstance().font;
        int size = font.split(this.getMessage(), 100).size() * font.lineHeight;
        return size <= max ? size : -1;
    }

    private boolean selected()
    {
        if (this.isSelected == null)
        {
            this.isSelected = this.parentGui.getInitiallySelected(this);
        }
        return this.isSelected;
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        Player player = Minecraft.getInstance().player;
        if (this.parentGui.canPlayerEdit(this, player))
        {
            this.isSelected = !this.selected();
            this.parentGui.onSelectionChanged(this, this.isSelected);
        }
        else
        {
            this.parentGui.onIntruderInteraction();
        }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        this.selected();
        int spriteWidth = this.isSelected ? 12 : 9;
        int spriteHeight = this.isSelected ? 16 : 9;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.getX(), this.getY() + (this.isSelected ? -7 : 0),
            this.isHoveredOrFocused() ? 206F : 194F, this.isSelected ? 9F : 0F, spriteWidth, spriteHeight, 256, 256);
        var font = Minecraft.getInstance().font;
        graphics.textWithWordWrap(font, this.getMessage(), this.getRight() + 3,
            this.getY() + (this.getHeight() - 6) / 2, 100, this.textColor, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }

    public interface ICheckBoxCallback
    {

        void onSelectionChanged(GuiElementCheckboxPreLaunch checkbox, boolean newSelected);

        boolean canPlayerEdit(GuiElementCheckboxPreLaunch checkbox, Player player);

        boolean getInitiallySelected(GuiElementCheckboxPreLaunch checkbox);

        void onIntruderInteraction();
    }
}
