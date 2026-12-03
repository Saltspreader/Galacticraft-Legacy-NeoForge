/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.player.Player;

public class GuiElementSpinner extends AbstractButton
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/gui.png");
    public final int id;
    public Integer value;
    private final ISpinnerCallback parentGui;
    private final int textColor;

    public GuiElementSpinner(int id, ISpinnerCallback parentGui, int x, int y)
    {
        this(id, parentGui, x, y, 4210752);
    }

    public GuiElementSpinner(int id, ISpinnerCallback parentGui, int x, int y, int textColor)
    {
        super(x, y, 31, 20, Component.empty());
        this.id = id;
        this.parentGui = parentGui;
        this.textColor = textColor | 0xFF000000;
    }

    public int getValue()
    {
        if (this.value == null)
        {
            this.value = this.parentGui.getInitialValue(this);
        }
        return this.value;
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int x = this.getX();
        int y = this.getY();
        boolean arrowHover = mouseX >= x + 20 && mouseX < this.getRight() && mouseY >= y && mouseY < this.getBottom();
        boolean upper = arrowHover && mouseY < y + 10;
        boolean lower = arrowHover && mouseY >= y + 10;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 214F, 0F, 20, 20, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 20, y, upper ? 245F : 234F, 0F, 11, 10, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 20, y + 10, lower ? 245F : 234F, 10F, 11, 10, 256, 256);
        var font = Minecraft.getInstance().font;
        graphics.centeredText(font, Integer.toString(this.getValue()), x + 10, y + (20 - font.lineHeight) / 2, this.textColor);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        return event.x() >= this.getX() + 20 && super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        if (this.isActive() && this.isFocused() && (event.key() == InputConstants.KEY_UP || event.key() == InputConstants.KEY_DOWN))
        {
            this.onPress(event);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        Player player = Minecraft.getInstance().player;
        if (!this.parentGui.canPlayerEdit(this, player))
        {
            this.parentGui.onIntruderInteraction();
            return;
        }
        boolean decrease = input instanceof MouseButtonEvent mouse && mouse.y() >= this.getY() + 10
            || input instanceof KeyEvent key && key.key() == InputConstants.KEY_DOWN;
        if (decrease)
        {
            this.decrease();
        }
        else
        {
            this.increase();
        }
    }

    public void increase()
    {
        this.changeValue(1);
    }

    public void decrease()
    {
        this.changeValue(-1);
    }

    private void changeValue(int delta)
    {
        int adjusted = (int) Math.clamp((long) this.getValue() + delta, Integer.MIN_VALUE, Integer.MAX_VALUE);
        this.value = adjusted;
        this.parentGui.onSelectionChanged(this, adjusted);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }

    public interface ISpinnerCallback
    {
        void onSelectionChanged(GuiElementSpinner spinner, int newVal);

        boolean canPlayerEdit(GuiElementSpinner spinner, Player player);

        int getInitialValue(GuiElementSpinner spinner);

        void onIntruderInteraction();
    }
}
