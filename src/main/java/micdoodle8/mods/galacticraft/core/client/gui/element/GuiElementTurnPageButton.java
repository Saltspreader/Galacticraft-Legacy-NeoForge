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
import micdoodle8.mods.galacticraft.core.Constants;

public class GuiElementTurnPageButton extends AbstractButton
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/checklist_book.png");
    public final int id;
    private final boolean nextPage;
    private final Runnable action;

    public GuiElementTurnPageButton(int id, int x, int y, boolean nextPage)
    {
        this(id, x, y, nextPage, () -> {});
    }

    public GuiElementTurnPageButton(int id, int x, int y, boolean nextPage, Runnable action)
    {
        super(x, y, 23, 13, Component.translatable(nextPage ? "book.nextPage" : "book.previousPage"));
        this.id = id;
        this.nextPage = nextPage;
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
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.getX(), this.getY(),
            this.isHoveredOrFocused() ? 23F : 0F, this.nextPage ? 192F : 205F, 23, 13, 256, 256);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narration)
    {
        this.defaultButtonNarrationText(narration);
    }
}
