/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.event.wgen;

import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;

/**
 * Planet and moon decorators post Pre and Post on their respective buses
 * before and after decorating a chunk.
 */
public abstract class GCCoreEventPopulate extends MutableEvent
{

    public final LevelAccessor world;
    public final Random rand;
    public final BlockPos pos;

    protected GCCoreEventPopulate(LevelAccessor world, Random rand, BlockPos pos)
    {
        this.world = world;
        this.rand = rand;
        this.pos = pos;
    }

    public static final class Pre extends GCCoreEventPopulate
    {
        public static final EventBus<Pre> BUS = EventBus.create(Pre.class);

        public Pre(LevelAccessor world, Random rand, BlockPos pos)
        {
            super(world, rand, pos);
        }
    }

    public static final class Post extends GCCoreEventPopulate
    {
        public static final EventBus<Post> BUS = EventBus.create(Post.class);

        public Post(LevelAccessor world, Random rand, BlockPos pos)
        {
            super(world, rand, pos);
        }
    }
}
