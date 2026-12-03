/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

public class TileEntityTelepadFake extends TileBaseElectricBlock
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onBlockRemoval();
        super.preRemoveSideEffects(pos, state);
    }


    // The the position of the main block
    @NetworkedField(targetSide = LogicalSide.CLIENT) public BlockPos mainBlockPosition;
    private WeakReference<TileEntityShortRangeTelepad> mainTelepad = null;
    @NetworkedField(targetSide = LogicalSide.CLIENT) private boolean canConnect = false;

    public TileEntityTelepadFake(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.TELEPAD_PART.get(), pos, state, "tile.telepadfake.name");
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    @Override
    protected boolean handleInventory()
    {
        return false;
    }

    public void setMainBlock(BlockPos mainBlock)
    {
        this.setMainBlockInternal(mainBlock);

        if (!this.getLevel().isClientSide())
        {
            BlockState state = this.getLevel().getBlockState(this.getBlockPos());
            this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, 3);
        }
    }

    private void setMainBlockInternal(BlockPos mainBlock)
    {
        this.mainBlockPosition = mainBlock;
        this.updateConnectable();
    }

    public void onBlockRemoval()
    {
        TileEntityShortRangeTelepad telepad = this.getBaseTelepad();

        if (telepad != null && this.getLevel().getBlockState(telepad.getBlockPos()).is(telepad.getBlockState().getBlock()))
        {
            BlockUtil.removeMultiblockFromPart(telepad, this);
        }
    }

    public boolean onActivated(Player par5EntityPlayer)
    {
        TileEntityShortRangeTelepad telepad = this.getBaseTelepad();
        return telepad != null && telepad.onActivated(par5EntityPlayer);
    }

    @Override
    public void update()
    {
        super.update();

        TileEntityShortRangeTelepad telepad = this.getBaseTelepad();

        if (telepad != null)
        {
            this.storage.setCapacity(telepad.storage.getCapacityGC());
            this.storage.setMaxExtract(telepad.storage.getMaxExtract());
            this.storage.setMaxReceive(telepad.storage.getMaxReceive());
            this.extractEnergyGC(null, telepad.receiveEnergyGC(null, this.getEnergyStoredGC(), false), false);
        }
    }

    private TileEntityShortRangeTelepad getBaseTelepad()
    {
        if (this.mainBlockPosition == null)
        {
            return null;
        }

        if (mainTelepad == null)
        {
            BlockEntity tileEntity = this.getLevel().getBlockEntity(this.mainBlockPosition);

            if (tileEntity != null)
            {
                if (tileEntity instanceof TileEntityShortRangeTelepad)
                {
                    mainTelepad = new WeakReference<TileEntityShortRangeTelepad>(((TileEntityShortRangeTelepad) tileEntity));
                }
            }
        }

        if (mainTelepad == null)
        {
            this.getLevel().removeBlock(this.mainBlockPosition, false);
        } else
        {
            TileEntityShortRangeTelepad telepad = this.mainTelepad.get();

            if (telepad != null)
            {
                return telepad;
            } else
            {
                this.getLevel().removeBlockEntity(this.getBlockPos());
            }
        }

        return null;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        CompoundTag tagCompound = nbt.read("mainBlockPosition", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        this.setMainBlockInternal(new BlockPos(tagCompound.getIntOr("x", 0), tagCompound.getIntOr("y", 0), tagCompound.getIntOr("z", 0)));
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);

        if (this.mainBlockPosition != null)
        {
            CompoundTag tagCompound = new CompoundTag();
            tagCompound.putInt("x", this.mainBlockPosition.getX());
            tagCompound.putInt("y", this.mainBlockPosition.getY());
            tagCompound.putInt("z", this.mainBlockPosition.getZ());
            nbt.store("mainBlockPosition", ExtraCodecs.NBT, tagCompound);
        }

    }

    @Override
    public double getPacketRange()
    {
        return 30.0D;
    }

    @Override
    public int getPacketCooldown()
    {
        return 50;
    }

    @Override
    public boolean isNetworkedTile()
    {
        return true;
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        if (this.mainBlockPosition == null)
        {
            if (this.getLevel().isClientSide() || !this.resetMainBlockPosition())
            {
                return;
            }
        }
        super.getNetworkedData(sendData);
    }

    private boolean resetMainBlockPosition()
    {
        for (int x = -1; x <= 1; x++)
        {
            for (int z = -1; z <= 1; z++)
            {
                for (int y = -2; y < 1; y += 2)
                {
                    final BlockPos vecToCheck = this.getBlockPos().offset(x, y, z);
                    if (this.getLevel().getBlockEntity(vecToCheck) instanceof TileEntityShortRangeTelepad)
                    {
                        this.setMainBlock(vecToCheck);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return false;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        if (!this.canConnect)
        {
            return null;
        }

        return Direction.UP;
    }

    @Override
    public Direction byIndex()
    {
        return Direction.NORTH;
    }

    @Override
    public ItemStack getBatteryInSlot()
    {
        return ItemStack.EMPTY;
    }

    private void updateConnectable()
    {
        if (this.mainBlockPosition != null)
        {
            if (this.getBlockPos().getX() == mainBlockPosition.getX() && this.getBlockPos().getZ() == mainBlockPosition.getZ())
            {
                if (this.getBlockPos().getY() > mainBlockPosition.getY())
                {
                    // If the block has the same x- and y- coordinates, but is
                    // above the base block, this is the
                    // connectable tile
                    this.canConnect = true;
                    return;
                }
            }
        }

        this.canConnect = false;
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
