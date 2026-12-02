package com.newreactors.sim.chem;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MachineStatusTest {

    @Test
    public void etats() {
        assertEquals(MachineStatus.ACTIVE, MachineStatus.of(true, true, true, false));
        assertEquals(MachineStatus.WAITING, MachineStatus.of(true, true, false, false)); // pas d'énergie
        assertEquals(MachineStatus.OFF, MachineStatus.of(false, false, false, false));
        assertEquals(MachineStatus.BLOCKED, MachineStatus.of(true, false, false, true));
        assertEquals(MachineStatus.WAITING, MachineStatus.of(true, false, false, false)); // ingrédient manquant
    }

    @Test
    public void ordreDesLed() {
        assertEquals(0, MachineStatus.OFF.ordinal());
        assertEquals(1, MachineStatus.ACTIVE.ordinal());
        assertEquals(2, MachineStatus.WAITING.ordinal());
        assertEquals(3, MachineStatus.BLOCKED.ordinal());
        assertEquals(MachineStatus.OFF, MachineStatus.byOrdinal(42));
    }
}
