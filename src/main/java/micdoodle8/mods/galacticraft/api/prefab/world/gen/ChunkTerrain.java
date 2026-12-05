package micdoodle8.mods.galacticraft.api.prefab.world.gen;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;

/** Provides local coordinates for Galacticraft's terrain and cave algorithms. */
public final class ChunkTerrain
{
    private final ChunkAccess chunk;
    private final BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();
    private final int minX;
    private final int minZ;

    public ChunkTerrain(Level level, int chunkX, int chunkZ)
    {
        this(new ProtoChunk(new ChunkPos(chunkX, chunkZ), UpgradeData.EMPTY, level, level.palettedContainerFactory(), null));
    }

    public ChunkTerrain(ChunkAccess chunk)
    {
        this.chunk = chunk;
        ChunkPos pos = chunk.getPos();
        this.minX = pos.getMinBlockX();
        this.minZ = pos.getMinBlockZ();
    }

    public BlockState getBlockState(int x, int y, int z)
    {
        if (!this.contains(x, y, z))
        {
            return Blocks.AIR.defaultBlockState();
        }
        return this.chunk.getBlockState(this.position.set(this.minX + x, y, this.minZ + z));
    }

    public void setBlockState(int x, int y, int z, BlockState state)
    {
        if (this.contains(x, y, z))
        {
            this.chunk.setBlockState(this.position.set(this.minX + x, y, this.minZ + z), state, Block.UPDATE_NONE);
        }
    }

    public void markPosForPostProcessing(int x, int y, int z)
    {
        if (this.contains(x, y, z))
        {
            this.chunk.markPosForPostProcessing(this.position.set(this.minX + x, y, this.minZ + z));
        }
    }

    public LevelChunk finish(Level level)
    {
        if (!(level instanceof ServerLevel serverLevel) || !(this.chunk instanceof ProtoChunk protoChunk))
        {
            throw new IllegalArgumentException("Planet terrain can only be generated on the server");
        }

        protoChunk.fillBiomesFromNoise(serverLevel::getUncachedNoiseBiome);
        LevelChunk result = new LevelChunk(serverLevel, protoChunk, null);
        result.initializeLightSources();
        return result;
    }

    private boolean contains(int x, int y, int z)
    {
        return x >= 0 && x < 16 && z >= 0 && z < 16 && !this.chunk.isOutsideBuildHeight(y);
    }
}
