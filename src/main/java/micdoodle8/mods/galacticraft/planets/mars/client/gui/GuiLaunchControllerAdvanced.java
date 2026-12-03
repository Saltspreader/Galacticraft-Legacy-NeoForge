/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;
import java.util.List;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket.EnumAutoLaunch;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiContainerGC;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerLaunchControllerAdvanced;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public class GuiLaunchControllerAdvanced extends GuiContainerGC<ContainerLaunchControllerAdvanced>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/launch_controller.png");

    private final TileEntityLaunchController controller;
    private Checkbox padRemoval;
    private Checkbox scheduling;
    private CycleButton<Integer> launchCondition;
    private Button back;

    public GuiLaunchControllerAdvanced(ContainerLaunchControllerAdvanced menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 209);
        this.controller = menu.getTile();
    }

    @Override
    protected void init()
    {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        this.padRemoval = this.addRenderableWidget(Checkbox.builder(Component.translatable("gui.message.remove_pad.name"), this.font)
            .pos(x + 27, y + 20).selected(!this.controller.launchPadRemovalDisabled)
            .onValueChange((button, selected) -> this.updateSetting(3, selected ? 0 : 1)).build());
        this.scheduling = this.addRenderableWidget(Checkbox.builder(Component.translatable("gui.message.launch_when.name"), this.font)
            .pos(x + 27, y + 38).selected(this.controller.launchSchedulingEnabled)
            .onValueChange((button, selected) -> this.updateSetting(4, selected ? 1 : 0)).build());

        EnumAutoLaunch[] conditions = EnumAutoLaunch.values();
        this.launchCondition = this.addRenderableWidget(CycleButton.builder(
                (Integer index) -> Component.literal(conditions[index].getTitle()),
                Mth.clamp(this.controller.launchDropdownSelection, 0, conditions.length - 1))
            .withValues(0, 1, 2, 3, 4, 5, 6, 7).displayOnlyValue()
            .create(x + 52, y + 55, 115, 18, Component.translatable("gui.message.launch_when.name"),
                (button, selection) -> this.updateSetting(1, selection)));
        this.back = this.addRenderableWidget(Button.builder(Component.literal("<"), button ->
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_SWITCH_LAUNCH_CONTROLLER_GUI,
                GCCoreUtil.getDimensionID(this.controller.getLevel()), new Object[]{this.controller.getBlockPos(), 1})))
            .bounds(x + 5, y + 5, 20, 20).build());

        this.addInfoRegion(151, 104, 18, 18, List.of(GCCoreUtil.translate("gui.battery_slot.desc.0"),
            GCCoreUtil.translate("gui.battery_slot.desc.1")));
        this.addInfoRegion(27, 20, 13, 13, GCCoreUtil.translateWithSplit("gui.launch_controller.desc.2"));
        this.addInfoRegion(52, 55, 115, 18, GCCoreUtil.translateWithSplit("gui.launch_controller.desc.3"));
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
        boolean owner = PlayerUtil.getName(this.minecraft.player).equals(this.controller.getOwnerName());
        this.padRemoval.active = owner && this.controller.disableCooldown <= 0;
        this.scheduling.active = owner;
        this.launchCondition.active = owner;
        this.back.active = owner;
    }

    private void updateSetting(int operation, int value)
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_ADVANCED_GUI,
            GCCoreUtil.getDimensionID(this.controller.getLevel()), new Object[]{operation, this.controller.getBlockPos(), value}));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos,
            0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        int energy = Math.min(this.controller.getScaledElecticalLevel(54), 54);
        if (energy > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + 99, this.topPos + 114,
                176F, 0F, energy, 7, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        Component owner = Component.translatable("gui.launch_controller.owner").append(": ").append(this.controller.getOwnerName());
        graphics.text(this.font, owner, this.imageWidth - this.font.width(owner) - 5, 5, 0xFF404040, false);
        graphics.text(this.font, Component.translatable("container.inventory"), 8, 115, 0xFF404040, false);
    }
}
