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
import net.minecraft.client.renderer.item.properties.numeric.NeedleDirectionHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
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

            var random = RandomSource.create();
            var wobble = NeedleDirectionHelper.standardWobbler(0.8F);
            models.put(ID, (state, stack, resolver, context, level, owner, seed) ->
            {
                var minecraft = Minecraft.getInstance();
                var player = minecraft == null ? null : minecraft.player;
                float rotation;
                if (player != null && owner != null && owner.asLivingEntity() == player
                    && level == player.level() && !level.dimension().equals(Level.OVERWORLD)
                    && GalaxyRegistry.getCelestialBodyForDimension(level.dimension()) != null
                    && player.getInventory().contains(candidate -> candidate == stack))
                {
                    rotation = (GCPlayerStatsClient.get(player).getDungeonDirection() - player.getYRot()) / 360F;
                }
                else
                {
                    long tick = Util.getMillis() / 50L;
                    if (wobble.shouldUpdate(tick))
                    {
                        wobble.update(tick, random.nextFloat());
                    }
                    rotation = wobble.rotation() + (seed * 1327217883) / 2147483648F;
                }
                int frame = Math.floorMod(Mth.floor(rotation * FRAME_COUNT), FRAME_COUNT);
                state.setAnimated();
                frames[frame].update(state, stack, resolver, context, level, owner, seed);
            });
        });
    }
}
