/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;


import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRace;
import micdoodle8.mods.galacticraft.core.dimension.SpaceRaceManager;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;


import org.lwjgl.sdl.SDLMouse;

/**
 * Starting with Release 4.1.0 this class will be removed and all methods
 * moved to a dedicated utility class. At this time all planned utility classes
 * will be internal and non-accessible.
 * <p>
 * <strong>ADDON DEVELOPERS THAT MAKE CALLS TO ANY METHOD IN THIS CLASS ARE ADVISED
 * TO MOVE TO THEIR OWN IMPLEMENTATIONS</strong>
 *
 */
@ForRemoval(deadline = "4.1.0")
public class ClientUtil
{

    @Deprecated
    @ReplaceWith("getClientTimeTotal()")
    public static long getMilliseconds()
    {
        return getClientTimeTotal();
    }

    public static long getClientTimeTotal()
    {
        return (long) (Minecraft.getInstance().level.getGameTime() * 66.666666666666);
    }

    public static FlagData updateFlagData(String playerName, boolean sendPacket)
    {
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(playerName);

        if (race != null)
        {
            return race.getFlagData();
        }
        if (!ClientProxyCore.flagRequestsSent.contains(playerName) && sendPacket)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_REQUEST_FLAG_DATA, GCCoreUtil.getDimensionID(Minecraft.getInstance().level), new Object[]
                {playerName}));
            ClientProxyCore.flagRequestsSent.add(playerName);
        }

        return FlagData.DEFAULT;
    }

    public static Vector3 updateTeamColor(String playerName, boolean sendPacket)
    {
        SpaceRace race = SpaceRaceManager.getSpaceRaceFromPlayer(playerName);

        if (race != null)
        {
            return race.getTeamColor();
        }
        if (!ClientProxyCore.flagRequestsSent.contains(playerName) && sendPacket)
        {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_REQUEST_FLAG_DATA, GCCoreUtil.getDimensionID(Minecraft.getInstance().level), new Object[]
                {playerName}));
            ClientProxyCore.flagRequestsSent.add(playerName);
        }

        return new Vector3(1, 1, 1);
    }

    public static boolean isKeyPressed(KeyMapping mapping)
    {
        if (mapping.isUnbound())
        {
            return false;
        }

        InputConstants.Key key = mapping.getKey();
        int code = key.getValue();
        if (key.getType() == InputConstants.Type.MOUSE)
        {
            return code >= 1 && code <= 32 && (SDLMouse.SDL_GetMouseState(null, null) & (1 << (code - 1))) != 0;
        }
        return InputConstants.isKeyDown(code);
    }

    public static void appendWrappedTooltip(String description, int width, Consumer<Component> tooltip)
    {
        for (var line : Minecraft.getInstance().font.getSplitter().splitLines(description, width, Style.EMPTY))
        {
            var component = Component.empty();
            line.visit((style, text) -> {
                component.append(Component.literal(text).withStyle(style));
                return Optional.empty();
            }, Style.EMPTY);
            tooltip.accept(component);
        }
    }

    public static float sunAngle(Level level, float partialTick)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == level && minecraft.getCameraEntity() != null)
        {
            float degrees = minecraft.gameRenderer.mainCamera().attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, partialTick);
            return WorldUtil.normalizedSunAngle(degrees);
        }
        return WorldUtil.sunAngle(level);
    }
}
