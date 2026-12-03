/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import java.util.Random;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;


/**
 * Do not include this prefab class in your released mod download. <p> This is
 * a base class for World Gen such as caves. Override and generate features in
 * recursiveGenerate
 */
public abstract class MapGenBaseMeta
{

    /**
     * The number of Chunks to gen-check in any given direction.
     */
    protected int range = 8;

    /**
     * The RNG used by the MapGen classes.
     */
    protected Random rand = new Random();

    /**
     * This world object.
     */
    protected Level world;

    public void generate(Level world, int chunkX, int chunkZ, ChunkTerrain primer)
    {
        if (!(world instanceof ServerLevel level))
        {
            throw new IllegalArgumentException("Planet features can only be generated on the server");
        }

        this.world = world;
        long seed = level.getSeed();
        this.rand.setSeed(seed);
        final long r0 = this.rand.nextLong();
        final long r1 = this.rand.nextLong();

        for (int x0 = chunkX - this.range; x0 <= chunkX + this.range; ++x0)
        {
            for (int y0 = chunkZ - this.range; y0 <= chunkZ + this.range; ++y0)
            {
                final long randX = x0 * r0;
                final long randZ = y0 * r1;
                this.rand.setSeed(randX ^ randZ ^ seed);
                this.recursiveGenerate(world, x0, y0, chunkX, chunkZ, primer);
            }
        }
    }

    /**
     * Recursively called by generate() (generate) and optionally by itself.
     */
    protected void recursiveGenerate(Level world, int xChunkCoord, int zChunkCoord, int origXChunkCoord, int origZChunkCoord, ChunkTerrain primer)
    {
    }
}
