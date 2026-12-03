/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class GuiElementTextBox extends EditBox
{
    private final ITextBoxCallback owner;
    private final boolean numericOnly;
    private final int maxLength;
    private boolean resetOnClick = true;
    private boolean updatingDisplay;
    private String acceptedValue = "";
    private long invalidUntil;

    public GuiElementTextBox(ITextBoxCallback owner, int x, int y, int width, int height,
            boolean numericOnly, int maxLength, boolean centered, Component label)
    {
        super(Minecraft.getInstance().font, x, y, width, height, label);
        this.owner = owner;
        this.numericOnly = numericOnly;
        this.maxLength = maxLength;
        this.setMaxLength(maxLength);
        this.setCentered(centered);
        this.setResponder(ignored -> this.textChanged());
    }

    public void setResetOnClick(boolean reset)
    {
        this.resetOnClick = reset;
    }

    public void refreshValue()
    {
        this.setDisplayedValue(this.owner.getInitialText(this));
    }

    public void setDisplayedValue(String value)
    {
        this.updatingDisplay = true;
        try
        {
            this.setValue(Objects.requireNonNullElse(value, ""));
            this.acceptedValue = this.getValue();
        }
        finally
        {
            this.updatingDisplay = false;
        }
    }

    private void textChanged()
    {
        if (this.updatingDisplay)
        {
            return;
        }

        if (!this.owner.canPlayerEdit(this, Minecraft.getInstance().player))
        {
            this.setDisplayedValue(this.acceptedValue);
            this.invalidUntil = System.currentTimeMillis() + 500;
            this.owner.onIntruderInteraction(this);
            return;
        }

        String value = this.getValue();
        if (!this.isValid(value))
        {
            this.setDisplayedValue(this.acceptedValue);
            return;
        }

        this.acceptedValue = value;
        if (!this.numericOnly || !value.equals("-"))
        {
            this.owner.onTextChanged(this, value);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick)
    {
        if (this.resetOnClick && !this.isFocused())
        {
            this.refreshValue();
        }
        super.onClick(event, doubleClick);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        this.setTextColor(System.currentTimeMillis() < this.invalidUntil ? 0xFFFF1414 : this.owner.getTextColor(this));
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }

    public int getIntegerValue()
    {
        try
        {
            return this.getValue().isEmpty() ? 0 : Integer.parseInt(this.getValue());
        }
        catch (NumberFormatException error)
        {
            return -1;
        }
    }

    public boolean isValid(String value)
    {
        if (!this.numericOnly || value.isEmpty() || value.equals("-"))
        {
            return true;
        }
        try
        {
            Integer.parseInt(value);
            return true;
        }
        catch (NumberFormatException error)
        {
            return false;
        }
    }

    public int getMaxLength()
    {
        return this.maxLength;
    }

    public interface ITextBoxCallback
    {
        boolean canPlayerEdit(GuiElementTextBox textBox, Player player);

        void onTextChanged(GuiElementTextBox textBox, String newText);

        String getInitialText(GuiElementTextBox textBox);

        int getTextColor(GuiElementTextBox textBox);

        void onIntruderInteraction(GuiElementTextBox textBox);
    }
}
