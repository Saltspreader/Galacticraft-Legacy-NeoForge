/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.BlockPos;

public abstract class GuiPositionedContainer<T extends AbstractContainerMenu> extends GuiContainerGC<T>
{

    private int x;
    private int y;
    private int z;

    public GuiPositionedContainer(T container, BlockPos pos)
    {
        super(container);
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }

    public GuiPositionedContainer(T menu, Inventory inventory, Component title,
        BlockPos pos, int width, int height)
    {
        super(menu, inventory, title, width, height);
        this.x = pos.getX();
        this.y = pos.getY();
        this.z = pos.getZ();
    }

    protected void addPageButtons(int pageId, boolean canGoBack, boolean canGoForward)
    {
        Button back = Button.builder(Component.translatable("gui.button.back.name"), button ->
            SchematicRegistry.flipToLastPage(this, pageId)).bounds(this.leftPos - 42, this.topPos, 40, 20).build();
        Button next = Button.builder(Component.translatable("gui.button.next.name"), button ->
            SchematicRegistry.flipToNextPage(this, pageId)).bounds(this.leftPos - 42, this.topPos + 25, 40, 20).build();
        back.active = canGoBack;
        next.active = canGoForward;
        this.addRenderableWidget(back);
        this.addRenderableWidget(next);
    }

    public int getX()
    {
        return this.x;
    }

    public int getY()
    {
        return this.y;
    }

    public int getZ()
    {
        return this.z;
    }
}
