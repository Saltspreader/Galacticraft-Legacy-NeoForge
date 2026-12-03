/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.element;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public final class GuiElementGradientButton extends AbstractButton
{
    private final Runnable action;

    public GuiElementGradientButton(int x, int y, int width, int height, String text, Runnable action)
    {
        super(x, y, width, height, Component.literal(text));
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        this.action.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        boolean highlighted = this.isHoveredOrFocused();
        int background = highlighted ? 0x961E1E1E : this.active ? 0x960A0A0A : 0x96202020;
        int color = !this.active ? 0xFFA0A0A0 : highlighted ? 0xFFFFFFA0 : 0xFFE0E0E0;
        var font = Minecraft.getInstance().font;
        graphics.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), background);
        graphics.centeredText(font, this.getMessage(), this.getX() + this.getWidth() / 2,
                this.getY() + (this.getHeight() - font.lineHeight) / 2, color);
    }
}
