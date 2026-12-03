package micdoodle8.mods.galacticraft.core.wrappers;

import java.util.List;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Preserves the machine's sided fluid routing and snapshots all tanks it can modify. */
public final class BlockFluidHandler extends SnapshotJournal<List<BlockFluidHandler.TankContents>>
        implements ResourceHandler<FluidResource>
{
    private final BlockEntity entity;
    private final IFluidHandlerWrapper machine;
    private final FluidHandlerWrapper sided;

    public BlockFluidHandler(BlockEntity entity, IFluidHandlerWrapper machine, Direction side)
    {
        this.entity = entity;
        this.machine = machine;
        this.sided = new FluidHandlerWrapper(machine, side);
    }

    @Override
    public int size()
    {
        return this.sided.getTanks();
    }

    @Override
    public FluidResource getResource(int index)
    {
        Objects.checkIndex(index, size());
        return FluidResource.of(this.sided.getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        Objects.checkIndex(index, size());
        return this.sided.getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        Objects.checkIndex(index, size());
        return this.sided.getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        Objects.checkIndex(index, size());
        return this.sided.isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, size());
        return isValid(index, resource) ? insert(resource, amount, transaction) : 0;
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction)
    {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidStack stack = resource.toStack(amount);
        if (this.entity.isRemoved())
        {
            return 0;
        }
        if (this.entity instanceof TileEntityFluidPipe pipe && pipe.getNetwork() instanceof FluidNetwork network)
        {
            return network.insertFluid(stack, transaction);
        }
        if (this.sided.fill(stack, FluidAction.SIMULATE) <= 0)
        {
            return 0;
        }
        updateSnapshots(transaction);
        return this.sided.fill(stack, FluidAction.EXECUTE);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, size());
        return getResource(index).equals(resource) ? extract(resource, amount, transaction) : 0;
    }

    @Override
    public int extract(FluidResource resource, int amount, TransactionContext transaction)
    {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        FluidStack stack = resource.toStack(amount);
        if (this.entity.isRemoved() || this.sided.drain(stack, FluidAction.SIMULATE).isEmpty())
        {
            return 0;
        }
        updateSnapshots(transaction);
        return this.sided.drain(stack, FluidAction.EXECUTE).getAmount();
    }

    @Override
    protected List<TankContents> createSnapshot()
    {
        return this.machine.getTransferTanks().stream()
                .map(tank -> new TankContents(tank, tank.getFluid().copy()))
                .toList();
    }

    @Override
    protected void revertToSnapshot(List<TankContents> snapshot)
    {
        snapshot.forEach(contents -> contents.tank().setFluid(contents.fluid()));
    }

    @Override
    protected void onRootCommit(List<TankContents> snapshot)
    {
        this.entity.setChanged();
    }

    record TankContents(FluidTank tank, FluidStack fluid) { }
}
