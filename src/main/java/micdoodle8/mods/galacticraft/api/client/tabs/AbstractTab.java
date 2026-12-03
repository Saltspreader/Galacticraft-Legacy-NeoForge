/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.client.tabs;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import java.util.function.Supplier;
import com.google.common.base.Suppliers;

public abstract class AbstractTab extends AbstractButton
{
    private final Supplier<ItemStack> icon;
    private AbstractContainerScreen<?> screen;
    private int offset;

    public AbstractTab(int id, int x, int y, ItemStack icon)
    {
        this(x, y, icon.getHoverName(), () -> icon);
    }

    protected AbstractTab(int id, int x, int y, ItemLike icon)
    {
        this(x, y, Component.translatable(icon.asItem().getDescriptionId()), Suppliers.memoize(() -> new ItemStack(icon)));
    }

    private AbstractTab(int x, int y, Component name, Supplier<ItemStack> icon)
    {
        super(x, y, 28, 28, name);
        this.icon = icon;
    }

    void attach(AbstractContainerScreen<?> screen, int offset)
    {
        this.screen = screen;
        this.offset = offset;
        this.updatePosition();
    }

    private void updatePosition()
    {
        if (this.screen != null)
        {
            this.setX(this.screen.getGuiLeft() + this.offset);
            this.setY(this.screen.getGuiTop() - 28);
        }
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        this.updatePosition();
        this.extractDefaultSprite(graphics);
        graphics.item(this.icon.get(), this.getX() + 6, this.getY() + 6);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output)
    {
        this.defaultButtonNarrationText(output);
    }

    @Override
    public void onPress(InputWithModifiers input)
    {
        this.onTabClicked();
    }

    public abstract void onTabClicked();

    public abstract boolean shouldAddToList();
}
