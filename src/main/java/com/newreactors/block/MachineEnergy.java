package com.newreactors.block;

import net.minecraftforge.energy.EnergyStorage;

/** Stockage FE interne : reçu par l'extérieur, consommé uniquement par la machine (pas d'extraction externe). */
public class MachineEnergy extends EnergyStorage {
    public MachineEnergy(int capacity, int maxReceive) {
        super(capacity, maxReceive, 0);
    }

    /** Applique la capacité et le débit d'entrée propres au palier (RF/t × 200 ticks de buffer). */
    public void configure(int newCapacity, int newMaxReceive) {
        this.capacity = newCapacity;
        this.maxReceive = newMaxReceive;
        this.energy = Math.min(this.energy, newCapacity);
    }

    /** Définit directement le stock (chargement NBT). */
    public void setStored(int value) {
        energy = Math.max(0, Math.min(capacity, value));
    }

    /** Consomme {@code amount} FE si disponibles. */
    public boolean consume(int amount) {
        if (energy < amount) {
            return false;
        }
        energy -= amount;
        return true;
    }
}
