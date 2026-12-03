/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.List;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicResultPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerSchematic;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class GuiSchematicInput extends GuiPositionedContainer<ContainerSchematic> implements ISchematicResultPage
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/schematicpage.png");
    private int pageIndex = ConfigManagerCore.idSchematicAddSchematic;

    public GuiSchematicInput(Inventory inventory, BlockPos pos)
    {
        this(new ContainerSchematic(inventory, pos), inventory, Component.translatable("gui.message.addnewsch.name"));
    }

    public GuiSchematicInput(ContainerSchematic menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getWorkbenchPos(), 176, 220);
    }

    @Override
    protected void init()
    {
        super.init();
        this.addRenderableWidget(Button.builder(Component.translatable("gui.button.back.name"), button ->
            SchematicRegistry.flipToLastPage(this, this.pageIndex)).bounds(this.leftPos - 42, this.topPos, 40, 20).build());
        this.addInfoRegion(79, 27, 18, 18, List.of(
            GCCoreUtil.translate("gui.new_schematic.slot.desc.0"),
            GCCoreUtil.translate("gui.new_schematic.slot.desc.1"),
            GCCoreUtil.translate("gui.new_schematic.slot.desc.2"),
            GCCoreUtil.translate("gui.new_schematic.slot.desc.3")));
        this.addRenderableWidget(Button.builder(Component.translatable("gui.button.unlockschematic.name"), button ->
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_UNLOCK_NEW_SCHEMATIC,
                GCCoreUtil.getDimensionID(this.minecraft.level), new Object[0])))
            .bounds(this.leftPos + 42, this.topPos + 58, 92, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        graphics.text(this.font, this.title, 7, 7, 0xFF404040, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, 83, 0xFF404040, false);
    }

    @Override
    public void setPageIndex(int index)
    {
        this.pageIndex = index;
    }
}
