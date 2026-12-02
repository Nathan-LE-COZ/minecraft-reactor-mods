package com.newreactors.sim.chem;

import org.junit.Test;

import static org.junit.Assert.*;

public class MixRecipeTest {

    @Test
    public void everyRecipeHasPositiveAmounts() {
        for (MixRecipe r : MixRecipe.ALL) {
            assertTrue(r.mbA > 0);
            assertTrue(r.mbOut > 0);
            assertNotNull(r.fluidA);
            assertNotNull(r.fluidOut);
            if (r.fluidB != null) assertTrue(r.mbB > 0);
        }
    }

    @Test
    public void tbpRecipeNeedsTwoFluidsAndSulfuricAcid() {
        boolean found = false;
        for (MixRecipe r : MixRecipe.forMachine(MachineType.MIXER)) {
            if (r.fluidOut.equals("tbp_solvent")) {
                found = true;
                assertEquals("sulfuric_acid", r.fluidA);
                assertEquals("demineralized_water", r.fluidB);
                assertEquals(1000, r.mbA + r.mbB);
            }
        }
        assertTrue(found);
    }

    @Test
    public void distillerProducesDemineralizedWater() {
        assertEquals(1, MixRecipe.forMachine(MachineType.DISTILLER).size());
        assertEquals("demineralized_water", MixRecipe.forMachine(MachineType.DISTILLER).get(0).fluidOut);
    }
}
