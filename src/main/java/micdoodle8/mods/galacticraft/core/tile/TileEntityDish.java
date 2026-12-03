/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.client.multiplayer.ClientLevel;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectrical;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;

public class TileEntityDish extends TileBaseUniversalElectrical implements IMultiBlock, IDisableableMachine, IInventoryDefaults, WorldlyContainer, IConnector
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onDestroy(this);
        super.preRemoveSideEffects(pos, state);
    }


    public float targetAngle;
    public float currentAngle;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public boolean disabled = false;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public int disableCooldown = 0;

    private boolean initialised = false;

    public TileEntityDish(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.RADIO_TELESCOPE.get(), pos, state, "tile.satellitedish.name");
        this.storage.setMaxExtract(100);
        this.setTierGC(1);
        inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    public float rotation(float partial)
    {
        return (this.ticks + partial) / 12;
    }

    public float elevation(float partial)
    {
        return (Mth.sin(rotation(partial) / 40) + 1.0F) * 22.5F;
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.initialised)
        {
            this.initialised = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }

        if (!this.getLevel().isClientSide())
        {
            if (this.disableCooldown > 0)
            {
                this.disableCooldown--;
            }
        }

        float sunAngle = WorldUtil.sunAngle(this.getLevel()) - 0.7845194F;
        float celestialAngle = (sunAngle < 0.0F ? sunAngle + 1.0F : sunAngle) * 360.0F;

        celestialAngle %= 360;

        {
            if (celestialAngle > 30 && celestialAngle < 150)
            {
                float difference = this.targetAngle - celestialAngle;

                this.targetAngle -= difference / 20.0F;
            } else if (!this.getLevel().isBrightOutside() || this.getLevel().isRaining() || this.getLevel().isThundering())
            {
                this.targetAngle = 77.5F + 180.0F;
            } else if (celestialAngle < 50)
            {
                this.targetAngle = 50;
            } else if (celestialAngle > 150)
            {
                this.targetAngle = 150;
            }
        }

        float difference = this.targetAngle - this.currentAngle;

        this.currentAngle += difference / 20.0F;
    }

    protected boolean initialiseMultiTiles(BlockPos pos, Level world)
    {
        // Client can create its own fake blocks and tiles - no need for
        // networking in 1.8+
        if (world.isClientSide())
            this.onCreate(world, pos);

        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(pos, positions);
        boolean result = true;
        for (BlockPos vecToAdd : positions)
        {
            BlockEntity tile = world.getBlockEntity(vecToAdd);
            if (tile instanceof TileEntityMulti)
            {
                ((TileEntityMulti) tile).mainBlockPosition = pos;
            } else
            {
                result = false;
            }
        }
        return result;
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        return false;    
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return EnumBlockMultiType.DISH_LARGE;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = this.getLevel().getMaxY();
        int y = placedPosition.getY();

        if (++y > buildHeight)
        {
            return;
        }
        positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));

        if (++y > buildHeight)
        {
            return;
        }
        positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));

        if (++y > buildHeight)
        {
            return;
        }
        positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));

        if (++y > buildHeight)
        {
            return;
        }
        for (int x = -1; x < 2; x++)
        {
            for (int z = -1; z < 2; z++)
            {
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }

        if (++y > buildHeight)
        {
            return;
        }
        for (int x = -1; x < 2; x++)
        {
            for (int z = -1; z < 2; z++)
            {
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }

        if (++y > buildHeight)
        {
            return;
        }
        for (int x = -3; x < 4; x++)
        {
            for (int z = -3; z < 4; z++)
            {
                if (Math.abs(x) + Math.abs(z) == 6)
                    continue;
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }

        if (++y > buildHeight)
        {
            return;
        }
        for (int x = -3; x < 4; x++)
        {
            for (int z = -3; z < 4; z++)
            {
                if (Math.abs(x) + Math.abs(z) == 6)
                    continue;
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }

        if (++y > buildHeight)
        {
            return;
        }
        for (int x = -2; x < 3; x++)
        {
            for (int z = -2; z < 3; z++)
            {
                if (Math.abs(x) + Math.abs(z) == 4)
                    continue;
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }

    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        final BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock && (EnumBlockMultiType) stateAt.getValue(BlockMulti.MULTI_TYPE) == EnumBlockMultiType.DISH_LARGE)
            {
                if (this.getLevel() instanceof ClientLevel client && client.getRandom().nextDouble() < 0.05D)
                {
                    client.addDestroyBlockEffect(pos, stateAt);
                }
                this.getLevel().removeBlock(pos, false);
            }
        }
        BlockUtil.destroyIfStillPlaced(this, true);
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.storage.setCapacity(nbt.getFloatOr("maxEnergy", 0.0F));
        this.currentAngle = nbt.getFloatOr("currentAngle", 0.0F);
        this.targetAngle = nbt.getFloatOr("targetAngle", 0.0F);
        this.setDisabled(0, nbt.getBooleanOr("disabled", false));
        this.disableCooldown = nbt.getIntOr("disabledCooldown", 0);

        this.initialised = false;
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putFloat("maxEnergy", this.getMaxEnergyStoredGC());
        nbt.putFloat("currentAngle", this.currentAngle);
        nbt.putFloat("targetAngle", this.targetAngle);
        nbt.putInt("disabledCooldown", this.disableCooldown);
        nbt.putBoolean("disabled", this.getDisabled(0));

    }

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown == 0)
        {
            this.disabled = disabled;
            this.disableCooldown = 20;
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        return this.disabled;
    }

    public int getScaledElecticalLevel(int i)
    {
        return (int) Math.floor(this.getEnergyStoredGC() * i / this.getMaxEnergyStoredGC());
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return slotID == 0;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemstack);
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0};
    }
}
