/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.items.ItemCanisterOxygenInfinite;
import micdoodle8.mods.galacticraft.core.items.ItemOxygenTank;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenDecompressor;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class GuiOxygenDecompressor extends GuiOxygenMachine<ContainerOxygenDecompressor>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/decompressor.png");
    private final TileEntityOxygenDecompressor machine;

    public GuiOxygenDecompressor(ContainerOxygenDecompressor menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getTile(), TEXTURE, 180, 0);
        this.machine = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(31, 26, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(132, 70, 18, 18, List.of(GCCoreUtil.translate("gui.oxygen_decompressor.slot.desc.0"),
            GCCoreUtil.translate("gui.oxygen_decompressor.slot.desc.1")));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.title, 8, 10, color, false);
        Component oxygen = Component.translatable("gui.message.out.name").append(":");
        Component energy = Component.translatable("gui.message.in.name").append(":");
        graphics.text(this.font, oxygen, 99 - this.font.width(oxygen), 26, color, false);
        graphics.text(this.font, energy, 99 - this.font.width(energy), 38, color, false);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + this.getStatus(), this.imageWidth / 2, 50, color);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.max_output.desc") + ": "
            + TileEntityOxygenDecompressor.OUTPUT_PER_TICK * 20 + GCCoreUtil.translate("gui.per_second"), this.imageWidth / 2, 60, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 87, color, false);
    }

    private String getStatus()
    {
        ItemStack tank = this.machine.getItem(0);
        if (tank.getItem() instanceof ItemCanisterOxygenInfinite)
        {
            return this.machine.getGUIstatus();
        }
        if (!(tank.getItem() instanceof ItemOxygenTank))
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingtank.name");
        }
        if (GCItemData.variant(tank) >= tank.getMaxDamage())
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.tank_empty.name");
        }
        return this.machine.getGUIstatus();
    }
}
