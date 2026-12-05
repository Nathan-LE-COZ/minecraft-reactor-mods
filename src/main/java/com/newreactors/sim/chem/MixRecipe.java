package com.newreactors.sim.chem;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Recette chimique (distillateur, mélangeur). Noms = registry names (fluides : nom du fluide ; items : nom sans mod).
 * itemIn : item consommé dans le slot d'entrée (null = aucun). fluidB : second fluide (null = aucun).
 */
public final class MixRecipe {

    public final MachineType machine;
    public final String itemIn;
    public final String fluidA;
    public final int mbA;
    public final String fluidB;
    public final int mbB;
    public final String fluidOut;
    public final int mbOut;

    public MixRecipe(MachineType machine, String itemIn, String fluidA, int mbA,
                     String fluidB, int mbB, String fluidOut, int mbOut) {
        this.machine = machine;
        this.itemIn = itemIn;
        this.fluidA = fluidA;
        this.mbA = mbA;
        this.fluidB = fluidB;
        this.mbB = mbB;
        this.fluidOut = fluidOut;
        this.mbOut = mbOut;
    }

    /** Toutes les recettes chimiques du mod. */
    public static final List<MixRecipe> ALL = Collections.unmodifiableList(Arrays.asList(
            // Distillateur : eau brute -> eau déminéralisée
            new MixRecipe(MachineType.DISTILLER, null, "water", 1000, null, 0, "demineralized_water", 1000),
            // Mélangeur : eau déminéralisée + soufre -> acide sulfurique
            new MixRecipe(MachineType.MIXER, "sulfur_dust", "demineralized_water", 1000, null, 0, "sulfuric_acid", 1000),
            // Acide sulfurique + fluorite -> acide fluorhydrique
            new MixRecipe(MachineType.MIXER, "fluorite_dust", "sulfuric_acid", 1000, null, 0, "hydrofluoric_acid", 1000),
            // Eau déminéralisée + bore -> acide borique
            new MixRecipe(MachineType.MIXER, "boron_dust", "demineralized_water", 1000, null, 0, "boric_acid", 1000),
            // Acide sulfurique 500 mB + eau 500 mB + graphite -> solvant TBP
            new MixRecipe(MachineType.MIXER, "graphite", "sulfuric_acid", 500, "demineralized_water", 500, "tbp_solvent", 1000),
            // Retraitement du Nébrium appauvri : eau déminéralisée + appauvri (2e entrée) -> acide borique
            new MixRecipe(MachineType.MIXER, null, "demineralized_water", 1000, "depleted_nebrium", 1000, "boric_acid", 1000)
    ));

    /** Première recette applicable à ce type de machine (le filtrage fluides/items est fait par l'appelant). */
    public static List<MixRecipe> forMachine(MachineType type) {
        java.util.ArrayList<MixRecipe> out = new java.util.ArrayList<>();
        for (MixRecipe r : ALL) if (r.machine == type) out.add(r);
        return out;
    }
}
