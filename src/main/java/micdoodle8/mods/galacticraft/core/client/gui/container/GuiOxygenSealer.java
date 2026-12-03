/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;

import java.util.List;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.fluid.OxygenPressureProtocol;
import micdoodle8.mods.galacticraft.core.inventory.ContainerOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class GuiOxygenSealer extends GuiOxygenMachine<ContainerOxygenSealer>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/oxygen_sealer.png");
    private final TileEntityOxygenSealer sealer;
    private Button toggle;

    public GuiOxygenSealer(ContainerOxygenSealer menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, menu.getTile(), TEXTURE, 200, -1);
        this.sealer = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(32, 26, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(9, 26, 18, 18, List.of(GCCoreUtil.translate("gui.oxygen_slot.desc.0"),
            GCCoreUtil.translate("gui.oxygen_slot.desc.1")));
        this.addInfoRegion(55, 26, 18, 18, List.of(GCCoreUtil.translate("gui.thermal_slot.desc.0"),
            GCCoreUtil.translate("gui.thermal_slot.desc.1"), GCCoreUtil.translate("gui.thermal_slot.desc.2")));
        this.toggle = this.addRenderableWidget(Button.builder(Component.empty(), button ->
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0))
            .bounds(this.leftPos + 50, this.topPos + 91, 76, 20).build());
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
        this.toggle.active = this.sealer.disableCooldown == 0;
        this.toggle.setMessage(Component.translatable(this.sealer.disabled
            ? "gui.button.enableseal.name" : "gui.button.disableseal.name"));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 148, y + 60, 176F, 14F, 10, 27, 256, 256);
        int progress = Mth.clamp(this.sealer.getScaledThreadCooldown(25), 0, 25);
        if (progress > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 149, y + 86 - progress, 186F, 14F, 8, progress, 256, 256);
        }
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
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.status.name") + ": " + this.getStatus(), this.imageWidth / 2, 50, color);
        int rate = this.sealer.disabled || this.sealer.getEnergyStoredGC() < this.sealer.storage.getMaxExtract() ? 0 : this.sealer.oxygenPerTick * 20;
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.oxygen_use.desc") + ": " + rate
            + GCCoreUtil.translate("gui.per_second"), this.imageWidth / 2, 60, color);
        graphics.centeredText(this.font, GCCoreUtil.translate("gui.message.thermal_status.name") + ": " + this.getThermalStatus(),
            this.imageWidth / 2, 70, color);
        graphics.text(this.font, this.playerInventoryTitle, 8, this.imageHeight - 87, color, false);
    }

    private String getThermalStatus()
    {
        BlockState stateAbove = this.sealer.getLevel().getBlockState(this.sealer.getBlockPos().above());
        Block blockAbove = stateAbove.getBlock();
        int metadata = LegacyBlockMetadata.metadata(blockAbove, stateAbove);

        if (blockAbove == GCBlocks.breatheableAir || blockAbove == GCBlocks.brightBreatheableAir)
        {
            if (metadata == 1)
            {
                return EnumColor.DARK_GREEN + GCCoreUtil.translate("gui.status.on.name");
            }
        }

        if (this.sealer.thermalControlEnabled())
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.not_available.name");
        }

        return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.off.name");
    }

    private String getStatus()
    {
        BlockPos blockPosAbove = this.sealer.getBlockPos().above();
        Block blockAbove = this.sealer.getLevel().getBlockState(blockPosAbove).getBlock();
        BlockState state = this.sealer.getLevel().getBlockState(blockPosAbove);

        if (!(state.isAir()) && !OxygenPressureProtocol.canBlockPassAir(this.sealer.getLevel(), state, blockPosAbove, Direction.UP))
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.sealerblocked.name");
        }

//        if (RedstoneUtil.isBlockReceivingRedstone(this.sealer.getWorldObj(), this.sealer.getPos()))
//        {
//            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.off.name");
//        }

        if (this.sealer.disabled)
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.disabled.name");
        }

        if (this.sealer.getEnergyStoredGC() == 0)
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingpower.name");
        }

        if (this.sealer.getEnergyStoredGC() < this.sealer.storage.getMaxExtract())
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.missingpower.name");
        }

        if (this.sealer.getOxygenStored() < 1)
        {
            return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.missingoxygen.name");
        }

        if (this.sealer.calculatingSealed)
        {
            return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.checking_seal.name") + "...";
        }

        int threadCooldown = this.sealer.getScaledThreadCooldown(25);

        if (threadCooldown < 15)
        {
            if (threadCooldown < 4)
            {
                String elipsis = "";
                for (int i = 0; i < (23 - threadCooldown) % 4; i++)
                {
                    elipsis += ".";
                }

                return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.check_starting.name") + elipsis;
            } else
            {
                return EnumColor.ORANGE + GCCoreUtil.translate("gui.status.check_pending.name");
            }
        } else
        {
            if (!this.sealer.sealed)
            {
                return EnumColor.DARK_RED + GCCoreUtil.translate("gui.status.unsealed.name");
            } else
            {
                return EnumColor.DARK_GREEN + GCCoreUtil.translate("gui.status.sealed.name");
            }
        }
    }
}
