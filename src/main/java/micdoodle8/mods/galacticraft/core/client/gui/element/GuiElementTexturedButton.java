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
import net.minecraft.client.Minecraft;

public class GuiElementTexturedButton extends AbstractButton
{
    public final int id;
    private final Identifier texture;
    private final int imageWidth;
    private final int imageHeight;
    private final Runnable action;

    public GuiElementTexturedButton(int id, int x, int y, int width, int height, Identifier texture, int imageWidth, int imageHeight)
    {
        this(id, x, y, width, height, texture, imageWidth, imageHeight, Component.empty(), () -> {});
    }

    public GuiElementTexturedButton(int id, int x, int y, int width, int height, Identifier texture, int imageWidth, int imageHeight,
        Component label, Runnable action)
    {
        super(x, y, width, height, label);
        this.id = id;
        this.texture = texture;
        this.imageWidth = imageWidth;
        this.imageHeight = imageHeight;
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        this.action.run();
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.getX(), this.getY(), 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
        int color = !this.active ? 0xFFA0A0A0 : this.isHoveredOrFocused() ? 0xFFFFFFA0 : 0xFFE0E0E0;
        var font = Minecraft.getInstance().font;
        graphics.centeredText(font, this.getMessage(), this.getX() + this.getWidth() / 2,
            this.getY() + (this.getHeight() - font.lineHeight) / 2, color);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }
}
