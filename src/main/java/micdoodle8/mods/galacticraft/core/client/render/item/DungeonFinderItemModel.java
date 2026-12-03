/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.item;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import java.util.stream.IntStream;

import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class DungeonFinderItemModel
{
    private static final int FRAME_COUNT = 32;
    private static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "dungeonfinder");

    private DungeonFinderItemModel()
    {
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(ModelEvent.ModifyBakingResult.class, event ->
        {
            var models = event.getBakingResult().itemStackModels();
            ItemModel fallback = models.get(ID);
            if (fallback == null)
            {
                return;
            }
            ItemModel[] frames = IntStream.range(0, FRAME_COUNT)
                .mapToObj(index -> models.getOrDefault(ID.withPath("dungeonfinder/frame_" + index), fallback))
                .toArray(ItemModel[]::new);

            models.put(ID, (state, stack, resolver, context, level, owner, seed) ->
            {
                var player = Minecraft.getInstance().player;
                int frame = 0;
                if (level != null && player != null)
                {
                    var stats = GCPlayerStatsClient.get(player);
                    if (stats != null && !level.dimension().equals(Level.OVERWORLD)
                        && GalaxyRegistry.getCelestialBodyForDimension(level.dimension()) != null)
                    {
                        float heading = stats.getDungeonDirection() - player.getYRot();
                        frame = Math.floorMod((int) Math.floor(heading * FRAME_COUNT / 360.0), FRAME_COUNT);
                    }
                    else
                    {
                        frame = Math.floorMod(level.getGameTime() / 2 + seed, FRAME_COUNT);
                    }
                    state.setAnimated();
                }
                frames[frame].update(state, stack, resolver, context, level, owner, seed);
            });
        });
    }
}
