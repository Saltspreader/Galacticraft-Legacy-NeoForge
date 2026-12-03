/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class GuiElementGradientList extends AbstractWidget
{
    public static final class ListElement
    {
        public final String value;
        public final int color;

        public ListElement(String value, int color)
        {
            this.value = value;
            this.color = color;
        }
    }

    private static final int ROW_HEIGHT = 20;
    private static final int SCROLLBAR_WIDTH = 10;
    private static final int THUMB_HEIGHT = 15;
    private List<ListElement> contents = List.of();
    private int scrollOffset;
    private int selectedIndex = -1;
    private boolean draggingThumb;

    public GuiElementGradientList(int x, int y, int width, int height)
    {
        super(x, y, width, height, Component.empty());
    }

    public void updateListContents(List<ListElement> newContents)
    {
        ListElement selection = this.getSelectedElement();
        this.contents = newContents.stream().filter(entry -> entry != null && entry.value != null && !entry.value.isEmpty()).toList();
        this.selectedIndex = -1;
        if (selection != null)
        {
            for (int index = 0; index < this.contents.size(); index++)
            {
                if (selection.value.equals(this.contents.get(index).value))
                {
                    this.selectedIndex = index;
                    break;
                }
            }
        }
        this.setScrollOffset(this.scrollOffset);
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int x = this.getX();
        int y = this.getY();
        int bottom = this.getBottom();
        int track = this.getRight() - SCROLLBAR_WIDTH;
        graphics.fill(x, y, this.getRight(), bottom, 0xFF000000);
        graphics.fill(track + 1, y + 1, this.getRight() - 1, bottom - 1, 0xFF323232);

        int scrollRange = this.scrollRange();
        int thumbY = y + (scrollRange == 0 ? 0 : this.scrollOffset * this.thumbTravel() / scrollRange);
        graphics.fill(track + 1, thumbY + 1, this.getRight() - 1, Math.min(bottom - 1, thumbY + THUMB_HEIGHT),
                scrollRange == 0 ? 0xFF282828 : 0xFF5A5A5A);

        var font = Minecraft.getInstance().font;
        graphics.enableScissor(x + 1, y + 1, track, bottom - 1);
        int first = this.scrollOffset / ROW_HEIGHT;
        for (int index = first; index < this.contents.size(); index++)
        {
            int rowY = y + 1 + index * ROW_HEIGHT - this.scrollOffset;
            if (rowY >= bottom)
            {
                break;
            }
            ListElement entry = this.contents.get(index);
            graphics.fill(x + 1, rowY, track, rowY + ROW_HEIGHT - 1, index == this.selectedIndex ? 0xFF353535 : 0xFF191919);
            graphics.centeredText(font, entry.value, (x + track) / 2, rowY + (ROW_HEIGHT - font.lineHeight) / 2, entry.color | 0xFF000000);
        }
        graphics.disableScissor();
    }

    @Override
    public void onClick(MouseButtonEvent event, boolean doubleClick)
    {
        if (event.x() >= this.getRight() - SCROLLBAR_WIDTH)
        {
            this.draggingThumb = this.scrollRange() > 0;
            if (this.draggingThumb)
            {
                this.moveThumb(event.y());
            }
        }
        else
        {
            int index = Math.floorDiv(Mth.floor(event.y() - this.getY() - 1) + this.scrollOffset, ROW_HEIGHT);
            this.selectedIndex = index >= 0 && index < this.contents.size() ? index : -1;
        }
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double dragX, double dragY)
    {
        if (this.draggingThumb)
        {
            this.moveThumb(event.y());
        }
    }

    @Override
    public void onRelease(MouseButtonEvent event)
    {
        this.draggingThumb = false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical)
    {
        if (this.isMouseOver(mouseX, mouseY) && this.scrollRange() > 0 && vertical != 0)
        {
            this.setScrollOffset(this.scrollOffset - (int) Math.round(vertical * ROW_HEIGHT));
            return true;
        }
        return false;
    }

    private void moveThumb(double mouseY)
    {
        double fraction = (mouseY - this.getY() - THUMB_HEIGHT / 2D) / Math.max(1, this.thumbTravel());
        this.setScrollOffset((int) Math.round(fraction * this.scrollRange()));
    }

    private int thumbTravel()
    {
        return Math.max(0, this.getHeight() - THUMB_HEIGHT);
    }

    private int scrollRange()
    {
        return Math.max(0, this.contents.size() * ROW_HEIGHT + 2 - this.getHeight());
    }

    private void setScrollOffset(int value)
    {
        this.scrollOffset = Mth.clamp(value, 0, this.scrollRange());
    }

    public ListElement getSelectedElement()
    {
        return this.selectedIndex < 0 ? null : this.contents.get(this.selectedIndex);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        ListElement selected = this.getSelectedElement();
        narration.add(NarratedElementType.TITLE, selected == null ? this.getMessage() : Component.literal(selected.value));
    }
}
