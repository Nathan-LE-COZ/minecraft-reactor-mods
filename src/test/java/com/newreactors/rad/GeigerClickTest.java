package com.newreactors.rad;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GeigerClickTest {
    @Test
    public void bruitDeFondRareEtCrepitementQuiMonte() {
        double fond = RadiationHandler.geigerClickChance(0);
        assertEquals("≈ 0,4 clic/s sans source", 0.02, fond, 0.001);
        assertTrue(RadiationHandler.geigerClickChance(10) > 5 * fond);
        assertTrue("assemblage usé chaud : quasi chaque tick", RadiationHandler.geigerClickChance(1500) > 0.99);
        assertTrue("débit négatif ignoré", RadiationHandler.geigerClickChance(-5) == fond);
    }
}
