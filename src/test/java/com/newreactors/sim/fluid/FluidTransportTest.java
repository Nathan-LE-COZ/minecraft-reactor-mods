package com.newreactors.sim.fluid;

import org.junit.Test;

import static com.newreactors.sim.fluid.FluidTransport.Carrier.NEBRIUM;
import static com.newreactors.sim.fluid.FluidTransport.Carrier.STEEL;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FluidTransportTest {

    @Test
    public void acierRefuseLeNebrium() {
        for (String n : new String[] {"molten_nebrium", "enriched_nebrium", "depleted_nebrium"}) {
            assertFalse(n, FluidTransport.accepts(STEEL, n));
            assertTrue(n, FluidTransport.accepts(NEBRIUM, n));
        }
    }

    @Test
    public void reservoirsAcceptentTout() {
        for (String n : new String[] {"molten_nebrium", "enriched_nebrium", "depleted_nebrium", "water", "clean_steam"}) {
            assertTrue(n, FluidTransport.tankAccepts(STEEL, n));
            assertTrue(n, FluidTransport.tankAccepts(NEBRIUM, n));
        }
        assertFalse(FluidTransport.tankAccepts(STEEL, null));
    }

    @Test
    public void lesDeuxPortentLesAutresFluides() {
        for (String n : new String[] {"water", "demineralized_water", "clean_steam", "boric_acid"}) {
            assertTrue(FluidTransport.accepts(STEEL, n));
            assertTrue(FluidTransport.accepts(NEBRIUM, n));
        }
        assertFalse(FluidTransport.accepts(STEEL, null));
    }

    @Test
    public void capacites() {
        assertEquals(16_000, FluidTransport.capacity(STEEL));
        assertEquals(64_000, FluidTransport.capacity(NEBRIUM));
    }

    @Test
    public void niveauRendu() {
        assertEquals(0, FluidTransport.level(0, 16_000), 1e-9);
        assertEquals(1 / 16.0, FluidTransport.level(1, 16_000), 1e-9);
        assertEquals(0.5, FluidTransport.level(8_000, 16_000), 1e-9);
        assertEquals(1.0, FluidTransport.level(20_000, 16_000), 1e-9);
    }

    @Test
    public void comparateur() {
        assertEquals(0, FluidTransport.comparator(0, 16_000));
        assertEquals(1, FluidTransport.comparator(1, 16_000));
        assertEquals(15, FluidTransport.comparator(16_000, 16_000));
    }

    @Test
    public void sortieSelonEtat() {
        assertTrue(FluidTransport.outputDown(false));
        assertFalse(FluidTransport.outputDown(true));
    }
}
