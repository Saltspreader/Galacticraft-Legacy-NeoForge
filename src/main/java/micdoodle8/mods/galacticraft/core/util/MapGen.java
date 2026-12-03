/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import org.apache.commons.io.FileUtils;

public class MapGen implements Runnable
{

    public static boolean disabled;

    public boolean mapNeedsCalculating = false;
    public AtomicBoolean finishedCalculating;
    private AtomicBoolean paused;
    private AtomicBoolean aborted;

    private AtomicInteger progressX;
    private int progressZ;
    private int biomeMapX;
    private int biomeMapZ;
    private int biomeMap0;
    private int biomeMapCx;
    private int biomeMapCz;
    private final int biomeMapFactor;
    private int imagefactor;

    public File biomeMapFile;
    private byte[] biomeAndHeightArray;
    private int biomeMapSizeX;
    private int biomeMapSizeZ;
    private ChunkGenerator generator;
    private RandomState randomState;
    private BiomeResolver biomes;
    private ServerLevel world;

    public MapGen(Level worldIn, int sx, int sz, int cx, int cz, int scale, File file)
    {
        this.biomeMapFactor = scale;
        if (MapGen.disabled || !(worldIn instanceof ServerLevel server))
        {
            this.mapNeedsCalculating = false;
            return;
        }
        this.biomeMapSizeX = sx;
        this.biomeMapSizeZ = sz;
        int progress = this.checkProgress(file);
        if (progress < 0)
        {
            this.mapNeedsCalculating = false;
            return;
        }
        this.mapNeedsCalculating = true;

        this.finishedCalculating = new AtomicBoolean();
        this.paused = new AtomicBoolean();
        this.aborted = new AtomicBoolean();

        this.biomeMapCx = cx >> 4;
        this.biomeMapCz = cz >> 4;
        this.biomeMapFile = file;
        this.imagefactor = 16 / biomeMapFactor;
        if (this.imagefactor < 1)
        {
            this.imagefactor = 1;
        }
        int limitX = biomeMapSizeX * biomeMapFactor / 32;
        int limitZ = biomeMapSizeZ * biomeMapFactor / 32;
        this.biomeMap0 = -limitZ;
        this.biomeMapX = -limitX;
        this.biomeMapZ = this.biomeMap0;
        this.progressX = new AtomicInteger();
        this.progressZ = 0;
        this.world = server;
        this.generator = server.getChunkSource().getGenerator();
        this.randomState = server.getChunkSource().randomState();
        this.biomes = this.generator.getBiomeSource().createUncachedResolver(this.randomState);

        GalacticraftCore.logger.debug("Starting map generation " + file.getName() + " top left " + ((biomeMapCx - limitX) * 16) + "," + ((biomeMapCz - limitZ) * 16));
        if (progress > 0)
        {
            this.resumeProgress(progress);
        }
    }

    /**
     * Returns -1 if the map file saved by the server on disk is already
     * complete. Returns 0 if a new file is needed Returns >0 if an existing
     * file is in progress (in this case, initialises biomeAndHeightArray and
     * smaller arrays to match that existing file.
     */
    private int checkProgress(File file)
    {
        if (!file.exists())
            return 0;

        if (file.length() != biomeMapSizeX * biomeMapSizeZ * 2)
        {
            return 0;
        }

        int progress = 0;
        if (file.getName().equals("Overworld" + MapUtil.OVERWORLD_LARGEMAP_WIDTH + ".bin"))
        {
            int len = (int) file.length();
            FileChannel fc;
            try
            {
                fc = (FileChannel.open(file.toPath()));
                fc.position(len - 8);
                byte[] flagdata = new byte[8];
                ByteBuffer databuff = ByteBuffer.wrap(flagdata);
                fc.read(databuff);
                if (testFlag(flagdata))
                {
                    databuff.order(ByteOrder.BIG_ENDIAN);
                    databuff.position(0);
                    progress = databuff.getInt();
                } else
                {
                    // No progress flag data, therefore the file must be
                    // complete
                    return -1;
                }
                fc.close();
            } catch (IOException e)
            {
                e.printStackTrace();
            }

            if (progress > 0 && progress <= biomeMapSizeX - imagefactor)
            {
                try
                {
                    this.biomeAndHeightArray = FileUtils.readFileToByteArray(file);
                    return progress;
                } catch (IOException e)
                {
                    e.printStackTrace();
                    this.biomeAndHeightArray = null;
                }
            }

            return 0;
        }

        // Smaller files are always complete, if present and name and size match
        return -1;
    }

