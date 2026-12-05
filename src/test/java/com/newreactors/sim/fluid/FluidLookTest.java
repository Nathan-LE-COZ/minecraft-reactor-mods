package com.newreactors.sim.fluid;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FluidLookTest {

    @Test
    public void eauEtVapeursTranslucides() {
        assertTrue(FluidLook.isTranslucent("demineralized_water"));
        assertTrue(FluidLook.isTranslucent("clean_steam"));
        assertTrue(FluidLook.alpha("clean_steam") < FluidLook.alpha("demineralized_water"));
    }

    @Test
    public void nebriumEtUf6Opaques() {
        for (String n : new String[] {"molten_nebrium", "enriched_nebrium", "depleted_nebrium", "uf6_natural"}) {
            assertFalse(n, FluidLook.isTranslucent(n));
            assertEquals(255, FluidLook.alpha(n));
        }
        assertEquals(255, FluidLook.alpha(null));
    }
}
