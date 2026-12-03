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
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.inventory.ContainerCargoLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoLoader;
import micdoodle8.mods.galacticraft.core.tile.TileEntityCargoUnloader;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiCargoLoader extends GuiContainerGC<ContainerCargoLoader>
{
    public static final Identifier loaderTexture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/cargo_loader.png");
    private final TileBaseElectricBlock machine;
    private Button toggle;
    private GuiElementInfoRegion energy;

    public GuiCargoLoader(ContainerCargoLoader menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 201);
        this.machine = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 87, this.topPos + 77, 76, 20).build());
        this.energy = this.addInfoRegion(107, 101, 56, 9, List.of());
        this.addInfoRegion(9, 26, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.refreshControls();
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.refreshControls();
    }

    private void refreshControls()
    {
        this.toggle.active = this.machine.disableCooldown == 0;
        boolean unloader = this.machine instanceof TileEntityCargoUnloader;
        boolean disabled = this.machine.getDisabled(0);
        this.toggle.setMessage(Component.translatable(unloader
            ? (disabled ? "gui.button.unloaditems.name" : "gui.button.stopunloading.name")
            : (disabled ? "gui.button.loaditems.name" : "gui.button.stoploading.name")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, loaderTexture, x, y + 5, 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
        if (this.machine.getEnergyStoredGC() > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, loaderTexture, x + 94, y + 101, 176F, 0F, 11, 10, 256, 256);
        }
        int level = Mth.clamp(this.machine.getScaledElecticalLevel(54), 0, 54);
        if (level > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, loaderTexture, x + 108, y + 102, 187F, 0F, level, 7, 256, 256);
        }
        List<String> lines = new ArrayList<>();
        lines.add(GCCoreUtil.translate("gui.energy_storage.desc.0"));
        EnergyDisplayHelper.getEnergyDisplayTooltip(this.machine.getEnergyStoredGC(), this.machine.getMaxEnergyStoredGC(), lines);
        this.energy.tooltipStrings = lines;
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.centeredText(this.font, this.title, this.imageWidth / 2, 12, color);
        graphics.text(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + this.getStatus(), 11, 67, color, false);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 90, color, false);
    }

    private String getStatus()
    {
        String problem = switch (this.machine)
        {
            case TileEntityCargoLoader loader when loader.outOfItems -> "gui.status.noitems.name";
            case TileEntityCargoLoader loader when loader.noTarget -> "gui.status.notargetload.name";
            case TileEntityCargoLoader loader when loader.targetNoInventory -> "gui.status.noinvtarget.name";
            case TileEntityCargoLoader loader when loader.targetFull -> "gui.status.targetfull.name";
            case TileEntityCargoUnloader unloader when unloader.noTarget -> "gui.status.notargetunload.name";
            case TileEntityCargoUnloader unloader when unloader.targetEmpty -> "gui.status.targetempty.name";
            case TileEntityCargoUnloader unloader when unloader.targetNoInventory -> "gui.status.noinvtarget.name";
            default -> null;
        };
        return problem == null ? this.machine.getGUIstatus() : EnumColor.DARK_RED + GCCoreUtil.translate(problem);
    }
}
