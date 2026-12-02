package com.newreactors.gui;

import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;

/**
 * Synchro des valeurs de GUI : en 1.10.2 la propriété de fenêtre est envoyée en short (16 bits signés).
 * Un int est donc envoyé en deux moitiés : id*2 = 16 bits bas, id*2+1 = 16 bits hauts.
 */
public final class IntSync {

    private IntSync() {}

    public static void send(IContainerListener l, Container c, int id, int value) {
        l.sendProgressBarUpdate(c, id * 2, value & 0xFFFF);
        l.sendProgressBarUpdate(c, id * 2 + 1, (value >>> 16) & 0xFFFF);
    }

    /** Recompose la valeur à partir de la moitié reçue ; renvoie la nouvelle valeur complète. */
    public static int receive(int current, int rawId, int half) {
        int h = half & 0xFFFF;
        return (rawId & 1) == 0 ? (current & 0xFFFF0000) | h : (current & 0x0000FFFF) | (h << 16);
    }
}
