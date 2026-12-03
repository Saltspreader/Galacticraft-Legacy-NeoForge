/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.EntityTier1Rocket;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class OverlayRocket
{
    public static void register()
    {
        GalacticraftRegistry.registerRocketGui(Level.OVERWORLD, texture(Constants.MOD_ID_CORE, "overworld"));
        GalacticraftRegistry.registerRocketGui(dimension(Constants.MOD_ID_CORE, "moon"), texture(Constants.MOD_ID_CORE, "moon"));
        GalacticraftRegistry.registerRocketGui(dimension(Constants.MOD_ID_PLANETS, "mars"), texture(Constants.MOD_ID_PLANETS, "mars"));
        GalacticraftRegistry.registerRocketGui(dimension(Constants.MOD_ID_PLANETS, "venus"), texture(Constants.MOD_ID_PLANETS, "venus"));
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "rocket_altitude"), OverlayRocket::extractHud));
    }

    private static ResourceKey<Level> dimension(String namespace, String name)
    {
        return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(namespace, name));
    }

    private static Identifier texture(String namespace, String name)
    {
        return Identifier.fromNamespaceAndPath(namespace, "textures/gui/" + name + "_rocket_gui.png");
    }

    private static void extractHud(GuiGraphicsExtractor graphics, DeltaTracker delta)
    {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.gui.screen() != null || minecraft.gui.hud.isHidden()
            || minecraft.options.getCameraType().isFirstPerson()
            || !(player.getVehicle() instanceof EntitySpaceshipBase rocket))
        {
            return;
        }

        Identifier background = rocket.getSpaceshipGui();
        if (background == null)
        {
            return;
        }

        int trackTop = graphics.guiHeight() / 2 - 85;
        graphics.blit(RenderPipelines.GUI_TEXTURED, background, 0, trackTop,
                0, 0, 13, 157, 20, 242, 20, 242);
        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        double altitude = Mth.lerp(partialTick, rocket.yo, rocket.getY());
        int marker = Mth.clamp(graphics.guiHeight() / 2 + 60 - Mth.floor(altitude / 10.5),
                trackTop + 10, trackTop + 148);

        var dispatcher = minecraft.getEntityRenderDispatcher();
        if (dispatcher.getRenderer(rocket) != null)
        {
            var state = dispatcher.extractEntity(rocket, partialTick);
            state.nameTag = null;
            state.shadowPieces.clear();
            graphics.entity(state, 5, new Vector3f(), new Quaternionf().rotationX((float) Math.PI).rotateY((float) Math.PI / 2),
                    null, 0, marker - 4, 13, marker + 14);
        }

        Identifier skin = player.getSkin().body().texturePath();
        int headY = marker - (rocket instanceof EntityTier1Rocket ? 7 : 12);
        graphics.blit(RenderPipelines.GUI_TEXTURED, skin, 2, headY, 8, 8, 8, 8, 64, 64);
        graphics.blit(RenderPipelines.GUI_TEXTURED, skin, 2, headY, 40, 8, 8, 8, 64, 64);
    }
}
