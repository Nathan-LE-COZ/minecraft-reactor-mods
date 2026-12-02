package com.newreactors.sim.chem;

/**
 * État affiché d'une machine (LED + ligne « État » du GUI). L'ordre suit les sprites LED :
 * arrêt, actif, attente, bloqué.
 */
public enum MachineStatus {
    /** Rien à traiter. */
    OFF,
    /** Le cycle avance. */
    ACTIVE,
    /** Entrée présente mais il manque un ingrédient, ou l'énergie. */
    WAITING,
    /** Entrée présente mais une sortie est pleine. */
    BLOCKED;

    public static MachineStatus of(boolean hasInput, boolean canRun, boolean powered, boolean outputFull) {
        if (canRun) return powered ? ACTIVE : WAITING;
        if (!hasInput) return OFF;
        return outputFull ? BLOCKED : WAITING;
    }

    public static MachineStatus byOrdinal(int i) {
        MachineStatus[] v = values();
        return i >= 0 && i < v.length ? v[i] : OFF;
    }
}
