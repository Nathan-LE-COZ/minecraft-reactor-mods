package com.newreactors.sim.material;

import org.junit.Test;

import static org.junit.Assert.*;

public class MaterialDataTest {

    @Test
    public void clampsOutOfRangeValues() {
        MaterialData m = new MaterialData(1.5, 35.0, 200.0, -3.0, -500.0, -1.0);
        assertEquals(1.0, m.getPurity(), 0.0);
        assertEquals(MaterialData.MAX_ENRICHMENT, m.getEnrichment(), 0.0);
        assertEquals(MaterialData.MAX_BURNUP, m.getBurnup(), 0.0);
        assertEquals(0.0, m.getRadioactivity(), 0.0);
        assertEquals(-273.15, m.getTemperature(), 0.0);
        assertEquals(0.0, m.getPressure(), 0.0);
    }

    @Test
    public void naturalUraniumHasZeroBurnupAndNaturalEnrichment() {
        MaterialData n = MaterialData.natural();
        assertEquals(MaterialData.NATURAL_ENRICHMENT, n.getEnrichment(), 1e-9);
        assertEquals(1.0, n.getPurity(), 0.0);
        assertEquals(0.0, n.getBurnup(), 0.0);
        assertFalse(n.isDepleted());
    }

    @Test
    public void meetsSpecChecksPurityAndEnrichment() {
        MaterialData m = new MaterialData(0.98, 4.0, 0, 0, 20, 1);
        assertTrue(m.meetsSpec(0.98, 5.0));
        assertFalse(m.meetsSpec(0.99, 5.0));   // pureté insuffisante
        assertFalse(m.meetsSpec(0.98, 3.0));   // enrichissement trop haut
    }

    @Test
    public void irradiateAccumulatesAndCapsAtMaxBurnup() {
        MaterialData m = MaterialData.natural().irradiate(30.0).irradiate(40.0);
        assertEquals(MaterialData.MAX_BURNUP, m.getBurnup(), 0.0);
        assertTrue(m.isDepleted());
    }

    @Test
    public void irradiateIgnoresNegativeInput() {
        MaterialData m = MaterialData.natural().irradiate(-10.0);
        assertEquals(0.0, m.getBurnup(), 0.0);
    }

    @Test
    public void irradiateDoesNotMutateOriginal() {
        MaterialData original = MaterialData.natural();
        original.irradiate(20.0);
        assertEquals(0.0, original.getBurnup(), 0.0);
    }

    @Test
    public void mixIsWeightedAverage() {
        MaterialData a = new MaterialData(0.9, 2.0, 0, 0, 20, 1);
        MaterialData b = new MaterialData(0.5, 4.0, 0, 0, 20, 1);
        MaterialData m = MaterialData.mix(a, 3000, b, 1000);
        assertEquals(0.8, m.getPurity(), 1e-9);
        assertEquals(2.5, m.getEnrichment(), 1e-9);
        assertSame(a, MaterialData.mix(a, 0, b, 0));
    }
}
