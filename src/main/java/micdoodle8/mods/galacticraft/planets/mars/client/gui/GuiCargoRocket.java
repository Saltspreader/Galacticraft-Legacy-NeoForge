/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase.EnumLaunchPhase;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiRocketInventory;
import micdoodle8.mods.galacticraft.core.inventory.ContainerRocketInventory;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GuiCargoRocket extends GuiRocketInventory
{
    private static final int LABEL_COLOR = 0xFF404040;

    private final EntityCargoRocket rocket;
    private Button launchButton;

    public GuiCargoRocket(ContainerRocketInventory menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title);
        this.rocket = menu.getCargoRocket();
    }

    @Override
    protected void init()
    {
        super.init();
        this.launchButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.message.launch.name"), button ->
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_CARGO_ROCKET_STATUS,
                GCCoreUtil.getDimensionID(this.rocket.level()), new Object[]{this.rocket.getId(), 0})))
            .bounds(this.leftPos + 116, this.topPos + 26, 50, 20).build());
        this.launchButton.active = this.isUnignited();
    }

    @Override
    protected void containerTick()
    {
        super.containerTick();
        this.launchButton.active = this.isUnignited();
        if (this.rocket.statusValid && this.rocket.statusMessageCooldown > 0 && this.rocket.statusMessageCooldown < 4)
        {
            this.onClose();
        }
    }

    private boolean isUnignited()
    {
        return this.rocket.launchPhase == EnumLaunchPhase.UNIGNITED.ordinal();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        super.extractLabels(graphics, mouseX, mouseY);
        graphics.centeredText(this.font, Component.translatable("gui.message.status.name").append(":"), 40, 9, LABEL_COLOR);

        if (this.rocket.statusMessageCooldown > 0 && this.rocket.statusMessage != null)
        {
            int y = 18;
            for (String line : this.rocket.statusMessage.split("#"))
            {
                graphics.centeredText(this.font, this.rocket.statusColour + line, 35, y, LABEL_COLOR);
                y += 9;
            }
        }
        else
        {
            String status = this.isUnignited() ? "gui.cargorocket.status.waiting." : "gui.cargorocket.status.launched.";
            graphics.centeredText(this.font, Component.translatable(status + "0"), 35, 18, 0xFFFFFF55);
            graphics.centeredText(this.font, Component.translatable(status + "1"), 35, 27, 0xFFFFFF55);
        }
    }
}
