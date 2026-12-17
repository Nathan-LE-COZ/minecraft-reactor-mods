package com.newreactors.block;

import com.newreactors.sim.power.EnergyRoute;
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
public class PowerTile extends TileEntity implements ITickable, com.newreactors.gui.InfoTile {

    /** Débit max traité par tick (RF/t). */
    public static final int MAX_THROUGHPUT = 20_000_000;

    private int pending;
    /** Dernier tick traité : RF reçus et RF réellement transmis (GUI). */
    private int lastIn, lastOut;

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
        lastIn = pending;
        pending = 0;
        lastOut = out > 0 ? out - push(w, out, block.getRole()) : 0;
    }

    /** Pousse {@code rf} aux voisins autorisés ; renvoie le reste non transmis. */
    private int push(World w, int rf, PowerBlock.Role role) {
        int remaining = rf;
        for (EnumFacing f : EnumFacing.values()) {
            if (remaining <= 0) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            // alternateur -> sous-station (collée ou par ligne HT) ; sous-station -> réseau BT, batteries, machines
            if (!EnergyRoute.canFeed(node(role), EnergyNodes.classify(te))) continue;
            IEnergyStorage target = Caps.energy(te, f.getOpposite());
            if (target != null) remaining -= target.receiveEnergy(remaining, false);
        }
        return remaining;
    }

    @Override
    public int[] guiValues() {
        PowerBlock b = block();
        boolean alt = b == null || b.getRole() == PowerBlock.Role.ALTERNATOR;
        return new int[] {alt ? 0 : 1, b == null || b.getCoil() == null ? 0 : b.getCoil().ordinal(), lastIn, lastOut};
    }

    private PowerBlock block() {
        if (getWorld() == null) return null;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof PowerBlock ? (PowerBlock) b : null;
    }

    /**
     * Face de sortie : les câbles s'y connectent (pour recevoir), mais ne peuvent rien y injecter.
     * canExtract = vrai (extraction nulle, on pousse) : Mekanism ne raccorde un câble universel qu'à un bloc
     * qui reçoit ou fournit (CableUtils.isOutputter / isAcceptor, vérifié sur Mekanism 9.2.4).
     */
    private final IEnergyStorage closed = new IEnergyStorage() {
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { return 0; }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return 0; }
        @Override public int getMaxEnergyStored() { return 0; }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return false; }
    };

    private static EnergyRoute.Node node(PowerBlock.Role role) {
        return role == PowerBlock.Role.ALTERNATOR ? EnergyRoute.Node.ALTERNATOR : EnergyRoute.Node.SUBSTATION;
    }

    /**
     * Entrée autorisée seulement depuis le maillon précédent : turbine ou arbre pour l'alternateur,
     * alternateur ou ligne HT pour la sous-station.
     */
    private boolean acceptsFrom(EnumFacing facing) {
        if (facing == null || getWorld() == null) return true;
        PowerBlock self = block();
        if (self == null) return false;
        TileEntity n = getWorld().getTileEntity(getPos().offset(facing));
        return EnergyRoute.canFeed(EnergyNodes.classify(n), node(self.getRole()));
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
