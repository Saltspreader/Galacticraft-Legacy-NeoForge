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

public class GuiElementCheckbox extends AbstractButton
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/gui.png");
    public final int id;
    public Boolean isSelected;
    private final ICheckBoxCallback parentGui;
    private final int textColor;

    public GuiElementCheckbox(int id, ICheckBoxCallback parentGui, int x, int y, String text)
    {
        this(id, parentGui, x, y, text, 4210752);
    }

    private final int texWidth;
    private final int texHeight;
    private final int texX;
    private final int texY;
    private final boolean shiftOnHover;

    public GuiElementCheckbox(int id, ICheckBoxCallback parentGui, int x, int y, String text, int textColor)
    {
        this(id, parentGui, x, y, 13, 13, 13, 13, 20, 24, text, textColor, true);
    }

    public GuiElementCheckbox(int id, ICheckBoxCallback parentGui, int x, int y, int width, int height,
        int texWidth, int texHeight, int texX, int texY, String text, int textColor, boolean shiftOnHover)
    {
        super(x, y, width, height, Component.literal(text));
        this.id = id;
        this.parentGui = parentGui;
        this.textColor = textColor | 0xFF000000;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
        this.texX = texX;
        this.texY = texY;
        this.shiftOnHover = shiftOnHover;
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
        float u = this.texX + (this.isSelected ? this.texWidth : 0);
        float v = this.texY + (this.shiftOnHover && this.isHoveredOrFocused() ? this.texHeight : 0);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.getX(), this.getY(), u, v,
            this.getWidth(), this.getHeight(), this.texWidth, this.texHeight, 256, 256);
        graphics.text(Minecraft.getInstance().font, this.getMessage(), this.getRight() + 3,
            this.getY() + (this.getHeight() - 6) / 2, this.textColor, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }

    public interface ICheckBoxCallback
    {

        void onSelectionChanged(GuiElementCheckbox checkbox, boolean newSelected);

        boolean canPlayerEdit(GuiElementCheckbox checkbox, Player player);

        boolean getInitiallySelected(GuiElementCheckbox checkbox);

        void onIntruderInteraction();
    }
}
