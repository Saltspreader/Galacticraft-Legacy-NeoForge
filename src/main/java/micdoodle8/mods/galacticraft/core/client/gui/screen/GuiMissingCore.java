/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import java.net.URI;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;

public class GuiMissingCore extends Screen
{
    private static final URI DOWNLOAD = URI.create("https://micdoodle8.com/mods/galacticraft/downloads");

    public GuiMissingCore()
    {
        super(Component.translatable("gui.missing_core.name.0"));
    }

    @Override
    protected void init()
    {
        Component label = Component.translatable("gui.missing_core.name.3").withStyle(ChatFormatting.UNDERLINE);
        int buttonWidth = Math.min(this.width, this.font.width(label) + 20);
        this.addRenderableWidget(Button.builder(label, ConfirmLinkScreen.confirmLink(this, DOWNLOAD))
            .bounds((this.width - buttonWidth) / 2, this.height / 2 + 13, buttonWidth, 18).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int center = this.width / 2;
        int top = this.height / 2 - 50;
        graphics.centeredText(this.font, this.title, center, top, 0xFFFF5555);
        graphics.centeredText(this.font, Component.translatable("gui.missing_core.name.1"), center, top + 25, 0xFFFF5555);
        graphics.centeredText(this.font, Component.translatable("gui.missing_core.name.2"), center, top + 45, 0xFF999999);
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return false;
    }

    public void actionPerformed()
    {
        this.minecraft.gui.setScreen(null);
    }
}
