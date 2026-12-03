/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import java.util.concurrent.ThreadLocalRandom;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GuiTeleporting extends Screen
{
    private static final String[] MESSAGES = {
        "Taking one small step", "Taking one giant leap", "Prepare for entry!"
    };

    private final int targetDimensionID;

    public GuiTeleporting(int targetDimensionID)
    {
        this(targetDimensionID, Component.literal(MESSAGES[ThreadLocalRandom.current().nextInt(MESSAGES.length)]));
    }

    protected GuiTeleporting(int targetDimensionID, Component message)
    {
        super(message);
        this.targetDimensionID = targetDimensionID;
        TickHandlerClient.teleportingGui = this;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        graphics.fill(0, 0, this.width, this.height, 0xFF000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, this.height / 2, 0xFFFFFFFF);
    }

    @Override
    public void tick()
    {
        super.tick();
        var player = this.minecraft.player;
        if (player == null || this.minecraft.level == null || GCCoreUtil.getDimensionID(player.level()) != this.targetDimensionID)
        {
            return;
        }
        boolean orbit = WorldUtil.registeredSpaceStations != null
            && WorldUtil.registeredSpaceStations.containsKey(this.targetDimensionID);
        if (orbit || player.getY() < player.yo)
        {
            TickHandlerClient.teleportingGui = null;
            this.minecraft.gui.setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
}
