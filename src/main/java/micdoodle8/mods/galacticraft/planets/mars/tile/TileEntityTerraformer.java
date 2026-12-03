/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.world.level.material.Fluids;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.block.ITerraformableBlock;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.entities.IBubbleProviderColored;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;
import micdoodle8.mods.galacticraft.core.wrappers.IFluidHandlerWrapper;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.inventory.ContainerTerraformer;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import micdoodle8.mods.galacticraft.core.wrappers.FluidTankSnapshot;

public class TileEntityTerraformer extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IDisableableMachine, IBubbleProviderColored, IFluidHandlerWrapper
{

    private final int           tankCapacity                = 2000;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public FluidTank            waterTank                   = new FluidTank(this.tankCapacity, stack -> stack.getFluid() == Fluids.WATER)
    {
        @Override
        protected void onContentsChanged()
        {
            TileEntityTerraformer.this.setChanged();
        }
    };
    public boolean              active;
    public boolean              lastActive;
    public static final int     WATTS_PER_TICK              = 1;
    private ArrayList<BlockPos> terraformableBlocksList     = new ArrayList<>();
    private ArrayList<BlockPos> grassBlockList              = new ArrayList<>();
    private ArrayList<BlockPos> grownTreesList              = new ArrayList<>();
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int                  terraformableBlocksListSize = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int                  grassBlocksListSize         = 0;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean              treesDisabled;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean              grassDisabled;
    public final double         MAX_SIZE                    = 15.0D;
    private int[]               useCount                    = new int[2];
    private int                 saplingIndex                = 6;
    public float                bubbleSize;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean              shouldRenderBubble          = true;

    public TileEntityTerraformer(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.TERRAFORMER.get(), pos, state, "container.tile_terraformer.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 60 : 30);
        this.inventory = NonNullList.withSize(14, ItemStack.EMPTY);
    }

    public int getScaledWaterLevel(int i)
    {
        final double fuelLevel = this.waterTank.isEmpty() ? 0 : this.waterTank.getFluid().getAmount();

        return (int) (fuelLevel * i / this.tankCapacity);
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
    }

    public double getDistanceFromServer(double par1, double par3, double par5)
    {
        final double d3 = this.getBlockPos().getX() + 0.5D - par1;
        final double d4 = this.getBlockPos().getY() + 0.5D - par3;
        final double d5 = this.getBlockPos().getZ() + 0.5D - par5;
        return d3 * d3 + d4 * d4 + d5 * d5;
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            final FluidStack liquid = FluidUtil.getFluidContained(this.getInventory().get(0));
            if (liquid != null && !liquid.isEmpty() && liquid.getFluid() == Fluids.WATER)
            {
                FluidUtil.loadFromContainer(waterTank, Fluids.WATER, this.getInventory(), 0, liquid.getAmount());
            }

            this.active = this.bubbleSize == this.MAX_SIZE && this.hasEnoughEnergyToRun && !this.getFirstBonemealStack().isEmpty() && !this.waterTank.isEmpty() && this.waterTank.getFluid().getAmount() > 0;
        }

