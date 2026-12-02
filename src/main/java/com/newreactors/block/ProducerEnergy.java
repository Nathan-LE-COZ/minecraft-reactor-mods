package com.newreactors.block;

import net.minecraftforge.energy.IEnergyStorage;

/**
 * Sortie électrique directe du réacteur : pas de buffer. Chaque tick, le contrôleur fixe le débit
 * disponible (RF/t) ; les câbles/consommateurs extraient ce qu'ils veulent dans la limite du débit.
 */
public class ProducerEnergy implements IEnergyStorage {

    private int available;

    public void setRate(int rfPerTick) {
        this.available = Math.max(0, rfPerTick);
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return 0; // production seule
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        int out = Math.min(Math.max(0, maxExtract), available);
        if (!simulate) {
            available -= out;
        }
        return out;
    }

    @Override
    public int getEnergyStored() {
        return available;
    }

    @Override
    public int getMaxEnergyStored() {
        return available;
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean canReceive() {
        return false;
    }
}
