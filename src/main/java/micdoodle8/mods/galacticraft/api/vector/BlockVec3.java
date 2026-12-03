/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.vector;

import javax.annotation.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.CrashReport;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/* BlockVec3 is similar to galacticraft.api.vector.Vector3?
 *
 * But for speed it uses integer arithmetic not doubles, for block coordinates
 * This reduces unnecessary type conversion between integers and doubles and back again.
 * (Minecraft block coordinates are always integers, only entity coordinates are doubles.)
 *
 */
public class BlockVec3 implements Cloneable
{

    public int x;
    public int y;
    public int z;
    public int sideDoneBits = 0;
    // INVALID_VECTOR is used in cases where a null vector cannot be used
    public static final BlockVec3 INVALID_VECTOR = new BlockVec3(-1, -1, -1);

    public BlockVec3()
    {
        this(0, 0, 0);
    }

    public BlockVec3(BlockPos pos)
    {
        this(pos.getX(), pos.getY(), pos.getZ());
    }

    public BlockVec3(int x, int y, int z)
    {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public BlockVec3(Entity par1)
    {
        this.x = (int) Math.floor(par1.getX());
        this.y = (int) Math.floor(par1.getY());
        this.z = (int) Math.floor(par1.getZ());
    }

    public BlockVec3(BlockEntity par1)
    {
        this.x = par1.getBlockPos().getX();
        this.y = par1.getBlockPos().getY();
        this.z = par1.getBlockPos().getZ();
    }

    /**
     * Makes a new copy of this Vector. Prevents variable referencing problems.
     */
    @Override
    public final BlockVec3 clone()
    {
        return new BlockVec3(this.x, this.y, this.z);
    }

    public BlockPos toBlockPos()
    {
        return new BlockPos(this.x, this.y, this.z);
    }

    /**
     * Reads a valid world position, loading its chunk if necessary.
     */
    @Nullable
    public BlockState getBlockState(Level world)
    {
        BlockPos pos = this.toBlockPos();
        if (!world.isInWorldBounds(pos))
        {
            return null;
        }
        try
        {
            return world.getBlockState(pos);
        } catch (Throwable error)
        {
            throw blockLookupError(error, pos);
        }
    }

    /**
     * Reads a valid world position without a chunk load, treating an unloaded chunk as bedrock.
     */
    @Nullable
    public BlockState getBlockState_noChunkLoad(Level world)
    {
        BlockPos pos = this.toBlockPos();
        return world.isInWorldBounds(pos) ? getLoadedBlockState(world, pos) : null;
    }

    public BlockState getBlockState(BlockGetter world)
    {
        return world.getBlockState(this.toBlockPos());
    }

    /**
     * Reads an already bounded horizontal position without triggering chunk generation.
     */
    @Nullable
    public BlockState getBlockStateSafe_noChunkLoad(Level world)
    {
        BlockPos pos = this.toBlockPos();
        return world.isInsideBuildHeight(pos) ? getLoadedBlockState(world, pos) : null;
    }

    private static BlockState getLoadedBlockState(Level world, BlockPos pos)
    {
        try
        {
            LevelChunk chunk = world.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            return chunk == null ? Blocks.BEDROCK.defaultBlockState() : chunk.getBlockState(pos);
        } catch (Throwable error)
        {
            throw blockLookupError(error, pos);
        }
    }

    private static ReportedException blockLookupError(Throwable error, BlockPos pos)
    {
        CrashReport report = CrashReport.forThrowable(error, "Oxygen Sealer thread: Exception getting block type in world");
        report.addCategory("Requested block coordinates").setDetail("Location", pos);
        return new ReportedException(report);
    }

    public BlockVec3 translate(BlockVec3 par1)
    {
        this.x += par1.x;
        this.y += par1.y;
        this.z += par1.z;
        return this;
    }

    public BlockVec3 translate(int par1x, int par1y, int par1z)
    {
        this.x += par1x;
        this.y += par1y;
        this.z += par1z;
        return this;
    }

    public static BlockVec3 add(BlockVec3 par1, BlockVec3 a)
    {
        return new BlockVec3(par1.x + a.x, par1.y + a.y, par1.z + a.z);
    }

    public BlockVec3 subtract(BlockVec3 par1)
    {
        this.x -= par1.x;
        this.y -= par1.y;
        this.z -= par1.z;

        return this;
    }

    public BlockVec3 scale(int par1)
    {
        this.x *= par1;
        this.y *= par1;
        this.z *= par1;

        return this;
    }

    public BlockVec3 modifyPositionFromSide(Direction side, int amount)
    {
        switch (side.ordinal())
        {
            case 0:
                this.y -= amount;
                break;
            case 1:
                this.y += amount;
                break;
            case 2:
                this.z -= amount;
                break;
            case 3:
                this.z += amount;
                break;
            case 4:
                this.x -= amount;
                break;
            case 5:
                this.x += amount;
                break;
        }
        return this;
    }

    public BlockVec3 newVecSide(int side)
    {
        final BlockVec3 vec = new BlockVec3(this.x, this.y, this.z);
        vec.sideDoneBits = (1 << (side ^ 1)) + (side << 6);
        switch (side)
        {
            case 0:
                vec.y--;
                return vec;
            case 1:
                vec.y++;
                return vec;
            case 2:
                vec.z--;
                return vec;
            case 3:
                vec.z++;
                return vec;
            case 4:
                vec.x--;
                return vec;
            case 5:
                vec.x++;
                return vec;
        }
        return vec;
    }

    public BlockVec3 modifyPositionFromSide(Direction side)
    {
        return this.modifyPositionFromSide(side, 1);
    }

    @Override
    public int hashCode()
    {
        // Upgraded hashCode calculation from the one in VecDirPair to something
        // a bit stronger and faster
        return ((this.y * 379 + this.x) * 373 + this.z) * 7;
    }

    @Override
    public boolean equals(Object o)
    {
        if (o instanceof BlockVec3)
        {
            final BlockVec3 vector = (BlockVec3) o;
            return this.x == vector.x && this.y == vector.y && this.z == vector.z;
        }

        return false;
    }

    @Override
    public String toString()
    {
        return "[" + this.x + "," + this.y + "," + this.z + "]";
    }

    /**
     * This will load the chunk.
     *
     * @param world
     * @return TileEntity
     */
    public BlockEntity getTileEntity(BlockGetter world)
    {
        return world.getBlockEntity(new BlockPos(this.x, this.y, this.z));
    }

    /**
     * Returns the adjacent block entity when its chunk is already loaded.
     */
    @Nullable
    public BlockEntity getTileEntityOnSide(Level world, Direction side)
    {
        if (side == null)
        {
            return null;
        }
        BlockPos adjacent = this.toBlockPos().relative(side);
        return world.hasChunkAt(adjacent) ? world.getBlockEntity(adjacent) : null;
    }

    @Nullable
    public BlockEntity getTileEntityOnSide(Level world, int side)
    {
        return side < 0 || side >= 6 ? null : this.getTileEntityOnSide(world, Direction.from3DDataValue(side));
    }

    /**
     * Checks the face of the adjacent block nearest this coordinate, loading its chunk if needed.
     */
    public boolean blockOnSideHasSolidFace(Level world, int side)
    {
        if (side < 0 || side >= 6)
        {
            return false;
        }
        Direction direction = Direction.from3DDataValue(side);
        BlockPos adjacent = this.toBlockPos().relative(direction);
        return world.getBlockState(adjacent).isFaceSturdy(world, adjacent, direction.getOpposite());
    }

    @Nullable
    public Block getBlockOnSide(Level world, int side)
    {
        if (side < 0 || side >= 6)
        {
            return null;
        }
        BlockPos adjacent = this.toBlockPos().relative(Direction.from3DDataValue(side));
        return world.hasChunkAt(adjacent) ? world.getBlockState(adjacent).getBlock() : null;
    }

    public static BlockVec3 readFromNBT(CompoundTag nbtCompound)
    {
        final BlockVec3 tempVector = new BlockVec3();
        tempVector.x = nbtCompound.getIntOr("x", 0);
        tempVector.y = nbtCompound.getIntOr("y", 0);
        tempVector.z = nbtCompound.getIntOr("z", 0);
        return tempVector;
    }

    public int distanceTo(BlockVec3 vector)
    {
        int var2 = vector.x - this.x;
        int var4 = vector.y - this.y;
        int var6 = vector.z - this.z;
        return Mth.floor(Math.sqrt(var2 * var2 + var4 * var4 + var6 * var6));
    }

    public int distanceSquared(BlockVec3 vector)
    {
        int var2 = vector.x - this.x;
        int var4 = vector.y - this.y;
        int var6 = vector.z - this.z;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public CompoundTag writeToNBT(CompoundTag tag)
    {
        tag.putInt("x", this.x);
        tag.putInt("y", this.y);
        tag.putInt("z", this.z);
        return tag;
    }

    public BlockVec3(CompoundTag tag)
    {
        this.x = tag.getIntOr("x", 0);
        this.y = tag.getIntOr("y", 0);
        this.z = tag.getIntOr("z", 0);
    }

    public CompoundTag writeToNBT(CompoundTag tag, String prefix)
    {
        tag.putInt(prefix + "_x", this.x);
        tag.putInt(prefix + "_y", this.y);
        tag.putInt(prefix + "_z", this.z);
        return tag;
    }

    public static BlockVec3 readFromNBT(CompoundTag tag, String prefix)
    {
        Integer readX = tag.getIntOr(prefix + "_x", 0);
        if (readX == 0)
            return null;
        Integer readY = tag.getIntOr(prefix + "_y", 0);
        if (readY == 0)
            return null;
        Integer readZ = tag.getIntOr(prefix + "_z", 0);
        if (readZ == 0)
            return null;
        return new BlockVec3(readX, readY, readZ);
    }

    public double getMagnitude()
    {
        return Math.sqrt(this.getMagnitudeSquared());
    }

    public int getMagnitudeSquared()
    {
        return this.x * this.x + this.y * this.y + this.z * this.z;
    }

    public void setBlock(Level worldObj, BlockState block)
    {
        worldObj.setBlock(new BlockPos(x, y, z), block, 3);
    }

    public boolean blockExists(Level world)
    {
        return world.hasChunkAt(this.toBlockPos());
    }

    public void setSideDone(int side)
    {
        this.sideDoneBits |= 1 << side;
    }

    public BlockEntity getTileEntityForce(Level world)
    {
        return world.getBlockEntity(this.toBlockPos());
    }

    public Vector3 midPoint()
    {
        return new Vector3(this.x + 0.5, this.y + 0.5, this.z + 0.5);
    }
}
