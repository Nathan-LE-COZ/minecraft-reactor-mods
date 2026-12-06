package com.newreactors.sim.chem;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NebriumChainTest {

    @Test
    public void enrichissementMk3Seulement() {
        assertFalse(NebriumChain.canEnrich(Tier.MK1));
        assertFalse(NebriumChain.canEnrich(Tier.MK2));
        assertTrue(NebriumChain.canEnrich(Tier.MK3));
    }

    @Test
    public void bilanCentrifugeuseMk3() {
        // 1000 mB fondu -> 100 enrichi + 900 appauvri, pertes MK3 0,1 %
        assertEquals(100, NebriumChain.enrichedMb(Tier.MK3));
        assertEquals(899, NebriumChain.depletedMb(Tier.MK3));
        assertTrue(NebriumChain.enrichedMb(Tier.MK3) + NebriumChain.depletedMb(Tier.MK3) <= NebriumChain.CENTRIFUGE_BATCH_MB);
    }

    @Test
    public void fonderieAvecPertesDuPalier() {
        assertEquals(213, NebriumChain.moltenMb(Tier.MK1));
        assertEquals(250, NebriumChain.moltenMb(Tier.MK3));
    }

    @Test
    public void retraitementAppauvriEnAcideBorique() {
        boolean found = false;
        for (MixRecipe r : MixRecipe.forMachine(MachineType.MIXER)) {
            if ("depleted_nebrium".equals(r.fluidB)) {
                found = true;
                assertEquals("boric_acid", r.fluidOut);
                assertEquals("demineralized_water", r.fluidA);
            }
        }
        assertTrue(found);
    }
}
