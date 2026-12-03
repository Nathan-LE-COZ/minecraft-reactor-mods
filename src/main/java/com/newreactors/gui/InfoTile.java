package com.newreactors.gui;

/** Bloc à GUI d'information (sans slot) : valeurs entières lues côté serveur, synchronisées par ContainerInfo. */
public interface InfoTile {
    /** Valeurs à afficher ; l'ordre est fixé par le type de GUI (voir GuiInfo). */
    int[] guiValues();
}
