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

public final class GuiElementSpaceRaceButton extends AbstractButton
{
    private static final Component TITLE = Component.translatable("gui.space_race.create.title.name.0");
    private static final Component SUBTITLE = Component.translatable("gui.space_race.create.title.name.1");
    private final Runnable action;

    public GuiElementSpaceRaceButton(int screenWidth, int screenHeight, Runnable action)
    {
        super(screenWidth - 100, screenHeight - 35, 100, 35, TITLE.copy().append(" ").append(SUBTITLE));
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
        int x = this.getX();
        int y = this.getY();
        int shade = this.isHoveredOrFocused() ? 0x1E1E1E : 0x0A0A0A;
        graphics.fillGradient(x, y, this.getRight(), this.getBottom(), 0x96000000 | shade, 0xFA000000 | shade);
        graphics.fill(x, y, x + 1, this.getBottom(), 0xFF000000);
        graphics.fill(x, y, this.getRight(), y + 1, 0xFF000000);

        var font = Minecraft.getInstance().font;
        graphics.text(font, TITLE, x + 50 - font.width(TITLE) / 2, y + 9, 0xFFF0F0F0, false);
        graphics.text(font, SUBTITLE, x + 50 - font.width(SUBTITLE) / 2, y + 19, 0xFFF0F0F0, false);
    }
}