    @Override
    public void run()
    {
        // Allow some time for the pause on any other map gen thread to become
        // effective
        try
        {
            Thread.sleep(90);
        } catch (InterruptedException e)
        {
        }

        // Generate this map from start to finish within the thread
        while (!this.aborted.get())
        {
            if (this.paused.get())
            {
                try
                {
                    // Sleep for a bit, next time around maybe will not be
                    // paused?
                    Thread.sleep(1211);
                } catch (InterruptedException e)
                {
                }
            } else
            {
                // Do the actual work of the thread
                if (this.BiomeMapOneTick())
                {
                    break; // finished!
                }
            }
        }

        this.finishedCalculating.set(true);
    }

    public void pause()
    {
        this.paused.set(true);
    }

    public void resume()
    {
        this.paused.set(false);
    }

    public void abort()
    {
        this.aborted.set(true);
    }

    private void flagProgress()
    {
        int progX = this.progressX.get();
        if (progX > biomeMapSizeX - imagefactor)
            return;

        GalacticraftCore.logger.debug("Saving partial map image progress " + progX);
        int offset = this.biomeAndHeightArray.length;
        this.biomeAndHeightArray[offset - 1] = (byte) 0xFE;
        this.biomeAndHeightArray[offset - 2] = (byte) 0x06;
        this.biomeAndHeightArray[offset - 3] = (byte) 0x03;
        this.biomeAndHeightArray[offset - 4] = (byte) 0x0E;
        this.biomeAndHeightArray[offset - 5] = (byte) (progX & 0xFF);
        this.biomeAndHeightArray[offset - 6] = (byte) (progX >> 8 & 0xFF);
        this.biomeAndHeightArray[offset - 7] = (byte) (progX >> 16 & 0xFF);
        this.biomeAndHeightArray[offset - 8] = (byte) (progX >> 24 & 0xFF);
    }

    public static boolean testFlag(byte[] bb)
    {
        return (bb[7] & 0xFF) == 0xFE && bb[6] == 0x06 && bb[5] == 0x03 && bb[4] == 0x0E;
    }

    private void resumeProgress(int progress)
    {
        int multifactor = biomeMapFactor >> 4;
        if (multifactor < 1)
        {
            multifactor = 1;
        }
        int progCount = progress / imagefactor;

        progressX.set(progress);
        biomeMapX = multifactor * progCount - (biomeMapSizeX * biomeMapFactor / 32);
        if (biomeMapX > -biomeMap0 * 4)
        {
            biomeMapX += biomeMap0 * 8;
        }
    }

    /**
     * This is outside the multithreaded portion of the code This should be
     * called after the finishedCalculating flag is set.
     */
    public void writeOutputFile(boolean sendToClientImmediately)
    {
        if (this.biomeAndHeightArray == null)
            return;

        if (!this.aborted.get()) // It should be error-free if it wasn't aborted
        {
            try
            {
                if (!this.biomeMapFile.exists() || (this.biomeMapFile.canWrite() && this.biomeMapFile.canRead()))
                {
                    this.flagProgress();
                    FileUtils.writeByteArrayToFile(this.biomeMapFile, this.biomeAndHeightArray);
                }
            } catch (IOException ex)
            {
                ex.printStackTrace();
            }

            if (sendToClientImmediately)
            {
                MapUtil.sendMapPacketToAll(this.biomeMapCx << 4, this.biomeMapCz << 4, this.biomeAndHeightArray);
            }
        }

        this.biomeAndHeightArray = null;
    }

