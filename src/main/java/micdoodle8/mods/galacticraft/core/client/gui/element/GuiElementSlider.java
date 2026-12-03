/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class GuiElementSlider extends AbstractSliderButton
{
    private final int firstColor;
    private final int lastColor;
    private final boolean vertical;

    public GuiElementSlider(int x, int y, int width, int height, boolean vertical, Vector3 firstColor, Vector3 lastColor)
    {
        this(x, y, width, height, vertical, firstColor, lastColor, "");
    }

    public GuiElementSlider(int x, int y, int width, int height, boolean vertical, Vector3 firstColor, Vector3 lastColor, String description)
    {
        super(x, y, width, height, Component.empty(), 0D);
        this.vertical = vertical;
        this.firstColor = ARGB.colorFromFloat(1F, firstColor.floatX(), firstColor.floatY(), firstColor.floatZ());
        this.lastColor = ARGB.colorFromFloat(1F, lastColor.floatX(), lastColor.floatY(), lastColor.floatZ());
        this.setDescription(description);
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int left = this.getX();
        int top = this.getY();
        int right = left + this.getWidth();
        int bottom = top + this.getHeight();
        graphics.fill(left, top, right, bottom, 0xFF000000);
        if (this.vertical)
        {
            graphics.fillGradient(left + 1, top + 1, right - 1, bottom - 1, this.firstColor, this.lastColor);
            int marker = top + this.getSliderPos();
            graphics.fill(left, Math.max(top, marker - 1), right, Math.min(bottom, marker + 1), -1);
        }
        else
        {
            int span = Math.max(1, this.getWidth() - 3);
            for (int column = left + 1; column < right - 1; column++)
            {
                float fraction = (float) (column - left - 1) / span;
                graphics.fill(column, top + 1, column + 1, bottom - 1, ARGB.srgbLerp(fraction, this.firstColor, this.lastColor));
            }
            int marker = left + this.getSliderPos();
            graphics.fill(Math.max(left, marker - 1), top, Math.min(right, marker + 1), bottom, -1);
        }
        if (this.isFocused())
        {
            graphics.fill(left, top, right, top + 1, 0xFFAAAAAA);
        }
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick)
    {
        this.updateFromPointer(event);
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY)
    {
        this.updateFromPointer(event);
    }

    private void updateFromPointer(MouseButtonEvent event)
    {
        double position = this.vertical ? event.y() - this.getY() : event.x() - this.getX();
        this.setValue(Math.floor(position) / this.travel());
    }

    private int travel()
    {
        return Math.max(1, (this.vertical ? this.getHeight() : this.getWidth()) - 1);
    }

    public void setDescription(String description)
    {
        Component label = Component.literal(description);
        if (!label.equals(this.getMessage()))
        {
            this.setMessage(label);
            this.setTooltip(description.isEmpty() ? null : Tooltip.create(label));
        }
    }

    @Override
    protected void updateMessage()
    {
    }

    @Override
    protected void applyValue()
    {
        // The owner reads slider values directly when editing colors and tools.
    }

    public void setSliderPos(float normalized)
    {
        this.setValue(Mth.clamp(normalized, 0F, 1F));
    }

    public int getSliderPos()
    {
        return (int) Math.round(this.value * this.travel());
    }

    public float getNormalizedValue()
    {
        return (float) this.value;
    }

    public double getColorValueD()
    {
        return this.value * 255D;
    }
}
