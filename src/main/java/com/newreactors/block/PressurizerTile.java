package com.newreactors.block;

import com.newreactors.sim.reactor.ReactorAuxRules;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Pressuriseur MK3 : consommateur du réseau BT (câble BT, batterie, sous-station).
 * Le contrôleur en dessous tire {@link ReactorAuxRules#PRESSURIZER_RF_PER_TICK} par tick ; sans énergie il ne régule plus.
 */
public class PressurizerTile extends TileEntity {

    private int energy;

    public int getEnergy() { return energy; }

    /** Tire la consommation d'un tick si le pressuriseur est allumé. @return vrai s'il régule ce tick. */
    public boolean draw(boolean switchedOn) {
        if (!ReactorAuxRules.pressurizerActive(switchedOn, energy)) return false;
        energy -= ReactorAuxRules.PRESSURIZER_RF_PER_TICK;
        markDirty();
        return true;
    }

    private final IEnergyStorage storage = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int max, boolean simulate) {
            int n = Math.max(0, Math.min(max, ReactorAuxRules.PRESSURIZER_BUFFER - energy));
            if (!simulate && n > 0) { energy += n; markDirty(); }
            return n;
        }
        @Override public int extractEnergy(int max, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return energy; }
        @Override public int getMaxEnergyStored() { return ReactorAuxRules.PRESSURIZER_BUFFER; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) return (T) storage;
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("energy", energy);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        energy = tag.getInteger("energy");
    }
}