    /*
     * Return false while there are further ticks to carry out Return true when
     * completed
     */
    public boolean BiomeMapOneTick()
    {
        if (this.biomeAndHeightArray == null)
        {
            this.biomeAndHeightArray = new byte[biomeMapSizeX * biomeMapSizeZ * 2];
        }
        int multifactor = biomeMapFactor >> 4;
        if (multifactor < 1)
        {
            multifactor = 1;
        }
        int progX = this.progressX.get();
        try
        {
            biomeMapOneChunk(biomeMapCx + biomeMapX, biomeMapCz + biomeMapZ, progX, progressZ);
        } catch (Exception e)
        {
            GalacticraftCore.logger.error("Galacticraft background map image generator hit an error (probably a mod conflict?)");
            GalacticraftCore.logger.error("--> Please report this at https://github.com/micdoodle8/Galacticraft/issues/2544 <--");
            e.printStackTrace();
            MapGen.disabled = true;
            this.aborted.set(true);
            return true;
        }
        biomeMapZ += multifactor;
        progressZ += imagefactor;
        if (progressZ > biomeMapSizeZ - imagefactor)
        {
            progressZ = 0;
//            if (progX % 3 == 0)
//            {
//                System.out.println("Finished map column " + progX + " at " + (biomeMapCx + biomeMapX) + "," + (biomeMapCz + biomeMapZ));
//            }
            this.progressX.set(progX + imagefactor);
            biomeMapZ = biomeMap0;
            biomeMapX += multifactor;
            if (biomeMapX > -biomeMap0 * 4)
            {
                biomeMapX += biomeMap0 * 8;
            }
            return progX > biomeMapSizeX - imagefactor - imagefactor;
        }
        return false;
    }

    private void biomeMapOneChunk(int chunkX, int chunkZ, int imageX, int imageZ)
    {
        int stride = this.biomeMapFactor;
        for (int x = 0; x < this.imagefactor; x++)
        {
            for (int z = 0; z < this.imagefactor; z++)
            {
                int blockX = (chunkX << 4) + x * stride + stride / 2;
                int blockZ = (chunkZ << 4) + z * stride + stride / 2;
                int height = this.generator.getBaseHeight(blockX, blockZ, Heightmap.Types.WORLD_SURFACE_WG,
                    this.world, this.randomState);
                var biome = this.biomes.getNoiseBiome(QuartPos.fromBlock(blockX),
                    QuartPos.fromBlock(height), QuartPos.fromBlock(blockZ));
                int index = ((imageX + x) * this.biomeMapSizeZ + imageZ + z) * 2;
                this.biomeAndHeightArray[index] = (byte) paletteIndex(biome);
                this.biomeAndHeightArray[index + 1] = (byte) Mth.clamp(height, 0, 255);
            }
        }
    }

    private static int paletteIndex(Holder<Biome> biome)
    {
        if (biome.is(Biomes.FROZEN_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN)) return 10;
        if (biome.is(BiomeTags.IS_DEEP_OCEAN)) return 24;
        if (biome.is(BiomeTags.IS_OCEAN)) return 0;
        if (biome.is(Biomes.FROZEN_RIVER)) return 11;
        if (biome.is(BiomeTags.IS_RIVER)) return 7;
        if (biome.is(Biomes.DESERT)) return 2;
        if (biome.is(Biomes.SNOWY_BEACH)) return 26;
        if (biome.is(Biomes.STONY_SHORE)) return 25;
        if (biome.is(BiomeTags.IS_BEACH)) return 16;
        if (biome.is(BiomeTags.IS_BADLANDS)) return 37;
        if (biome.is(BiomeTags.IS_JUNGLE)) return 21;
        if (biome.is(BiomeTags.IS_SAVANNA)) return 35;
        if (biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP)) return 6;
        if (biome.is(Biomes.DARK_FOREST)) return 29;
        if (biome.is(Biomes.BIRCH_FOREST) || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST)) return 27;
        if (biome.is(Biomes.SNOWY_TAIGA)) return 30;
        if (biome.is(BiomeTags.IS_TAIGA)) return 5;
        if (biome.is(Biomes.SNOWY_PLAINS) || biome.is(Biomes.ICE_SPIKES) || biome.is(Biomes.SNOWY_SLOPES)) return 12;
        if (biome.is(BiomeTags.IS_MOUNTAIN)) return 3;
        if (biome.is(Biomes.MUSHROOM_FIELDS)) return 14;
        return biome.is(BiomeTags.IS_FOREST) ? 4 : 1;
    }
}
