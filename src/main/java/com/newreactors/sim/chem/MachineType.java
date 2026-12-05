package com.newreactors.sim.chem;

/** Types de machines de la chaîne de conversion. baseTicks = durée à vitesse 1.0. */
public enum MachineType {
    CRUSHER("crusher", 100),
    LEACHER("leacher", 200),
    CONVERTER("converter", 200),
    CENTRIFUGE("centrifuge", 400),
    SINTER("sinter", 300),
    COOLING_POOL("pool", 6000),
    PUREX("purex", 600),
    DISTILLER("distiller", 200),
    MIXER("mixer", 200),
    FOUNDRY("foundry", 400);

    public final String id;
    public final int baseTicks;

    MachineType(String id, int baseTicks) {
        this.id = id;
        this.baseTicks = baseTicks;
    }
}
