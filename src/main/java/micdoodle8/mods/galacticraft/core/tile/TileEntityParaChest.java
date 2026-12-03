/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.ContainerHelper;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.fml.LogicalSide;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import java.util.Iterator;
import java.util.List;

import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;

import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockParaChest;
import micdoodle8.mods.galacticraft.core.entities.IScaleableFuelLevel;
import micdoodle8.mods.galacticraft.core.inventory.ContainerParaChest;
import micdoodle8.mods.galacticraft.core.inventory.IInventorySettable;
import micdoodle8.mods.galacticraft.core.network.PacketDynamicInventory;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

import io.netty.buffer.ByteBuf;

public class TileEntityParaChest extends TileEntityAdvanced implements IInventorySettable, IScaleableFuelLevel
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


    private final int tankCapacity = 5000;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public FluidTank fuelTank = new FluidTank(this.tankCapacity);

    public boolean adjacentChestChecked = false;
    public float lidAngle;
    public float prevLidAngle;
    public int numUsingPlayers;
    @NetworkedField(targetSide = LogicalSide.CLIENT) public DyeColor color = DyeColor.RED;

    public TileEntityParaChest(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.PARACHEST.get(), pos, state, "container.parachest.name");
        this.color = DyeColor.RED;
        inventory = NonNullList.withSize(3, ItemStack.EMPTY);
    }

    @Override
    public void onLoad()
    {
        if (this.getLevel().isClientSide())
        {
            // Request size + contents information from server
            GalacticraftCore.packetPipeline.sendToServer(new PacketDynamicInventory(this));
        }
    }

    @Override
    public int getScaledFuelLevel(int i)
    {
        final double fuelLevel = this.fuelTank.isEmpty() ? 0 : this.fuelTank.getFluid().getAmount();

        return (int) (fuelLevel * i / this.tankCapacity);
    }

    @Override
    public void setSizeInventory(int size)
    {
        this.inventory = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    protected boolean handleInventory()
    {
        // Custom size loading, so handle in this class
        return false;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        int size = nbt.getIntOr("chestContentLength", 0);
        if ((size - 3) % 18 != 0)
        {
            size += 18 - ((size - 3) % 18);
        }
        this.inventory = NonNullList.withSize(size, ItemStack.EMPTY);

        ContainerHelper.loadAllItems(nbt, this.getInventory());

        if (nbt.read("fuelTank", ExtraCodecs.NBT).isPresent())
        {
            this.fuelTank.readFromNBT(nbt.read("fuelTank", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        }

        if (nbt.read("color", ExtraCodecs.NBT).isPresent())
        {
            this.color = GCDyeColors.fromLegacyDamage(nbt.getIntOr("color", 0));
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        nbt.putInt("chestContentLength", this.getInventory().size());
        ContainerHelper.saveAllItems(nbt, this.getInventory());

        if (!this.fuelTank.isEmpty())
        {
            nbt.store("fuelTank", ExtraCodecs.NBT, this.fuelTank.writeToNBT(new CompoundTag()));
        }

        nbt.putInt("color", GCDyeColors.toLegacyDamage(this.color));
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

    @Override
    public void update()
    {
        super.update();
        if (this.getLevel() instanceof ServerLevel level && this.getBlockState().getValue(BlockParaChest.COLOR) != this.color)
        {
            level.setBlock(this.getBlockPos(), this.getBlockState().setValue(BlockParaChest.COLOR, this.color), Block.UPDATE_CLIENTS);
        }
        float f;

        if (!this.getLevel().isClientSide() && this.numUsingPlayers != 0 && (this.ticks + this.getBlockPos().getX() + this.getBlockPos().getY() + this.getBlockPos().getZ()) % 200 == 0)
        {
            this.numUsingPlayers = 0;
            f = 5.0F;
            List<?> list = this.getLevel().getEntitiesOfClass(Player.class, new AABB(this.getBlockPos().getX() - f, this.getBlockPos().getY() - f, this.getBlockPos().getZ() - f,
                this.getBlockPos().getX() + 1 + f, this.getBlockPos().getY() + 1 + f, this.getBlockPos().getZ() + 1 + f));
            Iterator<?> iterator = list.iterator();

            while (iterator.hasNext())
            {
                Player entityplayer = (Player) iterator.next();

                if (entityplayer.containerMenu instanceof ContainerParaChest menu && menu.getparachestInventory() == this)
                {
                    ++this.numUsingPlayers;
                }
            }
        }

        this.prevLidAngle = this.lidAngle;
        f = 0.1F;
        double d0;

        if (this.numUsingPlayers > 0 && this.lidAngle == 0.0F)
        {
            double d1 = this.getBlockPos().getX() + 0.5D;
            d0 = this.getBlockPos().getZ() + 0.5D;

            this.getLevel().playSound(null, d1, this.getBlockPos().getY() + 0.5D, d0, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
        }

        if (this.numUsingPlayers == 0 && this.lidAngle > 0.0F || this.numUsingPlayers > 0 && this.lidAngle < 1.0F)
        {
            float f1 = this.lidAngle;

            if (this.numUsingPlayers > 0)
            {
                this.lidAngle += f;
            } else
            {
                this.lidAngle -= f;
            }

            if (this.lidAngle > 1.0F)
            {
                this.lidAngle = 1.0F;
            }

            float f2 = 0.5F;

            if (this.lidAngle < f2 && f1 >= f2)
            {
                d0 = this.getBlockPos().getX() + 0.5D;
                double d2 = this.getBlockPos().getZ() + 0.5D;

                this.getLevel().playSound(null, d0, this.getBlockPos().getY() + 0.5D, d2, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F, this.getLevel().getRandom().nextFloat() * 0.1F + 0.9F);
            }

            if (this.lidAngle < 0.0F)
            {
                this.lidAngle = 0.0F;
            }
        }

        if (!this.getLevel().isClientSide())
        {
            this.checkFluidTankTransfer(this.getInventory().size() - 1, this.fuelTank);
        }
    }

    private void checkFluidTankTransfer(int slot, FluidTank tank)
    {
        FluidUtil.tryFillContainerFuel(tank, this.getInventory(), slot);
    }

    @Override
    public boolean triggerEvent(int par1, int par2)
    {
        if (par1 == 1)
        {
            this.numUsingPlayers = par2;
            return true;
        } else
        {
            return super.triggerEvent(par1, par2);
        }
    }

    @Override
    public void startOpen(ContainerUser player)
    {
        if (this.numUsingPlayers < 0)
        {
            this.numUsingPlayers = 0;
        }

        ++this.numUsingPlayers;
        this.getLevel().blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, this.numUsingPlayers);
        this.getLevel().updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock(), null);
        this.getLevel().updateNeighborsAt(this.getBlockPos().below(), this.getBlockState().getBlock(), null);
    }

    @Override
    public void stopOpen(ContainerUser player)
    {
        if (this.getBlockState().getBlock() != null && this.getBlockState().getBlock() instanceof BlockParaChest)
        {
            --this.numUsingPlayers;
            this.getLevel().blockEvent(this.getBlockPos(), this.getBlockState().getBlock(), 1, this.numUsingPlayers);
            this.getLevel().updateNeighborsAt(this.getBlockPos(), this.getBlockState().getBlock(), null);
            this.getLevel().updateNeighborsAt(this.getBlockPos().below(), this.getBlockState().getBlock(), null);
        }
    }

    @Override
    public boolean canPlaceItem(int par1, ItemStack par2ItemStack)
    {
        return true;
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
        this.invalidateChestConnections();
    }

    @Override
    public double getPacketRange()
    {
        return 12.0D;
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
    public void decodePacketdata(ByteBuf buffer)
    {
        DyeColor color = this.color;

        super.decodePacketdata(buffer);

        if (this.getLevel().isClientSide() && color != this.color)
        {
            BlockUtil.refreshBlockRender(this.getLevel(), getBlockPos());
        }
    }
}
