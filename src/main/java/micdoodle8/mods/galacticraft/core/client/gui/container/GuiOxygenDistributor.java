/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import java.util.List;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenDistributor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDistributor;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GuiOxygenDistributor extends GuiOxygenMachine<ContainerOxygenDistributor>
{
    private final TileEntityOxygenDistributor distributor;
    private CycleButton<Boolean> bubble;

    public GuiOxygenDistributor(ContainerOxygenDistributor menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getTile());
        this.distributor = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(46, 26, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(16, 26, 18, 18, List.of(GCCoreUtil.translate("gui.oxygen_slot.desc.0"),
            GCCoreUtil.translate("gui.oxygen_slot.desc.1")));
        this.bubble = this.addRenderableWidget(CycleButton.onOffBuilder(this.distributor.getBubbleVisible())
            .create(this.leftPos + 85, this.topPos + 83, 86, 18,
                Component.translatable("gui.message.bubble_visible.name"), (button, visible) -> {
                    this.distributor.setBubbleVisible(visible);
                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, visible ? 1 : 0);
                }));
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.bubble.setValue(this.distributor.getBubbleVisible());
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.title, 8, 10, color, false);
        Component input = Component.translatable("gui.message.in.name").append(":");
        int x = 99 - this.font.width(input);
        graphics.text(this.font, input, x, 26, color, false);
        graphics.text(this.font, input, x, 38, color, false);
        String status = this.distributor.getOxygenStored() < this.distributor.oxygenPerTick
            ? EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingoxygen.name") : this.distributor.getGUIstatus();
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + status, this.imageWidth / 2, 50, color);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.oxygen_use.desc") + ": " + this.distributor.oxygenPerTick * 20
            + GCCoreUtil.translate("gui.per_second"), this.imageWidth / 2, 60, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 87, color, false);
    }
}
