package com.newreactors.block;

import com.newreactors.sim.power.PowerChain;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Alternateur / sous-station. Reçoit le RF (tampon d'un tick), applique le rendement, pousse vers :
 * - alternateur -> sous-station uniquement ;
 * - sous-station -> réseau (voisins énergie qui ne sont pas des alternateurs/sous-stations).
 */
public class PowerTile extends TileEntity implements ITickable {

    /** Débit max traité par tick (RF/t). */
    public static final int MAX_THROUGHPUT = 20_000_000;

    private int pending;

    private final IEnergyStorage input = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            int accept = Math.min(Math.max(0, maxReceive), MAX_THROUGHPUT - pending);
            if (!simulate) pending += accept;
            return accept;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            return 0; // pas de sortie par extraction : on pousse
        }

        @Override
        public int getEnergyStored() { return pending; }

        @Override
        public int getMaxEnergyStored() { return MAX_THROUGHPUT; }

        @Override
        public boolean canExtract() { return false; }

        @Override
        public boolean canReceive() { return true; }
    };

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        PowerBlock block = block();
        if (block == null) return;

        int out = block.getRole() == PowerBlock.Role.ALTERNATOR
                ? PowerChain.alternatorOutput(pending, block.getCoil())
                : PowerChain.substationOutput(pending);
        pending = 0;
        if (out > 0) push(w, out, block.getRole());
    }

    private void push(World w, int rf, PowerBlock.Role role) {
        int remaining = rf;
        for (EnumFacing f : EnumFacing.values()) {
            if (remaining <= 0) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof TurbineTile) continue;
            boolean toPower = te.getBlockType() instanceof PowerBlock;
            if (role == PowerBlock.Role.ALTERNATOR) {
                // alternateur -> sous-station uniquement
                if (!toPower || ((PowerBlock) te.getBlockType()).getRole() != PowerBlock.Role.SUBSTATION) continue;
            } else if (toPower) {
                continue; // sous-station -> réseau (câbles, machines), jamais vers un autre bloc de la chaîne
            }
            if (!te.hasCapability(CapabilityEnergy.ENERGY, f.getOpposite())) continue;
            IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, f.getOpposite());
            if (target != null) remaining -= target.receiveEnergy(remaining, false);
        }
    }

    private PowerBlock block() {
        if (getWorld() == null) return null;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof PowerBlock ? (PowerBlock) b : null;
    }

    /** Face sans entrée : les câbles s'y connectent (pour recevoir), mais ne peuvent rien y injecter. */
    private final IEnergyStorage closed = new IEnergyStorage() {
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { return 0; }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return 0; }
        @Override public int getMaxEnergyStored() { return 0; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return false; }
    };

    /** Entrée autorisée seulement depuis le maillon précédent : turbine pour l'alternateur, alternateur pour la sous-station. */
    private boolean acceptsFrom(EnumFacing facing) {
        if (facing == null || getWorld() == null) return true;
        PowerBlock self = block();
        if (self == null) return false;
        TileEntity n = getWorld().getTileEntity(getPos().offset(facing));
        if (self.getRole() == PowerBlock.Role.ALTERNATOR) return n instanceof TurbineTile;
        return n != null && n.getBlockType() instanceof PowerBlock
                && ((PowerBlock) n.getBlockType()).getRole() == PowerBlock.Role.ALTERNATOR;
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) return (T) (acceptsFrom(facing) ? input : closed);
        return super.getCapability(capability, facing);
    }
}
