package com.newreactors.sim.reactor;

/** Turbines : débit vapeur max par tick (mB) et capacité du réservoir. RF = mB × SteamCycle.RF_PER_MB. */
public enum TurbineTier {
    MK1(1_000, 10_000),
    MK2(10_000, 100_000),
    MK3(5_000_000, 10_000_000);

    public final int maxSteamPerTick;
    public final int tankCapacity;

    TurbineTier(int maxSteamPerTick, int tankCapacity) {
        this.maxSteamPerTick = maxSteamPerTick;
        this.tankCapacity = tankCapacity;
    }
}