        if (!this.getLevel().isClientSide() && (this.active != this.lastActive || this.ticks % 60 == 0))
        {
            this.terraformableBlocksList.clear();
            this.grassBlockList.clear();

            if (this.active)
            {
                int bubbleSize = (int) Math.ceil(this.bubbleSize);
                double bubbleSizeSq = this.bubbleSize;
                bubbleSizeSq *= bubbleSizeSq;
                boolean doGrass = !this.grassDisabled && !this.getFirstSeedStack().isEmpty();
                boolean doTrees = !this.treesDisabled;
                boolean canPlantTree = doTrees && !this.getFirstSaplingStack().isEmpty();
                for (int x = this.getBlockPos().getX() - bubbleSize; x < this.getBlockPos().getX() + bubbleSize; x++)
                {
                    for (int y = this.getBlockPos().getY() - bubbleSize; y < this.getBlockPos().getY() + bubbleSize; y++)
                    {
                        for (int z = this.getBlockPos().getZ() - bubbleSize; z < this.getBlockPos().getZ() + bubbleSize; z++)
                        {
                            BlockPos pos = new BlockPos(x, y, z);
                            Block blockID = this.getLevel().getBlockState(pos).getBlock();
                            if (blockID == null)
                            {
                                continue;
                            }

                            if (!(this.getLevel().getBlockState(pos).isAir()) && this.getDistanceFromServer(x, y, z) < bubbleSizeSq)
                            {
                                if (doGrass && blockID instanceof ITerraformableBlock && ((ITerraformableBlock) blockID).isTerraformable(this.getLevel(), pos))
                                {
                                    this.terraformableBlocksList.add(new BlockPos(x, y, z));
                                }
                                else if (doTrees && blockID == Blocks.GRASS_BLOCK)
                                {
                                    BlockState plant = this.getLevel().getBlockState(pos.above());
                                    if (plant.getBlock() instanceof SaplingBlock || canPlantTree && plant.isAir())
                                    {
                                        this.grassBlockList.add(pos);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!this.getLevel().isClientSide() && this.terraformableBlocksList.size() > 0 && this.ticks % 15 == 0)
        {
            ArrayList<BlockPos> terraformableBlocks2 = new ArrayList<>(this.terraformableBlocksList);

            int randomIndex = this.getLevel().getRandom().nextInt(this.terraformableBlocksList.size());
            BlockPos vec = terraformableBlocks2.get(randomIndex);

            if (this.getLevel().getBlockState(vec).getBlock() instanceof ITerraformableBlock)
            {
                Level level = this.getLevel();
                boolean makeWater = level.getRandom().nextInt(40) == 0;
                if (makeWater)
                {
                    for (Direction direction : Direction.Plane.HORIZONTAL)
                    {
                        BlockPos neighbor = vec.relative(direction);
                        if (!level.getBlockState(neighbor).isCollisionShapeFullBlock(level, neighbor))
                        {
                            makeWater = false;
                            break;
                        }
                    }
                }

                BlockState replacement = makeWater ? Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1) : Blocks.GRASS_BLOCK.defaultBlockState();
                level.setBlockAndUpdate(vec, replacement);

                if (!makeWater)
                {
                    this.useCount[0]++;
                    this.waterTank.drain(1, FluidAction.EXECUTE);
                    this.checkUsage(1);
                }
                else
                {
                    this.checkUsage(2);
                }
            }

            this.terraformableBlocksList.remove(randomIndex);
        }

        if (this.getLevel() instanceof ServerLevel level && this.active && !this.treesDisabled
            && !this.grassBlockList.isEmpty() && this.ticks % 50 == 0)
        {
            int index = level.getRandom().nextInt(this.grassBlockList.size());
            BlockPos grass = this.grassBlockList.remove(index);
            if (level.getBlockState(grass).is(Blocks.GRASS_BLOCK))
            {
                this.growOrPlantTree(level, grass.above());
            }
        }

        if (!this.getLevel().isClientSide())
        {
            this.terraformableBlocksListSize = this.terraformableBlocksList.size();
            this.grassBlocksListSize = this.grassBlockList.size();
        }

        if (this.hasEnoughEnergyToRun && (!this.grassDisabled || !this.treesDisabled))
        {
            this.bubbleSize = (float) Math.min(Math.max(0, this.bubbleSize + 0.1F), this.MAX_SIZE);
        }
        else
        {
            this.bubbleSize = (float) Math.min(Math.max(0, this.bubbleSize - 0.1F), this.MAX_SIZE);
        }

        this.lastActive = this.active;
    }

    private void growOrPlantTree(ServerLevel level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof SaplingBlock tree)
        {
            // Retry a sapling already planted by the Terraformer, including those in existing worlds.
            this.tryGrowSapling(level, pos, tree);
            return;
        }

        ItemStack sapling = this.getFirstSaplingStack();
        if (!state.isAir() || sapling.isEmpty()
            || this.grownTreesList.stream().anyMatch(tree -> tree.distSqr(pos) < 9))
        {
            return;
        }

        Block plant = Block.byItem(sapling.getItem());
        if (!level.setBlock(pos, LegacyBlockMetadata.stateFor(plant, GCItemData.variant(sapling)), Block.UPDATE_ALL))
        {
            return;
        }

        if (plant instanceof SaplingBlock tree)
        {
            this.tryGrowSapling(level, pos, tree);
        }
        else if (plant instanceof VegetationBlock && level.getMaxLocalRawBrightness(pos) >= 5)
        {
            for (int attempt = 0; attempt < 12; attempt++)
            {
                BlockState current = level.getBlockState(pos);
                if (!current.is(plant))
                {
                    this.grownTreesList.add(pos);
                    break;
                }
                current.randomTick(level, pos, level.getRandom());
            }
        }

        this.useCount[1]++;
        this.waterTank.drain(50, FluidAction.EXECUTE);
        this.checkUsage(0);
    }

    private void tryGrowSapling(ServerLevel level, BlockPos pos, SaplingBlock tree)
    {
        BlockState planted = level.getBlockState(pos);
        if (planted.is(tree) && planted.getValue(SaplingBlock.STAGE) == 0)
        {
            tree.advanceTree(level, pos, planted, level.getRandom());
            planted = level.getBlockState(pos);
        }
        // The first advance prepares the sapling. The second asks vanilla to grow the actual tree.
        if (planted.is(tree) && planted.getValue(SaplingBlock.STAGE) > 0)
        {
            tree.advanceTree(level, pos, planted, level.getRandom());
            if (!level.getBlockState(pos).is(tree))
            {
                this.grownTreesList.add(pos);
            }
        }
    }

    @Override
    public void addExtraNetworkedData(List<Object> networkedList)
    {
        if (!this.getLevel().isClientSide())
        {
            networkedList.add(this.bubbleSize);
        }
    }

    @Override
    public void readExtraNetworkedData(ByteBuf dataStream)
    {
        if (this.getLevel().isClientSide())
        {
            this.bubbleSize = dataStream.readFloat();
        }
    }

    private void checkUsage(int type)
    {
        ItemStack stack = null;

        if ((this.useCount[0] + this.useCount[1]) % 4 == 0)
        {
            stack = this.getFirstBonemealStack();

            if (!stack.isEmpty())
            {
                stack.shrink(1);
            }
        }

        switch (type)
        {
            case 0:
                stack = this.getInventory().get(this.saplingIndex);

                if (!stack.isEmpty())
                {
                    stack.shrink(1);
                }
                break;
            case 1:
                if (this.useCount[0] % 4 == 0)
                {
                    stack = this.getFirstSeedStack();

                    if (!stack.isEmpty())
                    {
                        stack.shrink(1);
                    }
                }
                break;
            case 2:
                this.waterTank.drain(50, FluidAction.EXECUTE);
                break;
        }
    }

    private int getSelectiveStack(int start, int end)
    {
        for (int i = start; i < end; i++)
        {
            ItemStack stack = this.getInventory().get(i);

            if (!stack.isEmpty())
            {
                return i;
            }
        }

        return -1;
    }

    private int getRandomStack(int start, int end)
    {
        int stackcount = 0;
        for (int i = start; i < end; i++)
        {
            if (!this.getInventory().get(i).isEmpty())
            {
                stackcount++;
            }
        }

        if (stackcount == 0)
        {
            return -1;
        }

        int random = this.getLevel().getRandom().nextInt(stackcount);
        for (int i = start; i < end; i++)
        {
            if (!this.getInventory().get(i).isEmpty())
            {
                if (random == 0)
                {
                    return i;
                }
                random--;
            }
        }

        return -1;
    }

    public ItemStack getFirstBonemealStack()
    {
        int index = this.getSelectiveStack(2, 6);

        if (index != -1)
        {
            return this.getInventory().get(index);
        }

        return ItemStack.EMPTY;
    }

    public ItemStack getFirstSaplingStack()
    {
        int index = this.getRandomStack(6, 10);

        if (index != -1)
        {
            this.saplingIndex = index;
            return this.getInventory().get(index);
        }

        return ItemStack.EMPTY;
    }

    public ItemStack getFirstSeedStack()
    {
        int index = this.getSelectiveStack(10, 14);

        if (index != -1)
        {
            return this.getInventory().get(index);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.bubbleSize = nbt.getFloatOr("BubbleSize", 0.0F);
        this.useCount = nbt.getIntArray("UseCountArray").orElseGet(() -> new int[0]);

        if (this.useCount.length == 0)
        {
            this.useCount = new int[2];
        }

        if (nbt.read("waterTank", ExtraCodecs.NBT).isPresent())
        {
            this.waterTank.readFromNBT(nbt.read("waterTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("bubbleVisible", ExtraCodecs.NBT).isPresent())
        {
            this.setBubbleVisible(nbt.getBooleanOr("bubbleVisible", false));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putFloat("BubbleSize", this.bubbleSize);
        nbt.putIntArray("UseCountArray", this.useCount);

        if (!this.waterTank.isEmpty())
        {
            nbt.store("waterTank", ExtraCodecs.NBT, this.waterTank.writeToNBT(new CompoundTag()));
        }

        nbt.putBoolean("bubbleVisible", this.shouldRenderBubble);
    }

    // WorldlyContainer Implementation:

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return this.canPlaceItem(slotID, itemstack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (slotID == 0)
        {
            return FluidUtil.isEmptyContainer(itemstack);
        }
        if (slotID == 1)
        {
            return ItemElectricBase.isElectricItemEmpty(itemstack);
        }

        return false;
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        switch (slotID)
        {
            case 0:
                return FluidUtil.isWaterContainer(itemstack);
            case 1:
                return ItemElectricBase.isElectricItem(itemstack);
            case 2:
            case 3:
            case 4:
            case 5:
                return itemstack.is(Items.BONE_MEAL);
            case 6:
            case 7:
            case 8:
            case 9:
                return ContainerTerraformer.isOnSaplingList(itemstack);
            case 10:
            case 11:
            case 12:
            case 13:
                return itemstack.getItem() == Items.WHEAT_SEEDS;
        }
        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return !this.grassDisabled || !this.treesDisabled;
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return this.getItem(1);
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown <= 0)
        {
            switch (index)
            {
                case 0:
                    this.treesDisabled = !this.treesDisabled;
                    break;
                case 1:
                    this.grassDisabled = !this.grassDisabled;
                    break;
            }

            this.disableCooldown = 10;
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        switch (index)
        {
            case 0:
                return this.treesDisabled;
            case 1:
                return this.grassDisabled;
        }

        return false;
    }

    @Override
    public void setBubbleVisible(boolean shouldRender)
    {
        this.shouldRenderBubble = shouldRender;
    }

    @Override
    public double getPacketRange()
    {
        return 64.0F;
    }

    // Pipe handling
    @Override
    public boolean canDrain(Direction from, Fluid fluid)
    {
        return false;
    }

    @Override
    public FluidStack drain(Direction from, FluidStack resource, boolean doDrain)
    {
        return null;
    }

    @Override
    public FluidStack drain(Direction from, int maxDrain, boolean doDrain)
    {
        return null;
    }

    @Override
    public boolean canFill(Direction from, Fluid fluid)
    {
        return (fluid == null || fluid == Fluids.WATER) && from != this.getElectricInputDirection();
    }

    @Override
    public int fill(Direction from, FluidStack resource, boolean doFill)
    {
        int used = 0;

        if (resource != null && this.canFill(from, resource.getFluid()))
        {
            used = this.waterTank.fill(resource, doFill ? FluidAction.EXECUTE : FluidAction.SIMULATE);
        }

        return used;
    }

    @Override
    public FluidTankSnapshot[] getTankInfo(Direction from)
    {
        return new FluidTankSnapshot[]
        {new FluidTankSnapshot(this.waterTank)};
    }

    @Override
    public AABB getRenderBoundingBox()
    {
        return new AABB(this.getBlockPos().getX() - this.bubbleSize, this.getBlockPos().getY() - this.bubbleSize, this.getBlockPos().getZ() - this.bubbleSize, this.getBlockPos().getX() + this.bubbleSize, this.getBlockPos().getY() + this.bubbleSize, this.getBlockPos().getZ() + this.bubbleSize);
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
        return new Vector3(0.125F, 0.5F, 0.125F);
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockMachineMars)
        {
            return state.getValue(BlockMachineMars.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return byIndex().getClockWise();
    }

    @Override
    public boolean hasCapability(Capability<?> capability, Direction facing)
    {
        return capability == ForgeCapabilities.FLUID_HANDLER || super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null)
        {
            return false;
        }
        if (type == NetworkType.POWER)
        {
            return direction == this.getElectricInputDirection();
        }
        if (type == NetworkType.FLUID)
        {
            return direction != this.getElectricInputDirection();
        }
        return false;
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
