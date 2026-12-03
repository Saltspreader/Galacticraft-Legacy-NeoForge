/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import java.util.List;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.element.GuiElementGradientButton;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

public class GuiJoinSpaceRace extends Screen
{
    private final LocalPlayer player;
    private final SpaceRace race;
    private final boolean hasInvite;
    private int panelTicks;

    public GuiJoinSpaceRace(LocalPlayer player)
    {
        super(Component.translatable("gui.space_race.join.title.name"));
        this.player = player;
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        SpaceRace invitation = SpaceRaceManager.getSpaceRaceFromID(stats.getSpaceRaceInviteTeamID());
        this.hasInvite = invitation != null;
        this.race = this.hasInvite ? invitation : new SpaceRace(List.of(PlayerUtil.getName(player)),
                SpaceRace.DEFAULT_NAME, new FlagData(48, 32), new Vector3(1, 1, 1));
    }

    @Override
    protected void init()
    {
        int flagTop = this.flagTop();
        int joinWidth = this.width * 3 / 8;
        this.addRenderableWidget(new GuiElementGradientButton(this.width / 6 + 15, this.height / 4 - 15,
                50, 15, GCCoreUtil.translate("gui.space_race.create.close.name"), this::onClose));
        var join = this.addRenderableWidget(new GuiElementGradientButton(this.width / 2 - joinWidth / 2, flagTop + 118,
                joinWidth, 20, GCCoreUtil.translateWithFormat("gui.space_race.join.name", this.race.getTeamName()), this::joinRace));
        join.active = this.hasInvite;
    }

    private void joinRace()
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_ADD_RACE_PLAYER,
                GCCoreUtil.getDimensionID(this.player.level()), new Object[]{PlayerUtil.getName(this.player), this.race.getSpaceRaceID()}));
        this.onClose();
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.panelTicks * 14 < Math.max(this.width, this.height) / 3)
        {
            this.panelTicks++;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int scaleX = Math.min(this.panelTicks * 14, this.width / 3);
        int scaleY = Math.min(this.panelTicks * 14, this.height / 3);
        graphics.fillGradient(this.width / 2 - scaleX, this.height / 2 - scaleY,
                this.width / 2 + scaleX, this.height / 2 + scaleY, -1072689136, -804253680);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        int center = this.width / 2;
        int top = this.flagTop();
        graphics.centeredText(this.font, this.title, center, top - 25, -1);
        drawFlag(graphics, this.race.getFlagData(), center - 38, top, 76, 50);
        graphics.centeredText(this.font, this.race.getTeamName(), center, top + 63, 0xFF649614);
        List<String> members = this.race.getPlayerNames();
        if (!members.isEmpty())
        {
            graphics.centeredText(this.font, GCCoreUtil.translate("gui.space_race.join.owner.name") + ": " + members.getFirst(),
                    center, top + 83, 0xFF969696);
        }
        graphics.centeredText(this.font, GCCoreUtil.translateWithFormat("gui.space_race.join.member_count.name", members.size()),
                center, top + 98, 0xFF969696);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    static void drawFlag(GuiGraphicsExtractor graphics, FlagData flag, int left, int top, int width, int height)
    {
        for (int y = 0; y < flag.getHeight(); y++)
        {
            int y0 = top + y * height / flag.getHeight();
            int y1 = top + (y + 1) * height / flag.getHeight();
            for (int x = 0; x < flag.getWidth(); x++)
            {
                Vector3 pixel = flag.getColorAt(x, y);
                int color = ARGB.colorFromFloat(1F, pixel.floatX(), pixel.floatY(), pixel.floatZ());
                graphics.fill(left + x * width / flag.getWidth(), y0, left + (x + 1) * width / flag.getWidth(), y1, color);
            }
        }

    }

    private int flagTop()
    {
        return this.height / 6 + 10;
    }
}
