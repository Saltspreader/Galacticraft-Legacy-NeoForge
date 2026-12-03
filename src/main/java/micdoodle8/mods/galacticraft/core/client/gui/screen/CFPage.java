/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class CFPage extends GuiTeleporting
{
    private static final Identifier LANDING = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/landing.png");

    public CFPage()
    {
        super(1, Component.empty());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        graphics.blit(RenderPipelines.GUI_TEXTURED, LANDING, 0, 0, 0F, 0F, this.width, this.height, 1920, 1080, 1920, 1080);
    }

    @Override
    public boolean isPauseScreen()
    {
        return true;
    }
}
