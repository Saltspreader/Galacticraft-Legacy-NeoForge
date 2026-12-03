/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.venus.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Containers;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import micdoodle8.mods.galacticraft.core.tile.TileEntityInventory;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootTable;

public class TileEntityCrashedProbe extends TileEntityInventory
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this.getLevel() instanceof ServerLevel level)
        {
            Containers.dropContents(level, pos, this);
            if (this.getDropCore())
            {
                Block.popResource(level, pos, GCItemData.fromLegacyMetadata(VenusItems.basicItem, 1, 2));
            }
        }
        super.preRemoveSideEffects(pos, state);
    }


    private boolean hasCoreToDrop;
    protected Identifier lootTable;
    protected long lootTableSeed;

    public TileEntityCrashedProbe(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.CRASHED_PROBE.get(), pos, state, "container.crashed_probe.name");
        inventory = NonNullList.withSize(6, ItemStack.EMPTY);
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
        var parameters = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()));
        if (player != null)
        {
            parameters.withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck());
        }
        table.fill(this, parameters.create(LootContextParamSets.CHEST), this.lootTableSeed);
        this.setChanged();
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        // Old generated probes did not save a separate core flag.
        this.hasCoreToDrop = nbt.getBooleanOr("ctd", true);
        this.lootTable = null;
        this.lootTableSeed = 0;
        this.inventory = NonNullList.withSize(6, ItemStack.EMPTY);

        if (!this.checkLootAndRead(nbt))
        {
            ContainerHelper.loadAllItems(nbt, this.getInventory());
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putBoolean("ctd", this.hasCoreToDrop);

        if (!this.checkLootAndWrite(nbt))
        {
            ContainerHelper.saveAllItems(nbt, this.getInventory());
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    public ItemStack getItem(int slot)
    {
        this.fillWithLoot(null);
        return super.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int index, int count)
    {
        this.fillWithLoot(null);
        return super.removeItem(index, count);
    }

    @Override
    public ItemStack removeItemNoUpdate(int index)
    {
        this.fillWithLoot(null);
        return super.removeItemNoUpdate(index);
    }

    @Override
    public boolean isEmpty()
    {
        this.fillWithLoot(null);
        return super.isEmpty();
    }

    @Override
    public void clearContent()
    {
        this.fillWithLoot(null);
        super.clearContent();
    }

    public void setDropCore()
    {
        this.hasCoreToDrop = true;
        this.setChanged();
    }

    public boolean getDropCore()
    {
        return this.hasCoreToDrop;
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

    public void setLootTable(Identifier lootTable, long lootTableSeed)
    {
        this.lootTable = lootTable;
        this.lootTableSeed = lootTableSeed;
        this.setChanged();
    }
}
