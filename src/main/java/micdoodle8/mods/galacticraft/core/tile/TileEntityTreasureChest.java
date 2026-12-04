/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import java.util.List;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.LootTable;


import micdoodle8.mods.miccore.Annotations;

import micdoodle8.mods.galacticraft.api.item.IKeyable;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public class TileEntityTreasureChest extends TileEntityAdvanced implements Container, IKeyable, WorldlyContainer
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        super.preRemoveSideEffects(pos, state);
        if (this.getLevel() instanceof ServerLevel level)
        {
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }


    public boolean adjacentChestChecked;
    public float lidAngle;
    public float prevLidAngle;
    public int numPlayersUsing;
    private int ticksSinceSync;
    private AABB renderAABB;

    protected Identifier lootTable;
    protected long lootTableSeed;

    @Annotations.NetworkedField(targetSide = LogicalSide.CLIENT) public boolean locked = true;
    @Annotations.NetworkedField(targetSide = LogicalSide.CLIENT) public int tier = 1;

    private static final Set<TileEntityTreasureChest> LOADED_CHESTS =
        Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public TileEntityTreasureChest(BlockPos pos, BlockState state)
    {
        this(GCBlockEntities.TREASURE_CHEST.get(), pos, state, 1);
    }

    protected TileEntityTreasureChest(BlockEntityType<?> type, BlockPos pos, BlockState state, int tier)
    {
        super(type, pos, state, "container.treasurechest.name");
        this.tier = tier;
        this.inventory = NonNullList.withSize(27, ItemStack.EMPTY);
    }

    @Override
    public void setLevel(Level level)
    {
        super.setLevel(level);
        if (level instanceof ServerLevel)
        {
            LOADED_CHESTS.add(this);
        }
    }

    @Override
    public void clearRemoved()
    {
        super.clearRemoved();
        if (this.getLevel() instanceof ServerLevel)
        {
            LOADED_CHESTS.add(this);
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.locked = nbt.getBooleanOr("isLocked", false);
        this.tier = nbt.getIntOr("tier", this.tier);

        checkLootAndRead(nbt);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putBoolean("isLocked", this.locked);
        nbt.putInt("tier", this.tier);

        checkLootAndWrite(nbt);

    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    public void invalidateChestConnections()
    {
        this.adjacentChestChecked = false;
    }

    /**
     * Updates the JList with a new model.
     */
    @Override
    public void update()
    {
        BlockPos pos = this.getBlockPos();
        int i = pos.getX();
        int j = pos.getY();
        int k = pos.getZ();
        ++this.ticksSinceSync;
        float f;

        if (this.locked)
        {
            this.numPlayersUsing = 0;
        }

        if (!this.getLevel().isClientSide() && this.numPlayersUsing != 0 && (this.ticksSinceSync + i + j + k) % 200 == 0)
        {
            this.numPlayersUsing = 0;
            f = 5.0F;
            List<Player> viewers = this.getLevel().getEntitiesOfClass(Player.class, new AABB(pos).inflate(f));
            for (Player viewer : viewers)
            {
                if (viewer.containerMenu instanceof ChestMenu menu)
                {
                    Container inventory = menu.getContainer();
                    if (inventory == this || inventory instanceof CompoundContainer compound && compound.contains(this))
                    {
                        ++this.numPlayersUsing;
                    }
                }
            }
        }

        this.prevLidAngle = this.lidAngle;
        f = 0.1F;
        double d2;

        if (this.numPlayersUsing > 0 && this.lidAngle == 0.0F)
        {
            double d1 = (double) i + 0.5D;
            d2 = (double) k + 0.5D;

            this.getLevel().playSound(null, d1, (double) j + 0.5D, d2, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
        }

        if (((this.numPlayersUsing == 0 || this.locked) && this.lidAngle > 0.0F) || this.numPlayersUsing > 0 && this.lidAngle < 1.0F)
        {
            float f1 = this.lidAngle;

            if (this.numPlayersUsing == 0 || this.locked)
            {
                this.lidAngle -= f;
            } else
            {
                this.lidAngle += f;
            }

            if (this.lidAngle > 1.0F)
            {
                this.lidAngle = 1.0F;
            }

            float f2 = 0.5F;

            if (this.lidAngle < f2 && f1 >= f2)
            {
                d2 = (double) i + 0.5D;
                double d0 = (double) k + 0.5D;

                this.getLevel().playSound(null, d2, (double) j + 0.5D, d0, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
            }

            if (this.lidAngle < 0.0F)
            {
                this.lidAngle = 0.0F;
            }
        }

        super.update();
    }

    @Override
    public boolean triggerEvent(int id, int type)
    {
        if (id == 1)
        {
            this.numPlayersUsing = type;
            return true;
        } else
        {
            return super.triggerEvent(id, type);
        }
    }

    @Override
    public void startOpen(ContainerUser player)
    {
        if (this.getLevel() instanceof ServerLevel && !(player instanceof Player viewer && viewer.isSpectator()))
        {
            if (this.numPlayersUsing < 0)
            {
                this.numPlayersUsing = 0;
            }

            ++this.numPlayersUsing;
            this.getLevel().blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, this.numPlayersUsing);
            this.getLevel().updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock());
            this.getLevel().updateNeighborsAt(this.getBlockPos().below(), this.getBlockState().getBlock());
        }
    }

    @Override
    public void stopOpen(ContainerUser player)
    {
        if (this.getLevel() instanceof ServerLevel level && !(player instanceof Player viewer && viewer.isSpectator()))
        {
            this.numPlayersUsing = Math.max(0, this.numPlayersUsing - 1);
            var block = this.getBlockState().getBlock();
            level.blockEvent(this.getBlockPos(), block, 1, this.numPlayersUsing);
            level.updateNeighborsAt(this.getBlockPos(), block);
            level.updateNeighborsAt(this.getBlockPos().below(), block);
        }
    }

    /**
     * Returns true if automation is allowed to insert the given stack (ignoring
     * stack size) into the given slot.
     */
    @Override
    public boolean canPlaceItem(int index, ItemStack stack)
    {
        return true;
    }

    /**
     * invalidates a tile entity
     */
    @Override
    public void setRemoved()
    {
        super.setRemoved();
        LOADED_CHESTS.remove(this);
        this.invalidateChestConnections();
    }

    public String getGuiID()
    {
        return "minecraft:chest";
    }

    public AbstractContainerMenu createContainer(int id, Inventory playerInventory, Player playerIn)
    {
        if (this.locked || !this.stillValid(playerIn))
        {
            return null;
        }
        this.fillWithLoot(playerIn);
        return ChestMenu.threeRows(id, playerInventory, this);
    }

    @Override
    public int getField(int id)
    {
        return 0;
    }

    @Override
    public void setField(int id, int value)
    {
    }

    @Override
    public int getFieldCount()
    {
        return 0;
    }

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
    public int getTierOfKeyRequired()
    {
        return this.tier;
    }

    @Override
    public boolean onValidKeyActivated(Player player, ItemStack key, Direction face)
    {
        if (!this.locked)
        {
            return false;
        }
        if (this.getLevel() instanceof ServerLevel)
        {
            this.locked = false;
            this.setChanged();
            if (!player.isCreative())
            {
                key.shrink(1);
            }
        }
        return true;
    }

    @Override
    public boolean onActivatedWithoutKey(Player player, Direction face)
    {
        if (this.locked && player instanceof ServerPlayer serverPlayer)
        {
            var stats = GCPlayerStats.get(serverPlayer);
            if (stats != null && stats.getChatCooldown() == 0)
            {
                serverPlayer.sendSystemMessage(Component.translatable("gui.chest.warning.wrongkey", this.getTierOfKeyRequired()));
                stats.setChatCooldown(100);
            }
        }
        return this.locked;
    }

    @Override
    public boolean canBreak()
    {
        return false;
    }

    public static TileEntityTreasureChest findClosest(Entity entity, int tier)
    {
        double distance = Double.MAX_VALUE;
        TileEntityTreasureChest chest = null;
        synchronized (LOADED_CHESTS)
        {
            for (TileEntityTreasureChest tile : LOADED_CHESTS)
            {
                if (!tile.isRemoved() && tile.getLevel() == entity.level() && tile.getTierOfKeyRequired() == tier)
                {
                    double candidate = entity.distanceToSqr(Vec3.atCenterOf(tile.getBlockPos()));
                    if (candidate < distance)
                    {
                        distance = candidate;
                        chest = tile;
                    }
                }
            }
        }

        if (chest != null)
        {
            GalacticraftCore.logger.debug("Found chest to generate boss loot in: " + chest.getBlockPos());
        } else
        {
            GalacticraftCore.logger.debug("Could not find chest to generate boss loot in!");
        }

        return chest;
    }

    protected boolean checkLootAndRead(ValueInput compound)
    {
        if (compound.getString("LootTable").isPresent())
        {
            this.lootTable = Identifier.parse(compound.getStringOr("LootTable", ""));
            this.lootTableSeed = compound.getLongOr("LootTableSeed", 0L);
            return true;
        } else
        {
            return false;
        }
    }

    protected boolean checkLootAndWrite(ValueOutput compound)
    {
        if (this.lootTable != null)
        {
            compound.putString("LootTable", this.lootTable.toString());

            if (this.lootTableSeed != 0L)
            {
                compound.putLong("LootTableSeed", this.lootTableSeed);
            }

            return true;
        } else
        {
            return false;
        }
    }

    public void fillWithLoot(Player player)
    {
        if (this.lootTable == null || !(this.getLevel() instanceof ServerLevel level))
        {
            return;
        }

        var key = ResourceKey.create(Registries.LOOT_TABLE, this.lootTable);
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        this.lootTable = null;
        LootParams.Builder parameters = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()));
        if (player != null)
        {
            parameters.withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck());
        }
        table.fill(this, parameters.create(LootContextParamSets.CHEST), this.lootTableSeed);
        this.setChanged();
    }

    public Identifier getLootTable()
    {
        return this.lootTable;
    }

    public void setLootTable(Identifier lootTable, long lootTableSeed)
    {
        this.lootTable = lootTable;
        this.lootTableSeed = lootTableSeed;
        this.setChanged();
    }

    public AABB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            this.renderAABB = new AABB(Vec3.atLowerCornerOf(this.getBlockPos()), Vec3.atLowerCornerOf(this.getBlockPos().offset(1, 2, 1)));
        }
        return this.renderAABB;
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_MEDIUM;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStackIn, Direction direction)
    {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction)
    {
        return false;
    }
}
