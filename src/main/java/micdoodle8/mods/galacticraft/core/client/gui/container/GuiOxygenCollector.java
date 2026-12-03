/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import java.util.List;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenCollector;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenCollector;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GuiOxygenCollector extends GuiOxygenMachine<ContainerOxygenCollector>
{
    private final TileEntityOxygenCollector collector;

    public GuiOxygenCollector(ContainerOxygenCollector menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getTile());
        this.collector = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(31, 26, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.title, 8, 10, color, false);
        Component output = Component.translatable("gui.message.out.name").append(":");
        Component input = Component.translatable("gui.message.in.name").append(":");
        graphics.text(this.font, output, 99 - this.font.width(output), 25, color, false);
        graphics.text(this.font, input, 99 - this.font.width(input), 37, color, false);
        String status = this.collector.getGUIstatus();
        if (status.equals(EnumColor.DARK_GREEN + GCCoreUtil.translate("gui.status.active.name")) && this.collector.lastOxygenCollected <= 0F)
        {
            status = EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingleaves.name");
        }
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + status, this.imageWidth / 2, 50, color);
        int rate = Math.round(Math.min(this.collector.lastOxygenCollected, TileEntityOxygenCollector.OUTPUT_PER_TICK) * 20F);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.status.collecting.name") + ": " + rate
            + GCCoreUtil.translate("gui.per_second"), this.imageWidth / 2, 60, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 88, color, false);
    }
}
