/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import micdoodle8.mods.galacticraft.core.blocks.BlockParaChest;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.ContainerHelper;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import java.util.Collections;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.tile.TileEntityParaChest;


public class EntityParachest extends Entity
{

    private static final EntityDataAccessor<Integer> COLOR =
        SynchedEntityData.defineId(EntityParachest.class, EntityDataSerializers.INT);

    public NonNullList<ItemStack> cargo = NonNullList.create();
    public int fuelLevel;
    private boolean placedChest;

    public EntityParachest(Level world, NonNullList<ItemStack> cargo, int fuelLevel)
    {
        this(GCEntityTypes.PARACHEST.get(), world);
        this.cargo = NonNullList.withSize(cargo.size(), ItemStack.EMPTY);
        Collections.copy(this.cargo, cargo);
        this.placedChest = false;
        this.fuelLevel = fuelLevel;
    }

    public EntityParachest(EntityType<? extends EntityParachest> type, Level world)
    {
        super(type, world);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        builder.define(COLOR, GCDyeColors.toLegacyDamage(DyeColor.WHITE));
    }

    public DyeColor getColor()
    {
        return GCDyeColors.fromLegacyDamage(this.getEntityData().get(COLOR));
    }

    public void setColor(DyeColor color)
    {
        this.getEntityData().set(COLOR, GCDyeColors.toLegacyDamage(color));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount)
    {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        int size = 56;
        if (nbt.read("CargoLength", ExtraCodecs.NBT).isPresent())
        {
            size = nbt.getIntOr("CargoLength", 0);
        }
        this.cargo = NonNullList.withSize(size, ItemStack.EMPTY);

        ContainerHelper.loadAllItems(nbt, this.cargo);

        this.placedChest = nbt.getBooleanOr("placedChest", false);
        this.fuelLevel = nbt.getIntOr("FuelLevel", 0);

        if (nbt.read("color", ExtraCodecs.NBT).isPresent())
        {
            this.setColor(GCDyeColors.fromLegacyDamage(nbt.getIntOr("color", 0)));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        if (this.level().isClientSide())
            return;
        nbt.putInt("CargoLength", this.cargo.size());
        ContainerHelper.saveAllItems(nbt, this.cargo);

        nbt.putBoolean("placedChest", this.placedChest);
        nbt.putInt("FuelLevel", this.fuelLevel);
        nbt.putInt("color", this.getEntityData().get(COLOR));
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.placedChest)
        {
            if (!this.level().isClientSide())
            {
                this.discard();
            }
            return;
        }
        if (this.onGround() && !this.level().isClientSide())
        {
            for (int i = 0; i < 100; i++)
            {
                final int x = Mth.floor(this.getX());
                final int y = Mth.floor(this.getY());
                final int z = Mth.floor(this.getZ());

                if (tryPlaceAtPos(new BlockPos(x, y + i, z)))
                {
                    return;
                }
            }

            for (int size = 1; size < 5; ++size)
            {
                for (int xOff = -size; xOff <= size; xOff++)
                {
                    for (int yOff = -size; yOff <= size; yOff++)
                    {
                        for (int zOff = -size; zOff <= size; zOff++)
                        {
                            final int x = Mth.floor(this.getX()) + xOff;
                            final int y = Mth.floor(this.getY()) + yOff;
                            final int z = Mth.floor(this.getZ()) + zOff;

                            if (tryPlaceAtPos(new BlockPos(x, y, z)))
                            {
                                return;
                            }
                        }
                    }
                }
            }

            this.dropCargo();

            this.placedChest = true;
            this.discard();
            return;
        } else
        {
            this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -0.35));
        }

        this.move(MoverType.SELF, new Vec3(0, this.getDeltaMovement().y, 0));
    }

    private boolean tryPlaceAtPos(BlockPos pos)
    {
        BlockState state = this.level().getBlockState(pos);

        if (state.canBeReplaced())
        {
            if (this.placeChest(pos))
            {
                this.placedChest = true;
                this.discard();
                return true;
            }
        }
        return false;
    }

    private boolean placeChest(BlockPos pos)
    {
        BlockState state = GCBlocks.parachest.defaultBlockState().setValue(BlockParaChest.COLOR, this.getColor());
        if (!this.level().setBlock(pos, state, Block.UPDATE_ALL))
        {
            return false;
        }

        BlockEntity tile = this.level().getBlockEntity(pos);
        if (tile instanceof TileEntityParaChest chest)
        {
            chest.setSizeInventory(Math.max(3, this.cargo.size() + 1));
            chest.color = this.getColor();
            Collections.copy(chest.getInventory(), this.cargo);
            if (this.fuelLevel > 0 && GCFluids.FUEL.source.get() != null)
            {
                chest.fuelTank.fill(new FluidStack(GCFluids.FUEL.source.get(), this.fuelLevel), FluidAction.EXECUTE);
            }
            chest.setChanged();
        }
        else
        {
            this.dropCargo();
        }
        return true;
    }

    private void dropCargo()
    {
        for (ItemStack stack : this.cargo)
        {
            if (!stack.isEmpty())
            {
                this.level().addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack));
            }
        }
    }
}
