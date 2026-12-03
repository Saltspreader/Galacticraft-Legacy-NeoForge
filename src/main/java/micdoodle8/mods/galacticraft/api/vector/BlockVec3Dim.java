/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.vector;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.LogicalSide;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/* BlockVec3 is similar to galacticraft.api.vector.Vector3?
 * 
 * But for speed it uses integer arithmetic not doubles, for block coordinates
 * This reduces unnecessary type conversion between integers and doubles and back again.
 * (Minecraft block coordinates are always integers, only entity coordinates are doubles.)
 * 
 */
public class BlockVec3Dim implements Cloneable
{

    public int x;
    public int y;
    public int z;
    public int dim;

    // INVALID_VECTOR is used in cases where a null vector cannot be used
    public static final BlockVec3Dim INVALID_VECTOR = new BlockVec3Dim(-1, -1, -1, -2);

    public BlockVec3Dim()
    {
        this(0, 0, 0, 0);
    }

    public BlockVec3Dim(int x, int y, int z, int d)
    {
        this.x = x;
        this.y = y;
        this.z = z;
        this.dim = d;
    }

    public BlockVec3Dim(Entity par1)
    {
        this.x = (int) Math.floor(par1.getX());
        this.y = (int) Math.floor(par1.getY());
        this.z = (int) Math.floor(par1.getZ());
        this.dim = GCCoreUtil.getDimensionID(par1.level());
    }

    public BlockVec3Dim(BlockEntity par1)
    {
        this.x = par1.getBlockPos().getX();
        this.y = par1.getBlockPos().getY();
        this.z = par1.getBlockPos().getZ();
        this.dim = GCCoreUtil.getDimensionID(par1.getLevel());
    }

    public BlockVec3Dim(BlockPos pos, int dimensionId)
    {
        this(pos.getX(), pos.getY(), pos.getZ(), dimensionId);
    }

    /**
     * Makes a new copy of this Vector. Prevents variable referencing problems.
     */
    @Override
    public final BlockVec3Dim clone()
    {
        return new BlockVec3Dim(this.x, this.y, this.z, this.dim);
    }

    /**
     * Reads the block state, loading the chunk if necessary.
     */
    public BlockState getBlockState()
    {
        Level world = getWorldForId(this.dim);
        return world == null ? null : new BlockVec3(this.x, this.y, this.z).getBlockState(world);
    }

    /**
     * Reads the block state without loading a chunk. Unloaded chunks are represented by bedrock.
     */
    public BlockState getBlockState_noChunkLoad()
    {
        Level world = getWorldForId(this.dim);
        return world == null ? null : new BlockVec3(this.x, this.y, this.z).getBlockState_noChunkLoad(world);
    }

    public Block getBlock()
    {
        Level world = this.getWorldForId(this.dim);
        if (world == null)
            return null;
        return world.getBlockState(new BlockPos(this.x, this.y, this.z)).getBlock();
    }

    public BlockVec3Dim modifyPositionFromSide(Direction side, int amount)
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

    public BlockVec3Dim newVecSide(int side)
    {
        BlockVec3Dim vec = new BlockVec3Dim(this.x, this.y, this.z, this.dim);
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

    public BlockVec3Dim modifyPositionFromSide(Direction side)
    {
        return this.modifyPositionFromSide(side, 1);
    }

    @Override
    public int hashCode()
    {
        return (((this.z * 431 + this.x) * 379 + this.y) * 373 + this.dim) * 7;
    }

    @Override
    public boolean equals(Object o)
    {
        if (o instanceof BlockVec3Dim)
        {
            BlockVec3Dim vector = (BlockVec3Dim) o;
            return this.x == vector.x && this.y == vector.y && this.z == vector.z && this.dim == vector.dim;
        }

        return false;
    }

    @Override
    public String toString()
    {
        return "BlockVec3 " + this.dim + ":[" + this.x + "," + this.y + "," + this.z + "]";
    }

    /**
     * This will load the chunk - use getTileEntityNoLoad() if just updating
     * things if present.
     */
    public BlockEntity getTileEntity()
    {
        Level world = this.getWorldForId(this.dim);
        if (world == null)
            return null;
        return world.getBlockEntity(new BlockPos(this.x, this.y, this.z));
    }

    public BlockEntity getTileEntityNoLoad()
    {
        Level world = getWorldForId(this.dim);
        if (world == null)
            return null;
        BlockPos pos = new BlockPos(this.x, this.y, this.z);
        if (world.hasChunkAt(pos))
            return world.getBlockEntity(pos);
        return null;
    }

    public BlockState getBlockMetadata()
    {
        Level world = this.getWorldForId(this.dim);
        if (world == null)
            return null;
        return world.getBlockState(new BlockPos(this.x, this.y, this.z));
    }

    public static BlockVec3Dim readFromNBT(CompoundTag nbtCompound)
    {
        BlockVec3Dim tempVector = new BlockVec3Dim();
        tempVector.x = nbtCompound.getIntOr("x", 0);
        tempVector.y = nbtCompound.getIntOr("y", 0);
        tempVector.z = nbtCompound.getIntOr("z", 0);
        tempVector.dim = nbtCompound.getIntOr("dim", 0);
        return tempVector;
    }

    public CompoundTag writeToNBT(CompoundTag par1NBTTagCompound)
    {
        par1NBTTagCompound.putInt("x", this.x);
        par1NBTTagCompound.putInt("y", this.y);
        par1NBTTagCompound.putInt("z", this.z);
        par1NBTTagCompound.putInt("dim", this.dim);
        return par1NBTTagCompound;
    }

    public BlockVec3Dim(CompoundTag par1NBTTagCompound)
    {
        this.x = par1NBTTagCompound.getIntOr("x", 0);
        this.y = par1NBTTagCompound.getIntOr("y", 0);
        this.z = par1NBTTagCompound.getIntOr("z", 0);
        this.dim = par1NBTTagCompound.getIntOr("dim", 0);
    }

    public double getMagnitude()
    {
        return Math.sqrt(this.getMagnitudeSquared());
    }

    public int getMagnitudeSquared()
    {
        return this.x * this.x + this.y * this.y + this.z * this.z;
    }

    public void setBlock(BlockState block)
    {
        Level world = this.getWorldForId(this.dim);
        if (world == null)
            return;
        world.setBlock(new BlockPos(this.x, this.y, this.z), block, 3);
    }

    public boolean blockExists()
    {
        Level world = this.getWorldForId(this.dim);
        if (world == null)
            return false;
        return world.hasChunkAt(new BlockPos(this.x, this.y, this.z));
    }

    /**
     * It is up to the calling method to check that the dimension matches
     * 
     * @param vector
     * @return
     */
    public int distanceSquared(BlockVec3 vector)
    {
        int var2 = vector.x - this.x;
        int var4 = vector.y - this.y;
        int var6 = vector.z - this.z;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public BlockPos toBlockPos()
    {
        return new BlockPos(x, y, z);
    }

    private Level getWorldForId(int dimensionID)
    {
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.SERVER)
        {
            return WorldUtil.getWorldForDimensionServer(dimensionID);
        } else
        {
            return getWorldForIdClient(dimensionID);
        }
    }

    private Level getWorldForIdClient(int dimensionID)
    {
        Level world = Minecraft.getInstance().level;

        if (world != null && GCCoreUtil.getDimensionID(world) == dimensionID)
        {
            return world;
        }

        return null;
    }
}
