package dev.simulated_team.simulated.fabric.transfer;

import dev.simulated_team.simulated.multiloader.tanks.CFluidType;
import dev.simulated_team.simulated.multiloader.tanks.SingleTank;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;

import java.util.Collections;
import java.util.Iterator;

public final class SingleTankStorage extends SnapshotParticipant<SingleTankStorage.Snapshot>
        implements Storage<FluidVariant>, StorageView<FluidVariant> {
    private final SingleTank tank;

    public SingleTankStorage(final SingleTank tank) {
        this.tank = tank;
    }

    @Override
    public long insert(final FluidVariant resource, final long maxAmount, final TransactionContext transaction) {
        // PORT-NOTE(mc26.1): go through the tank's own insert (like upstream's NeoForge wrapper), so subclasses such as
        // DockingConnectorTank can route the fluid to their partner tank. Snapshots are taken just before the change.
        final CFluidType type = new CFluidType(resource.getFluid(), resource.getComponentsPatch());
        return this.tank.insert(type, maxAmount, false, () -> this.updateSnapshots(transaction));
    }

    @Override
    public long extract(final FluidVariant resource, final long maxAmount, final TransactionContext transaction) {
        final CFluidType type = new CFluidType(resource.getFluid(), resource.getComponentsPatch());
        return this.tank.extract(type, maxAmount, false, () -> this.updateSnapshots(transaction));
    }

    @Override
    public boolean isResourceBlank() {
        return this.tank.type.isBlank();
    }

    @Override
    public FluidVariant getResource() {
        return this.isResourceBlank() ? FluidVariant.blank() : FluidVariant.of(this.tank.type.fluid(), this.tank.type.data());
    }

    @Override
    public long getAmount() {
        return this.tank.amount;
    }

    @Override
    public long getCapacity() {
        return this.tank.capacity;
    }

    @Override
    public Iterator<StorageView<FluidVariant>> iterator() {
        return Collections.<StorageView<FluidVariant>>singleton(this).iterator();
    }

    @Override
    protected Snapshot createSnapshot() {
        final var snapshot = this.tank.createSnapshot();
        return new Snapshot(snapshot.getA(), snapshot.getB());
    }

    @Override
    protected void readSnapshot(final Snapshot snapshot) {
        this.tank.readSnapshot(snapshot.type(), snapshot.amount());
    }

    record Snapshot(CFluidType type, long amount) {
    }
}
