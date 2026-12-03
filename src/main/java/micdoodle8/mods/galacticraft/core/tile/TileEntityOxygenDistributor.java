/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.block.IOxygenReliantBlock;
import micdoodle8.mods.galacticraft.api.item.IItemOxygenSupply;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.blocks.BlockOxygenDistributor;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.entities.IBubbleProviderColored;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

import io.netty.buffer.ByteBuf;

public class TileEntityOxygenDistributor extends TileEntityOxygen implements IBubbleProviderColored
{

    public boolean active;
    public boolean lastActive;

    public static HashSet<BlockVec3Dim> loadedTiles = new HashSet<>();
    public float bubbleSize;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean shouldRenderBubble = true;

    public TileEntityOxygenDistributor(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.OXYGEN_DISTRIBUTOR.get(), pos, state, "container.oxygendistributor.name", 6000, 8);
//        this.oxygenBubble = null;
        this.inventory = NonNullList.withSize(2, ItemStack.EMPTY);
    }

    @Override
    public void onLoad()
    {
        if (!this.getLevel().isClientSide())
            TileEntityOxygenDistributor.loadedTiles.add(new BlockVec3Dim(this));
    }

    @Override
    public void onChunkUnloaded()
    {
        if (!this.getLevel().isClientSide())
            TileEntityOxygenDistributor.loadedTiles.remove(new BlockVec3Dim(this));
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved()
    {
        if (!this.getLevel().isClientSide())
        {
            int bubbleR = Mth.ceil(bubbleSize);
            int bubbleR2 = (int) (bubbleSize * bubbleSize);
            final int xMin = this.getBlockPos().getX() - bubbleR;
            final int xMax = this.getBlockPos().getX() + bubbleR;
            final int yMin = this.getBlockPos().getY() - bubbleR;
            final int yMax = this.getBlockPos().getY() + bubbleR;
            final int zMin = this.getBlockPos().getZ() - bubbleR;
            final int zMax = this.getBlockPos().getZ() + bubbleR;
            for (int x = xMin; x < xMax; x++)
            {
                for (int z = zMin; z < zMax; z++)
                {
                    // Doing y as the inner loop allows BlockVec3 to cache the
                    // chunks more efficiently
                    for (int y = yMin; y < yMax; y++)
                    {
                        BlockState state = new BlockVec3(x, y, z).getBlockState(this.getLevel());

                        if (state != null && state.getBlock() instanceof IOxygenReliantBlock && this.getDistanceFromServer(x, y, z) <= bubbleR2)
                        {
                            this.getLevel().scheduleTick(new BlockPos(x, y, z), state.getBlock(), 0);
                        }
                    }
                }
            }
//        	this.oxygenBubble.discard();
            TileEntityOxygenDistributor.loadedTiles.remove(new BlockVec3Dim(this));
        }

        super.setRemoved();
    }

    @Override
    public double getPacketRange()
    {
        return 64.0F;
    }

    @Override
    public void addExtraNetworkedData(List<Object> networkedList)
    {
        if (!this.getLevel().isClientSide() && !this.isRemoved())
        {
//            networkedList.add(this.oxygenBubble != null);
//            if (this.oxygenBubble != null)
//            {
//                networkedList.add(this.oxygenBubble.getId());
//            }
            if (this.getLevel().getServer().isDedicatedServer())
            {
                networkedList.add(loadedTiles.size());
                // TODO: Limit this to ones in the same dimension as this tile?
                for (BlockVec3Dim distributor : loadedTiles)
                {
                    if (distributor == null)
                    {
                        networkedList.add(-1);
                        networkedList.add(-1);
                        networkedList.add(-1);
                        networkedList.add(-1);
                    } else
                    {
                        networkedList.add(distributor.x);
                        networkedList.add(distributor.y);
                        networkedList.add(distributor.z);
                        networkedList.add(distributor.dim);
                    }
                }
            } else
            // Signal integrated server, do not clear loadedTiles
            {
                networkedList.add(-1);
            }
            networkedList.add(this.bubbleSize);
        }
    }

    @Override
    public AABB getRenderBoundingBox()
    {
        return new AABB(this.getBlockPos().getX() - this.bubbleSize, this.getBlockPos().getY() - this.bubbleSize, this.getBlockPos().getZ() - this.bubbleSize, this.getBlockPos().getX() + this.bubbleSize,
            this.getBlockPos().getY() + this.bubbleSize, this.getBlockPos().getZ() + this.bubbleSize);
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public void readExtraNetworkedData(ByteBuf dataStream)
    {
        if (this.getLevel().isClientSide())
        {
//            if (dataStream.readBoolean())
//            {
//                this.oxygenBubble = (EntityBubble) worldObj.getEntity(dataStream.readInt());
//            }
            int size = dataStream.readInt();
            if (size >= 0)
            {
                loadedTiles.clear();
                for (int i = 0; i < size; ++i)
                {
                    int i1 = dataStream.readInt();
                    int i2 = dataStream.readInt();
                    int i3 = dataStream.readInt();
                    int i4 = dataStream.readInt();
                    if (i1 == -1 && i2 == -1 && i3 == -1 && i4 == -1)
                    {
                        continue;
                    }
                    loadedTiles.add(new BlockVec3Dim(i1, i2, i3, i4));
                }
            }
            this.bubbleSize = dataStream.readFloat();
        }
    }

    public int getDistanceFromServer(int par1, int par3, int par5)
    {
        final int d3 = this.getBlockPos().getX() - par1;
        final int d4 = this.getBlockPos().getY() - par3;
        final int d5 = this.getBlockPos().getZ() - par5;
        return d3 * d3 + d4 * d4 + d5 * d5;
    }

    @Override
    public void update()
    {
        if (!this.getLevel().isClientSide())
        {
            ItemStack oxygenItemStack = this.getItem(1);
            if (oxygenItemStack != null && oxygenItemStack.getItem() instanceof IItemOxygenSupply)
            {
                IItemOxygenSupply oxygenItem = (IItemOxygenSupply) oxygenItemStack.getItem();
                int oxygenDraw = (int) Math.floor(Math.min(this.oxygenPerTick * 2.5F, this.getMaxOxygenStored() - this.getOxygenStored()));
                this.setOxygenStored(getOxygenStored() + oxygenItem.discharge(oxygenItemStack, oxygenDraw));
                if (this.getOxygenStored() > this.getMaxOxygenStored())
                {
                    this.setOxygenStored(this.getOxygenStored());
                }
            }
        }

        super.update();

        if (!this.getLevel().isClientSide())
        {
            if (this.getEnergyStoredGC() > 0.0F && this.hasEnoughEnergyToRun && this.getOxygenStored() > this.oxygenPerTick)
            {
                this.bubbleSize += 0.01F;
            } else
            {
                this.bubbleSize -= 0.1F;
            }

            this.bubbleSize = Math.min(Math.max(this.bubbleSize, 0.0F), 10.0F);
        }

//        if (!hasValidBubble && !this.world.isClientSide() && (this.oxygenBubble == null || this.ticks < 25))
//        {
//            //Check it's a world without a breathable atmosphere
//        	if (this.oxygenBubble == null && this.world.provider instanceof IGalacticraftWorldProvider && !((IGalacticraftWorldProvider)this.world.provider).hasBreathableAtmosphere())
//            {
//                this.oxygenBubble = new EntityBubble(this.world, new Vector3(this), this);
//                this.hasValidBubble = true;
//                this.world.addFreshEntity(this.oxygenBubble);
//            }
//        }

        if (!this.getLevel().isClientSide())
        {
            this.active = bubbleSize >= 1 && this.hasEnoughEnergyToRun && this.getOxygenStored() > this.oxygenPerTick;

            if (this.ticks % (this.active ? 20 : 4) == 0)
            {
                double size = bubbleSize;
                int bubbleR = Mth.floor(size) + 4;
                int bubbleR2 = (int) (size * size);
                for (int x = this.getBlockPos().getX() - bubbleR; x <= this.getBlockPos().getX() + bubbleR; x++)
                {
                    for (int y = this.getBlockPos().getY() - bubbleR; y <= this.getBlockPos().getY() + bubbleR; y++)
                    {
                        for (int z = this.getBlockPos().getZ() - bubbleR; z <= this.getBlockPos().getZ() + bubbleR; z++)
                        {
                            BlockPos pos = new BlockPos(x, y, z);
                            BlockState state = this.getLevel().getBlockState(pos);
                            Block block = state.getBlock();

                            if (block instanceof IOxygenReliantBlock)
                            {
                                if (this.getDistanceFromServer(x, y, z) <= bubbleR2)
                                {
                                    ((IOxygenReliantBlock) block).onOxygenAdded(this.getLevel(), pos, state);
                                } else
                                {
                                    // Do not necessarily extinguish it - it
                                    // might be inside another oxygen system
                                    this.getLevel().scheduleTick(pos, block, 0);
                                }
                            }
                        }
                    }
                }
            }
        }

        this.lastActive = this.active;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        if (nbt.read("bubbleVisible", ExtraCodecs.NBT).isPresent())
        {
            this.setBubbleVisible(nbt.getBooleanOr("bubbleVisible", false));
        }

        if (nbt.read("bubbleSize", ExtraCodecs.NBT).isPresent())
        {
            this.bubbleSize = nbt.getFloatOr("bubbleSize", 0.0F);
        }
//        this.hasValidBubble = nbt.getBoolean("hasValidBubble");
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        nbt.putBoolean("bubbleVisible", this.shouldRenderBubble);
        nbt.putFloat("bubbleSize", this.bubbleSize);
//        nbt.setBoolean("hasValidBubble", this.hasValidBubble);
    }

    // ISidedInventory Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (this.canPlaceItem(slotID, itemstack))
        {
            switch (slotID)
            {
                case 0:
                    return ItemElectricBase.isElectricItemCharged(itemstack);
                case 1:
                    return GCItemData.variant(itemstack) < itemstack.getMaxDamage();
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        switch (slotID)
        {
            case 0:
                return ItemElectricBase.isElectricItemEmpty(itemstack);
            case 1:
                return FluidUtil.isEmptyContainer(itemstack);
            default:
                return false;
        }
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        if (itemstack.isEmpty())
        {
            return false;
        }
        if (slotID == 0)
        {
            return ItemElectricBase.isElectricItem(itemstack);
        }
        if (slotID == 1)
        {
            return itemstack.getItem() instanceof IItemOxygenSupply;
        }
        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return this.getOxygenStored() > this.oxygenPerTick;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockOxygenDistributor)
        {
            return state.getValue(BlockOxygenDistributor.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return byIndex().getClockWise();
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.getItem(0);
    }

    @Override
    public boolean shouldUseOxygen()
    {
        return this.hasEnoughEnergyToRun;
    }

    @Override
    public EnumSet<Direction> getOxygenInputDirections()
    {
        return EnumSet.of(this.getElectricInputDirection().getOpposite());
    }

    @Override
    public EnumSet<Direction> getOxygenOutputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

//    @Override
//    public IBubble getBubble()
//    {
//        return this.oxygenBubble;
//    }

    public boolean inBubble(double pX, double pY, double pZ)
    {
        double r = bubbleSize;
        r *= r;
        double d3 = this.getBlockPos().getX() + 0.5D - pX;
        d3 *= d3;
        if (d3 > r)
        {
            return false;
        }
        double d4 = this.getBlockPos().getZ() + 0.5D - pZ;
        d4 *= d4;
        if (d3 + d4 > r)
        {
            return false;
        }
        double d5 = this.getBlockPos().getY() + 0.5D - pY;
        return d3 + d4 + d5 * d5 < r;
    }

    @Override
    public void setBubbleVisible(boolean shouldRender)
    {
        this.shouldRenderBubble = shouldRender;
//        this.oxygenBubble.setShouldRender(shouldRender);
    }

    @Override
    public float getBubbleSize()
    {
        return this.bubbleSize;
    }

    @Override
    public boolean getBubbleVisible()
    {
        return this.shouldRenderBubble;
    }

    @Override
    public Vector3 getColor()
    {
        return new Vector3(0.125F, 0.125F, 0.5F);
    }
    
    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
