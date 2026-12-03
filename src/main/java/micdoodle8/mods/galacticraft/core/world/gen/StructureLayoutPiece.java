package micdoodle8.mods.galacticraft.core.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** The layout and placement rules shared by Galacticraft's procedural structures. */
public abstract class StructureLayoutPiece
{
    protected BoundingBox boundingBox;
    private final int componentType;
    private Direction orientation;

    protected StructureLayoutPiece()
    {
        this(0);
    }

    protected StructureLayoutPiece(int componentType)
    {
        this.componentType = componentType;
    }

    public BoundingBox getBoundingBox()
    {
        return this.boundingBox;
    }

    public int getComponentType()
    {
        return this.componentType;
    }

    public Direction getCoordBaseMode()
    {
        return this.orientation;
    }

    public void setCoordBaseMode(Direction orientation)
    {
        this.orientation = orientation;
    }

    public void buildComponent(StructureLayoutPiece parent, List<StructureLayoutPiece> pieces, Random random)
    {
    }

    public abstract boolean addComponentParts(ServerLevelAccessor level, Random random, BoundingBox bounds);

    protected abstract void writeStructureToNBT(CompoundTag tag);

    protected abstract void readStructureFromNBT(CompoundTag tag, StructureTemplateManager manager);

    public static StructureLayoutPiece findIntersecting(List<StructureLayoutPiece> pieces, BoundingBox bounds)
    {
        for (StructureLayoutPiece piece : pieces)
        {
            if (piece.getBoundingBox().intersects(bounds))
            {
                return piece;
            }
        }
        return null;
    }

    protected static void configureSpawner(SpawnerBlockEntity spawner, Identifier entityId, RandomSource random)
    {
        BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).ifPresent(type -> spawner.setEntityId(type, random));
    }

    protected int getXWithOffset(int x, int z)
    {
        if (this.orientation == null)
        {
            return x;
        }
        return switch (this.orientation)
        {
            case NORTH, SOUTH -> this.boundingBox.minX() + x;
            case WEST -> this.boundingBox.maxX() - z;
            case EAST -> this.boundingBox.minX() + z;
            default -> x;
        };
    }

    protected int getYWithOffset(int y)
    {
        return this.orientation == null ? y : this.boundingBox.minY() + y;
    }

    protected int getZWithOffset(int x, int z)
    {
        if (this.orientation == null)
        {
            return z;
        }
        return switch (this.orientation)
        {
            case NORTH -> this.boundingBox.maxZ() - z;
            case SOUTH -> this.boundingBox.minZ() + z;
            case WEST, EAST -> this.boundingBox.minZ() + x;
            default -> z;
        };
    }

    protected BlockPos worldPosition(int x, int y, int z)
    {
        return new BlockPos(this.getXWithOffset(x, z), this.getYWithOffset(y), this.getZWithOffset(x, z));
    }

    protected BlockState orient(BlockState state)
    {
        if (this.orientation == Direction.SOUTH || this.orientation == Direction.WEST)
        {
            state = state.mirror(Mirror.LEFT_RIGHT);
        }
        if (this.orientation == Direction.WEST || this.orientation == Direction.EAST)
        {
            state = state.rotate(Rotation.CLOCKWISE_90);
        }
        return state;
    }

    protected void setBlockState(LevelAccessor level, BlockState state, int x, int y, int z, BoundingBox bounds)
    {
        BlockPos pos = this.worldPosition(x, y, z);
        if (bounds.isInside(pos))
        {
            level.setBlock(pos, this.orient(state), Block.UPDATE_CLIENTS);
        }
    }

    protected BlockState getBlockStateFromPos(LevelAccessor level, int x, int y, int z, BoundingBox bounds)
    {
        BlockPos pos = this.worldPosition(x, y, z);
        return bounds.isInside(pos) ? level.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    protected void fillWithBlocks(LevelAccessor level, BoundingBox bounds, int minX, int minY, int minZ,
                                  int maxX, int maxY, int maxZ, BlockState edge, BlockState interior, boolean skipAir)
    {
        for (int y = minY; y <= maxY; y++)
        {
            for (int x = minX; x <= maxX; x++)
            {
                for (int z = minZ; z <= maxZ; z++)
                {
                    if (skipAir && this.getBlockStateFromPos(level, x, y, z, bounds).isAir())
                    {
                        continue;
                    }
                    boolean boundary = x == minX || x == maxX || y == minY || y == maxY || z == minZ || z == maxZ;
                    this.setBlockState(level, boundary ? edge : interior, x, y, z, bounds);
                }
            }
        }
    }

    protected void fillWithAir(LevelAccessor level, BoundingBox bounds, int minX, int minY, int minZ, int maxX, int maxY, int maxZ)
    {
        BlockState air = Blocks.AIR.defaultBlockState();
        this.fillWithBlocks(level, bounds, minX, minY, minZ, maxX, maxY, maxZ, air, air, false);
    }

    protected void clearCurrentPositionBlocksUpwards(LevelAccessor level, int x, int y, int z, BoundingBox bounds)
    {
        BlockPos.MutableBlockPos pos = this.worldPosition(x, y, z).mutable();
        while (bounds.isInside(pos) && pos.getY() <= level.getMaxY() && !level.getBlockState(pos).isAir())
        {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            pos.move(Direction.UP);
        }
    }

    protected void replaceAirAndLiquidDownwards(LevelAccessor level, BlockState state, int x, int y, int z, BoundingBox bounds)
    {
        BlockPos.MutableBlockPos pos = this.worldPosition(x, y, z).mutable();
        while (bounds.isInside(pos) && pos.getY() > level.getMinY())
        {
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && !existing.liquid())
            {
                break;
            }
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
            pos.move(Direction.DOWN);
        }
    }
}
