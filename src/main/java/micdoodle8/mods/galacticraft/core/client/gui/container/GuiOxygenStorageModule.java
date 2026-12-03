/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenStorageModule;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiOxygenStorageModule extends GuiContainerGC<ContainerOxygenStorageModule>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/gui/oxygen_storage_module.png");
    private final TileEntityOxygenStorageModule storage;

    public GuiOxygenStorageModule(ContainerOxygenStorageModule menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 166);
        this.storage = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(16, 21, 18, 18, List.of(GCCoreUtil.translate("gui.oxygen_slot.desc.0"),
            GCCoreUtil.translate("gui.oxygen_slot.desc.1")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int level = Mth.clamp(this.storage.getOxygenStored() * 72 / this.storage.getMaxOxygenStored(), 0, 72);
        if (level > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 52, y + 52, 176F, 0F, level, 3, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 6, color);
        Component amount = Component.literal(this.storage.getOxygenStored() + " ").append(Component.translatable("gui.message.of.name"));
        graphics.centeredText(this.font, amount, 87, 30, color);
        graphics.centeredText(this.font, Integer.toString(this.storage.getMaxOxygenStored()), 87, 40, color);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.max_output.desc") + ": "
            + TileEntityOxygenStorageModule.OUTPUT_PER_TICK * 20 + GCCoreUtil.translate("gui.per_second"), 87, 60, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 94, color, false);
    }
}
