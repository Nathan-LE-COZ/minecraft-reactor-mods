package com.newreactors.sim.rad;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ShieldingModelTest {

    @Test
    public void sansBlindageTransmissionTotale() {
        assertEquals(1.0, ShieldingModel.transmission(0, 0), 1e-12);
    }

    @Test
    public void unBlocDePlombDivise12() {
        assertEquals(0.5, ShieldingModel.transmission(1, 0), 1e-12);
    }

    @Test
    public void deuxBlocsDeBetonDivisentPar2() {
        assertEquals(0.5, ShieldingModel.transmission(0, 2), 1e-12);
    }

    @Test
    public void unBlocDePlombVautDeuxBlocsDeBeton() {
        assertEquals(ShieldingModel.transmission(1, 0), ShieldingModel.transmission(0, 2), 1e-12);
    }

    @Test
    public void plusDeBlocsPlusDeBlindage() {
        assertTrue(ShieldingModel.transmission(3, 0) < ShieldingModel.transmission(2, 0));
    }

    @Test
    public void nombresNegatifsIgnores() {
        assertEquals(1.0, ShieldingModel.transmission(-4, -1), 1e-12);
    }
}
