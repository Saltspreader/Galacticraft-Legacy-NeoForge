/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.fml.LogicalSide;
import com.google.common.collect.Lists;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.tile.IMachineSides;
import micdoodle8.mods.galacticraft.core.tile.IMachineSidesProperties;
import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RecipeUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;
import micdoodle8.mods.galacticraft.planets.asteroids.dimension.AsteroidSaveData;
import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class TileEntityMinerBase extends TileBaseElectricBlockWithInventory implements WorldlyContainer, IMultiBlock, IMachineSides
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onBlockRemoval();
        super.preRemoveSideEffects(pos, state);
    }


    public static final int HOLDSIZE = 72;
    private int[] slotArray;
    public boolean isMaster = false;
    public Direction facing = Direction.NORTH;
    private BlockPos mainBlockPosition;
    private LinkedList<BlockVec3> targetPoints = new LinkedList<>();
    private WeakReference<TileEntityMinerBase> masterTile = null;
    public boolean updateClientFlag;
    public boolean findTargetPointsFlag;
    public int linkCountDown = 0;
    public static Map<Integer, List<BlockPos>> newMinerBases = new HashMap<Integer, List<BlockPos>>();
    private AABB renderAABB;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int linkedMinerDataAIState;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int linkedMinerDataDX;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int linkedMinerDataDY;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int linkedMinerDataDZ;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int linkedMinerDataCount;

    public void setMainBlockPosition(BlockPos mainBlockPosition)
    {
        this.mainBlockPosition = mainBlockPosition;
    }

    /**
     * The number of players currently using this chest
     */
    public int numUsingPlayers;

    /**
     * Server sync counter (once per 20 ticks)
     */
    private int ticksSinceSync;

    private boolean spawnedMiner = false;

    public EntityAstroMiner linkedMiner = null;
    public UUID linkedMinerID = null;
    private boolean initialised;

    public TileEntityMinerBase(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.MINER_BASE.get(), pos, state, "tile.miner_base.name");
        this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 20 : 12);
        this.slotArray = new int[HOLDSIZE];
        for (int i = 0; i < HOLDSIZE; i++)
        {
            this.slotArray[i] = i + 1;
        }
        this.inventory = NonNullList.withSize(HOLDSIZE + 1, ItemStack.EMPTY);
    }

    public static void checkNewMinerBases()
    {
        Iterator<Entry<Integer, List<BlockPos>>> entries = newMinerBases.entrySet().iterator();
        while (entries.hasNext())
        {
            Entry<Integer, List<BlockPos>> entry = entries.next();
            if (entry.getValue().isEmpty())
                continue;

            Level w = WorldUtil.getWorldForDimensionServer(entry.getKey());
            if (w == null)
            {
                GalacticraftPlanets.logger.error("Astro Miner Base placement: Unable to find server world for dim " + entry.getKey());
                entries.remove();
                continue;
            }

            for (BlockPos posMain : entry.getValue())
            {
                BlockPos master = posMain.immutable();
                for (int x = 0; x < 2; x++)
                {
                    for (int y = 0; y < 2; y++)
                    {
                        for (int z = 0; z < 2; z++)
                        {
                            BlockPos pos = posMain.offset(x, y, z);
                            w.setBlock(pos, AsteroidBlocks.MINER_BASE_FULL.get().defaultBlockState(), 2);
                            final BlockEntity tile = w.getBlockEntity(pos);

                            if (tile instanceof TileEntityMinerBase)
                            {
                                ((TileEntityMinerBase) tile).setMainBlockPos(master);
                                ((TileEntityMinerBase) tile).updateClientFlag = true;
                            }
                        }
                    }
                }
            }

            entry.getValue().clear();
        }
    }

    public static void addNewMinerBase(int dimID, BlockPos blockPos)
    {
        if (newMinerBases.containsKey(dimID))
        {
            newMinerBases.get(dimID).add(blockPos);
        } else
        {
            List<BlockPos> blockPositions = Lists.newArrayList();
            newMinerBases.put(dimID, blockPositions);
            blockPositions.add(blockPos);
        }
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.initialised)
        {
            this.initialised = true;
            if (!this.getLevel().isClientSide() && !this.isMaster)
            {
                if (this.getMaster() == null)
                {
                    this.getLevel().setBlock(this.getBlockPos(), AsteroidBlocks.MINER_BASE.get().defaultBlockState(), 2);
                }
            }
        }

        if (this.updateClientFlag)
        {
            assert (!this.getLevel().isClientSide()); // Just checking: updateClientFlag
                                           // should not be capable of being set
                                           // on clients
            this.sendDockUpdate();
            this.updateClientFlag = false;
        }

        if (this.findTargetPointsFlag)
        {
            if (this.isMaster && this.linkedMiner != null)
            {
                this.findTargetPoints();
            }
            this.findTargetPointsFlag = false;
        }

        // TODO: Find linkedminer by UUID and update it if not chunkloaded?

        if (!this.isMaster)
        {
            TileEntityMinerBase master = this.getMaster();

            if (master != null)
            {
                float energyLimit = master.storage.getCapacityGC() - master.storage.getEnergyStoredGC();
                if (energyLimit < 0F)
                {
                    energyLimit = 0F;
                }
                this.storage.setCapacity(energyLimit);
                this.storage.setMaxExtract(energyLimit);
                this.storage.setMaxReceive(energyLimit);
                float hasEnergy = this.getEnergyStoredGC();
                if (hasEnergy > 0F)
                {
                    this.extractEnergyGC(null, master.receiveEnergyGC(null, hasEnergy, false), false);
                }
            }
        }

        // Used for refreshing client with linked miner position data
        if (this.linkCountDown > 0)
        {
            this.linkCountDown--;
        }

        if (this.isMaster && !this.getLevel().isClientSide())
        {
            this.updateGUIstate();
            // System.out.println("Miner base state " +
            // this.linkedMinerDataAIState);
        }
    }

    public void updateGUIstate()
    {
        if (this.linkedMinerID == null)
        {
            this.linkedMinerDataAIState = -3;
            return;
        }
        EntityAstroMiner miner = this.linkedMiner;
        if (miner == null || miner.isRemoved())
        {
            this.linkedMinerDataAIState = -3;
            return;
        }
        if (this.linkCountDown > 0)
        {
            this.linkedMinerDataAIState = -2;
            return;
        }

        this.linkedMinerDataAIState = miner.AIstate;
        this.linkedMinerDataDX = (Mth.floor(this.linkedMiner.getX()) - this.getBlockPos().getX() - 1);
        this.linkedMinerDataDY = (Mth.floor(this.linkedMiner.getY()) - this.getBlockPos().getY() - 1);
        this.linkedMinerDataDZ = (Mth.floor(this.linkedMiner.getZ()) - this.getBlockPos().getZ() - 1);
        this.linkedMinerDataCount = miner.mineCount;
    }

    // TODO - currently unused, the master position replaces this?
    protected void initialiseMultiTiles(BlockPos pos, Level world)
    {
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(pos, positions);
        for (BlockPos vecToAdd : positions)
        {
            BlockEntity tile = world.getBlockEntity(vecToAdd);
            if (tile instanceof TileEntityMinerBase)
            {
                ((TileEntityMinerBase) tile).mainBlockPosition = pos;
            }
        }
    }

    public boolean spawnMiner(ServerPlayer player)
    {
        if (this.isMaster)
        {
            if (this.linkedMiner != null)
            {
                if (this.linkedMiner.isRemoved())
                {
                    this.unlinkMiner();
                }
            }
            if (this.linkedMinerID == null)
            {
//                System.err.println("" + this.facing);
                if (EntityAstroMiner.spawnMinerAtBase(this.getLevel(), this.getBlockPos().getX() + 1, this.getBlockPos().getY() + 1, this.getBlockPos().getZ() + 1, this.facing, new BlockVec3(this), player))
                {
                    this.findTargetPoints();
                    return true;
                }
            }
            return false;
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.spawnMiner(player);
        }
        return false;
    }

    public TileEntityMinerBase getMaster()
    {
        if (this.mainBlockPosition == null)
        {
            return null;
        }

        if (masterTile == null)
        {
            BlockEntity tileEntity = this.getLevel().getBlockEntity(this.mainBlockPosition);

            if (tileEntity instanceof TileEntityMinerBase)
            {
                masterTile = new WeakReference<TileEntityMinerBase>(((TileEntityMinerBase) tileEntity));
            }

            if (masterTile == null)
            {
                return null;
            }
        }

        TileEntityMinerBase master = this.masterTile.get();

        if (master != null && master.isMaster)
        {
            return master;
        }

        return null;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.facing = Direction.from2DDataValue(nbt.getIntOr("facing", 0));
        this.isMaster = nbt.getBooleanOr("isMaster", false);
        this.masterTile = null;
        this.setMainBlockPosition(this.isMaster ? null : nbt.read("masterpos", CompoundTag.CODEC)
            .filter(tag -> !tag.isEmpty())
            .map(tag -> new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0)))
            .orElse(null));
        this.updateClientFlag = this.isMaster || this.mainBlockPosition != null;
        this.linkedMinerID = readLinkedMiner(nbt);
        this.targetPoints.clear();
        var savedTargets = nbt.read("TargetPoints", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast);
        this.findTargetPointsFlag = this.isMaster && savedTargets.isEmpty();
        savedTargets.ifPresent(targets -> {
            for (int i = 0; i < targets.size(); i++)
            {
                targets.getCompound(i).map(BlockVec3::readFromNBT).ifPresent(this.targetPoints::add);
            }
        });
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        BlockPos master = this.mainBlockPosition == null ? this.getBlockPos() : this.mainBlockPosition;
        tag.putBoolean("isMaster", this.isMaster);
        tag.putLong("master", master.asLong());
        tag.putInt("facing", this.facing.get3DDataValue());
        if (this.linkedMinerID != null)
        {
            tag.putLong("LinkedUUIDMost", this.linkedMinerID.getMostSignificantBits());
            tag.putLong("LinkedUUIDLeast", this.linkedMinerID.getLeastSignificantBits());
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public synchronized void handleUpdateTag(ValueInput input, HolderLookup.Provider registries)
    {
        this.isMaster = input.getBooleanOr("isMaster", false);
        this.masterTile = null;
        this.setMainBlockPosition(this.isMaster ? null : input.getLong("master").map(BlockPos::of).orElse(null));
        this.facing = Direction.from3DDataValue(input.getIntOr("facing", Direction.NORTH.get3DDataValue()));
        this.linkedMinerID = readLinkedMiner(input);
    }

    private static UUID readLinkedMiner(ValueInput input)
    {
        return input.getLong("LinkedUUIDMost")
            .flatMap(most -> input.getLong("LinkedUUIDLeast").map(least -> new UUID(most, least)))
            .orElse(null);
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input, HolderLookup.Provider registries)
    {
        this.handleUpdateTag(input, registries);
    }

    private void sendDockUpdate()
    {
        if (this.getLevel() instanceof ServerLevel level)
        {
            BlockState state = this.getBlockState();
            level.sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putBoolean("isMaster", this.isMaster);
        if (!this.isMaster && this.mainBlockPosition != null)
        {
            CompoundTag masterTag = new CompoundTag();
            masterTag.putInt("x", this.mainBlockPosition.getX());
            masterTag.putInt("y", this.mainBlockPosition.getY());
            masterTag.putInt("z", this.mainBlockPosition.getZ());
            nbt.store("masterpos", ExtraCodecs.NBT, masterTag);
        }
        nbt.putInt("facing", this.facing.get2DDataValue());
        if (this.isMaster && this.linkedMinerID != null)
        {
            nbt.putLong("LinkedUUIDMost", this.linkedMinerID.getMostSignificantBits());
            nbt.putLong("LinkedUUIDLeast", this.linkedMinerID.getLeastSignificantBits());
        }
        ListTag mpList = new ListTag();
        for (int j = 0; j < this.targetPoints.size(); j++)
        {
            mpList.add(this.targetPoints.get(j).writeToNBT(new CompoundTag()));
        }
        nbt.store("TargetPoints", ExtraCodecs.NBT, mpList);
    }

    @Override
    public int getMaxStackSize()
    {
        return 64;
    }

    @Override
    public boolean stillValid(Player entityPlayer)
    {
        return this.getLevel().getBlockEntity(this.getBlockPos()) == this && entityPlayer.distanceToSqr(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    public boolean addToInventory(ItemStack itemstack)
    {
        // TODO - add test for is container open and if so use
        // Container.mergeItemStack

        boolean flag1 = false;
        int k = 1;
        int invSize = this.getContainerSize();

        ItemStack existingStack;

        if (itemstack.isStackable())
        {
            while (!itemstack.isEmpty() && k < invSize)
            {
                existingStack = this.getInventory().get(k);

                if (RecipeUtil.stacksMatch(itemstack, existingStack))
                {
                    int combined = existingStack.getCount() + itemstack.getCount();

                    if (combined <= itemstack.getMaxStackSize())
                    {
                        itemstack.setCount(0);
                        existingStack.setCount(combined);
                        flag1 = true;
                    } else if (existingStack.getCount() < itemstack.getMaxStackSize())
                    {
                        itemstack.shrink(itemstack.getMaxStackSize() - existingStack.getCount());
                        existingStack.setCount(itemstack.getMaxStackSize());
                        flag1 = true;
                    }
                }

                ++k;
            }
        }

        if (!itemstack.isEmpty())
        {
            k = 1;

            while (k < invSize)
            {
                existingStack = this.getInventory().get(k);

                if (existingStack.isEmpty())
                {
                    this.getInventory().set(k, itemstack.copy());
                    itemstack.setCount(0);
                    flag1 = true;
                    break;
                }

                ++k;
            }
        }

        this.setChanged();
        return flag1;
    }

    @Override
    public void onLoad()
    {
        this.clientOnLoad();
    }

    /**
     * invalidates a tile entity
     */
    @Override
    public double getPacketRange()
    {
        return 20.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 3;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return true;
    }

    @Override
    public NonNullList<ItemStack> getInventory()
    {
        if (this.isMaster)
        {
            return super.getInventory();
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.getInventory();
        }

        return super.getInventory();
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return false;
    }

    public void setMainBlockPos(BlockPos master)
    {
        this.masterTile = null;
        if (this.getBlockPos().equals(master))
        {
            this.isMaster = true;
            this.setMainBlockPosition(null);
            this.setChanged();
            return;
        }
        this.isMaster = false;
        this.setMainBlockPosition(master);
        this.setChanged();
    }

    public void onBlockRemoval()
    {
        if (this.isMaster)
        {
            this.setRemoved();
            this.onDestroy(this);
            return;
        }

        TileEntityMinerBase master = this.getMaster();

        if (master != null && !master.isRemoved() && this.getLevel().getBlockState(master.getBlockPos()).is(master.getBlockState().getBlock()))
        {
            this.getLevel().destroyBlock(master.getBlockPos(), false);
        }
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        if (this.isMaster)
        {
            ItemStack holding = entityPlayer.getMainHandItem();
            if (holding != null && holding.getItem() == AsteroidsItems.astroMiner)
            {
                return false;
            }

            if (entityPlayer instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openAstroMinerDock(serverPlayer, this);
            }
            return true;
        } else
        {
            TileEntityMinerBase master = this.getMaster();
            return master != null && master.onActivated(entityPlayer);
        }
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return EnumBlockMultiType.MINER_BASE;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        for (int y = 0; y < 2; y++)
        {
            if (placedPosition.getY() + y >= this.getLevel().getHeight())
                break;
            for (int x = 0; x < 2; x++)
            {
                for (int z = 0; z < 2; z++)
                {
                    if (x + y + z == 0)
                        continue;
                    positions.add(new BlockPos(placedPosition.getX() + x, placedPosition.getY() + y, placedPosition.getZ() + z));
                }
            }
        }
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        final BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == AsteroidBlocks.MINER_BASE_FULL.get()) // GCBlocks.fakeBlock
                                                                    // &&
                                                                    // (EnumBlockMultiType)
                                                                    // stateAt.getValue(BlockMulti.MULTI_TYPE)
                                                                    // ==
                                                                    // EnumBlockMultiType.MINER_BASE)
            {
                if (this.getLevel() instanceof ClientLevel client && client.getRandom().nextDouble() < 0.1D)
                {
                    client.addDestroyBlockEffect(pos, stateAt);
                }
                this.getLevel().destroyBlock(pos, false);
            }
        }
        BlockUtil.destroyIfStillPlaced(this, true);
    }

    // TODO
    // maybe 2 electrical inputs are needed?
    // chest goes above (could be 2 chests or other mods storage)

    @Override
    public AABB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            BlockPos pos = this.getBlockPos();
            this.renderAABB = new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 2, pos.getY() + 2, pos.getZ() + 2);
        }
        return this.renderAABB;
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public void updateFacing()
    {
        if (this.isMaster && this.linkedMinerID == null)
        {
            // Re-orient the block
            switch (this.facing)
            {
                case SOUTH:
                    this.facing = Direction.WEST;
                    break;
                case EAST:
                    this.facing = Direction.SOUTH;
                    break;
                case WEST:
                    this.facing = Direction.NORTH;
                    break;
                case NORTH:
                    this.facing = Direction.EAST;
                    break;
            }

            super.updateFacing();
            this.setChanged();
        } else
        {
            TileEntityMinerBase master = this.getMaster();
            if (master != null)
            {
                master.updateFacing();
            }
        }

        if (!this.getLevel().isClientSide())
        {
            this.sendDockUpdate();
        }

        for (Direction facing : Direction.values())
        {
            BlockPos offset = this.getBlockPos().relative(facing);
            BlockEntity tileOffset = this.getLevel().getBlockEntity(offset);
            if (tileOffset != null && !(tileOffset instanceof TileEntityMinerBase))
            {
                BlockState state = this.getLevel().getBlockState(offset);
                Level level = this.getLevel();
                level.neighborChanged(state, offset, level.getBlockState(this.getBlockPos()).getBlock(), null, false);
                BlockUtil.refreshBlockRender(level, offset);
            }
        }

        this.setChanged();
    }

    @Override
    public void buildDataPacket(int[] data)
    {
        int x, y, z;
        if (this.mainBlockPosition != null)
        {
            x = this.mainBlockPosition.getX();
            y = this.mainBlockPosition.getY();
            z = this.mainBlockPosition.getZ();
        } else
        {
            x = this.getBlockPos().getX();
            y = this.getBlockPos().getY();
            z = this.getBlockPos().getZ();
        }
        int link = (this.linkedMinerID != null) ? 8 : 0;
        data[0] = link + this.facing.ordinal();
        data[1] = x;
        data[2] = y;
        data[3] = z;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        if (this.isMaster)
        {
            return this.facing.getOpposite();
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.facing.getOpposite();
        }
        return null;
    }

    public void linkMiner(EntityAstroMiner entityAstroMiner)
    {
        this.linkedMiner = entityAstroMiner;
        this.linkedMinerID = this.linkedMiner.getUUID();
        this.updateClientFlag = true;
        this.setChanged();
    }

    public void unlinkMiner()
    {
        this.linkedMiner = null;
        this.linkedMinerID = null;
        this.updateClientFlag = true;
        this.setChanged();
    }

    public UUID getLinkedMiner()
    {
        if (this.isMaster)
        {
            return this.linkedMinerID;
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.linkedMinerID;
        }
        return null;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        if (this.isMaster)
        {
            return side != this.facing ? slotArray : new int[]
            {};
        }

        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.getSlotsForFace(side);
        }

        return new int[]
        {};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        if (this.isMaster)
        {
            if (side != this.facing)
            {
                return slotID > 0 || ItemElectricBase.isElectricItemEmpty(itemstack);
            }

            return false;
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.canTakeItemThroughFace(slotID, itemstack, side);
        }

        return false;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        if (this.isMaster)
        {
            return slotID > 0 || ItemElectricBase.isElectricItem(itemstack);
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.canPlaceItem(slotID, itemstack);
        }

        return false;
    }

    @Override
    public ItemStack getItem(int par1)
    {
        if (this.isMaster)
        {
            return super.getItem(par1);
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.getItem(par1);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int par1, int par2)
    {
        if (this.isMaster)
        {
            return super.removeItem(par1, par2);
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.removeItem(par1, par2);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int par1)
    {
        if (this.isMaster)
        {
            return super.removeItemNoUpdate(par1);
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            return master.removeItemNoUpdate(par1);
        }

        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int par1, ItemStack par2ItemStack)
    {
        if (this.isMaster)
        {
            super.setItem(par1, par2ItemStack);
            return;
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            master.setItem(par1, par2ItemStack);
        }

        return;
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        if (this.isMaster)
        {
            return this.getItem(0);
        }
        TileEntityMinerBase master = this.getMaster();
        if (master != null)
        {
            master.getBatteryInSlot();
        }

        return null;
    }

    @Override
    public int getContainerSize()
    {
        return HOLDSIZE + 1;
    }

    public BlockVec3 findNextTarget()
    {
        if (!this.targetPoints.isEmpty())
        {
            BlockVec3 pos = this.targetPoints.removeFirst();
            this.setChanged();
            if (pos != null)
            {
                return pos.clone();
            }
        }

        // No more mining targets, the whole area is mined
        return null;
    }

    private void findTargetPoints()
    {
        this.targetPoints.clear();
        BlockVec3 posnTarget = new BlockVec3(this);

        if (this.getLevel() instanceof ServerLevel level && EntityAstroMiner.isAsteroids(level))
        {
            AsteroidSaveData index = AsteroidSaveData.get(level);
            List<BlockVec3> targets = index == null ? List.of() :
                index.miningTargets(posnTarget.x, posnTarget.z, this.facing, 100, EntityAstroMiner.MINE_LENGTH_AST / 2);
            if (!targets.isEmpty())
            {
                this.targetPoints.addAll(targets);
                return;
            }
        }

        posnTarget.modifyPositionFromSide(this.facing, this.getLevel().getRandom().nextInt(16) + 32);
        int miny = Math.min(this.getBlockPos().getY() * 2 - 90, this.getBlockPos().getY() - 22);
        if (miny < 5)
        {
            miny = 5;
        }
        posnTarget.y = miny + 5 + this.getLevel().getRandom().nextInt(4);

        this.targetPoints.add(posnTarget);

        Direction lateral = Direction.NORTH;
        Direction inLine = this.facing;
        if (inLine.getAxis() == Axis.Z)
        {
            lateral = Direction.WEST;
        }

        this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, 13));
        this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, -13));
        if (posnTarget.y > 17)
        {
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, 7).modifyPositionFromSide(Direction.DOWN, 11));
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, -7).modifyPositionFromSide(Direction.DOWN, 11));
        } else
        {
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, 26));
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, -26));
        }
        this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, 7).modifyPositionFromSide(Direction.UP, 11));
        this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, -7).modifyPositionFromSide(Direction.UP, 11));
        if (posnTarget.y < this.getBlockPos().getY() - 38)
        {
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, 13).modifyPositionFromSide(Direction.UP, 22));
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(Direction.UP, 22));
            this.targetPoints.add(posnTarget.clone().modifyPositionFromSide(lateral, -13).modifyPositionFromSide(Direction.UP, 22));
        }

        int s = this.targetPoints.size();
        for (int i = 0; i < s; i++)
        {
            this.targetPoints.add(this.targetPoints.get(i).clone().modifyPositionFromSide(inLine, EntityAstroMiner.MINE_LENGTH + 6));
        }

        this.setChanged();
        return;
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        // Used to recall miner
        TileEntityMinerBase master;
        if (!this.isMaster)
        {
            master = this.getMaster();
            if (master == null)
            {
                return;
            }
        } else
        {
            master = this;
        }
        if (master.linkedMiner != null)
        {
            master.linkedMiner.recall();
        }
    }

    @Override
    public Direction byIndex()
    {
        return this.facing;
    }

    /**
     * This would normally be used by IMachineSides but here it's overridden to
     * get at the same facing packet for the MinerBase's own purposes
     * (IMachineSides won't be using it because as implemented here, extending
     * TileEntityElectricBlock, sides are not configurable)
     */

    @Override
    public void updateClient(List<Object> data)
    {
        int data1 = (Integer) data.get(1);
        this.facing = Direction.from3DDataValue(data1 & 7);
        this.setMainBlockPos(new BlockPos((Integer) data.get(2), (Integer) data.get(3), (Integer) data.get(4)));
        if (data1 > 7)
        {
            this.linkedMinerID = UUID.randomUUID();
        } else
        {
            this.linkedMinerID = null;
        }
    }

    @Override
    public IMachineSidesProperties getConfigurationType()
    {
        return IMachineSidesProperties.NOT_CONFIGURABLE;
    }

    @Override
    public MachineSide[] listConfigurableSides()
    {
        return null;
    }

    @Override
    public Face[] listDefaultFaces()
    {
        return null;
    }

    @Override
    public synchronized MachineSidePack[] getAllMachineSides()
    {
        return null;
    }

    @Override
    public void setupMachineSides(int length)
    {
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
