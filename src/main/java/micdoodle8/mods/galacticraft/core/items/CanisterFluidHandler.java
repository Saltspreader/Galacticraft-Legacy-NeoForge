package micdoodle8.mods.galacticraft.core.items;

import java.util.Objects;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Applies the canister's legacy metadata changes through NeoForge's transactional item access. */
public final class CanisterFluidHandler implements ResourceHandler<FluidResource>
{
    private final ItemAccess access;

    public CanisterFluidHandler(ItemAccess access)
    {
        this.access = access;
    }

    private ItemCanisterGenericHandler canister()
    {
        return new ItemCanisterGenericHandler(this.access.getResource().toStack(this.access.getAmount()));
    }

    @Override
    public int size()
    {
        return 1;
    }

    @Override
    public FluidResource getResource(int index)
    {
        Objects.checkIndex(index, 1);
        return FluidResource.of(canister().getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        Objects.checkIndex(index, 1);
        return canister().getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        Objects.checkIndex(index, 1);
        return canister().getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        Objects.checkIndex(index, 1);
        return canister().isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, 1);
        return insert(resource, amount, transaction);
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction)
    {
        TransferPreconditions.checkNonNegative(amount);
        var canister = canister();
        int inserted = canister.fill(resource.toStack(amount), FluidAction.EXECUTE);
        return inserted > 0 && exchange(canister, transaction) ? inserted : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, 1);
        return extract(resource, amount, transaction);
    }

    @Override
    public int extract(FluidResource resource, int amount, TransactionContext transaction)
    {
        TransferPreconditions.checkNonNegative(amount);
        var canister = canister();
        int extracted = canister.drain(resource.toStack(amount), FluidAction.EXECUTE).getAmount();
        return extracted > 0 && exchange(canister, transaction) ? extracted : 0;
    }

    private boolean exchange(ItemCanisterGenericHandler canister, TransactionContext transaction)
    {
        return this.access.exchange(ItemResource.of(canister.getContainer()), 1, transaction) == 1;
    }
}
