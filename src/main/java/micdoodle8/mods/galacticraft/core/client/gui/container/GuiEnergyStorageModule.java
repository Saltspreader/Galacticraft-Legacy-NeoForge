/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import micdoodle8.mods.galacticraft.core.inventory.ContainerEnergyStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEnergyStorageModule;

public final class GuiEnergyStorageModule extends GuiContainerGC<ContainerEnergyStorageModule>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/energy_storage_module.png");
    private final TileEntityEnergyStorageModule machine;

    public GuiEnergyStorageModule(ContainerEnergyStorageModule menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 166);
        this.machine = menu.getTile();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        float capacity = this.machine.getMaxEnergyStoredGC();
        int width = capacity > 0 ? Mth.clamp((int) ((this.machine.getEnergyStoredGC() + 49) / capacity * 72), 0, 72) : 0;
        if (width > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + 87, this.topPos + 52, 176F, 0F, width, 3, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        float capacity = this.machine.getMaxEnergyStoredGC();
        float energy = this.machine.getEnergyStoredGC();
        if (energy + 49 > capacity)
        {
            energy = capacity;
        }
        Component stored = Component.literal(EnergyDisplayHelper.getEnergyDisplayS(energy));
        Component maximum = Component.translatable("gui.message.of.name").append(" " + EnergyDisplayHelper.getEnergyDisplayS(capacity));
        Component output = Component.translatable("gui.max_output.desc")
            .append(": " + EnergyDisplayHelper.getEnergyDisplayS(this.machine.storage.getMaxExtract()) + "/t");
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 6, color);
        graphics.centeredText(this.font, stored, 122, 25, color);
        graphics.centeredText(this.font, maximum, 122, 34, color);
        graphics.centeredText(this.font, output, 114, 64, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
