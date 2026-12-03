/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementInfoRegion;
import micdoodle8.mods.galacticraft.core.energy.EnergyDisplayHelper;
import net.minecraft.world.inventory.AbstractContainerMenu;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygen;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

abstract class GuiOxygenMachine<M extends AbstractContainerMenu> extends GuiContainerGC<M>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/oxygen.png");
    protected final Identifier texture;
    private final int gaugeOffset;
    private final TileEntityOxygen machine;
    private GuiElementInfoRegion oxygen;
    private GuiElementInfoRegion energy;

    protected GuiOxygenMachine(M menu, Inventory inventory, Component title, TileEntityOxygen machine)
    {
        this(menu, inventory, title, machine, TEXTURE, 180, 0);
    }

    protected GuiOxygenMachine(M menu, Inventory inventory, Component title, TileEntityOxygen machine,
        Identifier texture, int height, int gaugeOffset)
    {
        super(menu, inventory, title, 176, height);
        this.machine = machine;
        this.texture = texture;
        this.gaugeOffset = gaugeOffset;
    }

    @Override
    protected void init()
    {
        super.init();
        this.oxygen = this.addInfoRegion(112, 24 + this.gaugeOffset, 56, 9, List.of());
        this.energy = this.addInfoRegion(112, 37 + this.gaugeOffset, 56, 9, List.of());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x, y + 5, 0F, 0F, this.imageWidth, this.imageHeight == 180 ? 181 : this.imageHeight, 256, 256);
        int oxygenLevel = Mth.clamp(this.machine.getCappedScaledOxygenLevel(54), 0, 54);
        int energyLevel = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
        if (oxygenLevel > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 113, y + 25 + this.gaugeOffset, 197F, 7F, oxygenLevel, 7, 256, 256);
        }
        if (energyLevel > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 113, y + 38 + this.gaugeOffset, 197F, 0F, energyLevel, 7, 256, 256);
        }
        if (this.machine.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 99, y + 37 + this.gaugeOffset, 176F, 0F, 11, 10, 256, 256);
        }
        if (this.machine.getOxygenStored() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x + 100, y + 24 + this.gaugeOffset, 187F, 0F, 10, 10, 256, 256);
        }
        this.oxygen.tooltipStrings = List.of(GCCoreUtil.translate("gui.oxygen_storage.desc.0"),
            EnumColor.YELLOW + GCCoreUtil.translate("gui.oxygen_storage.desc.1") + ": "
                + this.machine.getOxygenStored() + " / " + this.machine.getMaxOxygenStored());
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

}
