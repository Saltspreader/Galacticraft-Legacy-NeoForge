/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.fluids.FluidStack;

import micdoodle8.mods.galacticraft.api.entity.ICargoEntity;
import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.entity.IFuelable;
import micdoodle8.mods.galacticraft.api.entity.ILandable;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;

public class TileEntityLandingPad extends TileEntityMulti implements IMultiBlock, IFuelable, IFuelDock, ICargoEntity
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        BlockUtil.removeMultiblockFromPart(this, this);
        super.preRemoveSideEffects(pos, state);
    }


	public TileEntityLandingPad(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.FULL_LANDING_PAD.get(), pos, state);
	}

	private IDockable	dockedEntity;
	private boolean		initialised;

	public void update()
	{
		if (!this.initialised)
		{
			if (!this.getLevel().isClientSide())
				this.onCreate(this.getLevel(), this.getBlockPos());
			this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
			this.initialised = true;
		}

		if (!this.getLevel().isClientSide())
		{
			final List<Entity> list = this.getLevel().getEntitiesOfClass(Entity.class, new AABB(this.getBlockPos().getX() - 0.5D, this.getBlockPos().getY(), this.getBlockPos().getZ() - 0.5D, this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 1.0D, this.getBlockPos().getZ() + 0.5D));

			boolean docked = false;

			for (final Object o : list)
			{
				if (o instanceof IDockable && !((Entity) o).isRemoved())
				{
					final IDockable fuelable = (IDockable) o;

					if (!fuelable.inFlight())
					{
						docked = true;

						if (fuelable != this.dockedEntity && fuelable.isDockValid(this))
						{
							if (fuelable instanceof ILandable)
							{
								((ILandable) fuelable).landEntity(this.getBlockPos());
							}
							else
							{
								fuelable.setPad(this);
							}
						}

						break;
					}
				}
			}

			if (!docked)
			{
				this.dockedEntity = null;
			}
		}
	}

	//    @Override
	//    public boolean canUpdate()
	//    {
	//        return true;
	//    }

	@Override
	public boolean onActivated(Player entityPlayer)
	{
		return false;
	}

	@Override
	public void onCreate(Level world, BlockPos placedPosition)
	{
		this.mainBlockPosition = placedPosition;
		this.setChanged();

		List<BlockPos> positions = new ArrayList<>();
		this.getPositions(placedPosition, positions);
		((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
	}

	@Override
	public BlockMulti.EnumBlockMultiType getMultiType()
	{
		return EnumBlockMultiType.ROCKET_PAD;
	}

	@Override
	public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
	{
		int y = placedPosition.getY();
		for (int x = -1; x < 2; x++)
		{
			for (int z = -1; z < 2; z++)
			{
				if (x == 0 && z == 0)
					continue;
				positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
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

			if (stateAt.getBlock() == GCBlocks.fakeBlock && stateAt.getValue(BlockMulti.MULTI_TYPE) == EnumBlockMultiType.ROCKET_PAD)
			{

				this.getLevel().destroyBlock(pos, false);
			}
		}
		if (callingBlock != this)
        {
            BlockUtil.destroyIfStillPlaced(this, true);
        }

		if (this.dockedEntity != null)
		{
			this.dockedEntity.onPadDestroyed();
			this.dockedEntity = null;
		}

	}

	@Override
	public int addFuel(FluidStack liquid, boolean doFill)
	{
		if (this.dockedEntity != null)
		{
			return this.dockedEntity.addFuel(liquid, doFill);
		}

		return 0;
	}

	@Override
	public FluidStack removeFuel(int amount)
	{
		if (this.dockedEntity != null)
		{
			return this.dockedEntity.removeFuel(amount);
		}

		return null;
	}

	@Override
	public HashSet<ILandingPadAttachable> getConnectedTiles()
	{
		HashSet<ILandingPadAttachable> connectedTiles = new HashSet<>();

		for (int x = this.getBlockPos().getX() - 1; x < this.getBlockPos().getX() + 2; x++)
		{
			this.testConnectedTile(x, this.getBlockPos().getZ() - 2, connectedTiles);
			this.testConnectedTile(x, this.getBlockPos().getZ() + 2, connectedTiles);
		}

		for (int z = this.getBlockPos().getZ() - 1; z < this.getBlockPos().getZ() + 2; z++)
		{
			this.testConnectedTile(this.getBlockPos().getX() - 2, z, connectedTiles);
			this.testConnectedTile(this.getBlockPos().getX() + 2, z, connectedTiles);
		}

		return connectedTiles;
	}

	private void testConnectedTile(int x, int z, HashSet<ILandingPadAttachable> connectedTiles)
	{
		BlockPos testPos = new BlockPos(x, this.getBlockPos().getY(), z);
		if (!this.getLevel().hasChunkAt(testPos))
			return;

		final BlockEntity tile = this.getLevel().getBlockEntity(testPos);

		if (tile instanceof ILandingPadAttachable && ((ILandingPadAttachable) tile).canAttachToLandingPad(this.getLevel(), this.getBlockPos()))
		{
			connectedTiles.add((ILandingPadAttachable) tile);
			if (tile instanceof TileEntityLaunchController)
			{
				((TileEntityLaunchController) tile).setAttachedPad(this);
			}
		}
	}

	@Override
	public EnumCargoLoadingState addCargo(ItemStack stack, boolean doAdd)
	{
		if (this.dockedEntity != null)
		{
			return this.dockedEntity.addCargo(stack, doAdd);
		}

		return EnumCargoLoadingState.NOTARGET;
	}

	@Override
	public RemovalResult removeCargo(boolean doRemove)
	{
		if (this.dockedEntity != null)
		{
			return this.dockedEntity.removeCargo(doRemove);
		}

		return new RemovalResult(EnumCargoLoadingState.NOTARGET, ItemStack.EMPTY);
	}

	@Override
	public AABB getRenderBoundingBox()
	{
		return new AABB(getBlockPos().getX() - 1, getBlockPos().getY(), getBlockPos().getZ() - 1, getBlockPos().getX() + 2, getBlockPos().getY() + 0.4D, getBlockPos().getZ() + 2);
	}

	@Override
	public boolean isBlockAttachable(BlockGetter world, BlockPos pos)
	{
		BlockEntity tile = world.getBlockEntity(pos);

		if (tile != null && tile instanceof ILandingPadAttachable)
		{
			return ((ILandingPadAttachable) tile).canAttachToLandingPad(world, this.getBlockPos());
		}

		return false;
	}

	@Override
	public IDockable getDockedEntity()
	{
		return this.dockedEntity;
	}

	@Override
	public void dockEntity(IDockable entity)
	{
		this.dockedEntity = entity;
	}
}
