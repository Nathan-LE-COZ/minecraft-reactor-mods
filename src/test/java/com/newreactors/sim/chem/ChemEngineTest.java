package com.newreactors.sim.chem;

import com.newreactors.sim.material.MaterialData;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChemEngineTest {

    @Test
    public void productFractionMatchesMassBalance() {
        // (0.7 - 0.2) / (2.0 - 0.2) = 0.2777...
        assertEquals(0.5 / 1.8, ChemEngine.productFraction(2.0), 1e-9);
        assertEquals(1.0, ChemEngine.productFraction(0.5), 0.0); // pas d'enrichissement
    }

    @Test
    public void centrifugeConservesMassWithinLoss() {
        for (Tier t : Tier.values()) {
            int[] r = ChemEngine.centrifuge(t, ChemEngine.CENTRIFUGE_BATCH_MB);
            int lost = ChemEngine.CENTRIFUGE_BATCH_MB - r[0] - r[1];
            assertTrue(t + " produit positif", r[0] > 0);
            assertTrue(t + " queues positives", r[1] > 0);
            assertTrue(t + " pertes >= 0", lost >= 0);
            // pertes attendues = feed * loss, tolérance d'arrondi
            double expectedLoss = ChemEngine.CENTRIFUGE_BATCH_MB * t.lossFraction;
            assertEquals(t + " pertes", expectedLoss, lost, 2.0);
        }
    }

    @Test
    public void higherTierGivesLessProductPerBatchButHigherEnrichment() {
        int mk1 = ChemEngine.centrifuge(Tier.MK1, 1000)[0];
        int mk3 = ChemEngine.centrifuge(Tier.MK3, 1000)[0];
        assertTrue("MK3 produit moins de volume enrichi (enrichissement plus haut)", mk3 < mk1);
        MaterialData feed = MaterialData.natural();
        assertEquals(20.0, ChemEngine.enrichedProduct(feed, Tier.MK3).getEnrichment(), 1e-9);
        assertEquals(2.0, ChemEngine.enrichedProduct(feed, Tier.MK1).getEnrichment(), 1e-9);
    }

    @Test
    public void applyTierCapsPurityOnly() {
        MaterialData dirty = new MaterialData(1.0, 0.7, 0, 0, 20, 1);
        MaterialData out = ChemEngine.applyTier(dirty, Tier.MK1);
        assertEquals(Tier.MK1.purity, out.getPurity(), 1e-9);
        assertEquals(0.7, out.getEnrichment(), 1e-9);
    }

    @Test
    public void tailsAreDepleted() {
        MaterialData t = ChemEngine.tailsProduct(MaterialData.natural(), Tier.MK2);
        assertEquals(ChemEngine.TAILS_PCT, t.getEnrichment(), 1e-9);
    }

    @Test
    public void outputCountNeverZero() {
        assertEquals(1, ChemEngine.outputCount(1, Tier.MK1));
        assertEquals(2, ChemEngine.outputCount(2, Tier.MK3));
    }

    @Test
    public void tierTableIsMonotonic() {
        Tier[] tiers = Tier.values();
        for (int i = 1; i < tiers.length; i++) {
            assertTrue(tiers[i].purity > tiers[i - 1].purity);
            assertTrue(tiers[i].maxEnrichment > tiers[i - 1].maxEnrichment);
            assertTrue(tiers[i].lossFraction < tiers[i - 1].lossFraction);
            assertTrue(tiers[i].rfPerTick > tiers[i - 1].rfPerTick);
        }
    }

    @Test
    public void pelletKeepsEnrichmentAndCapsPurity() {
        MaterialData enriched = new MaterialData(1.0, 4.5, 0, 0, 20, 1);
        MaterialData pellet = ChemEngine.pelletProduct(enriched, Tier.MK2);
        assertEquals(4.5, pellet.getEnrichment(), 1e-9);
        assertEquals(Tier.MK2.purity, pellet.getPurity(), 1e-9);
        assertEquals(2, ChemEngine.outputCount(ChemEngine.PELLETS_PER_SINTER_BATCH, Tier.MK3));
    }

    @Test
    public void purexSplitProducesUraniumPlutoniumAndWaste() {
        for (Tier t : Tier.values()) {
            int[] r = ChemEngine.purexSplit(t);
            assertEquals(3, r.length);
            assertTrue(r[0] > r[1] && r[0] > r[2]); // uranium majoritaire
            assertTrue(r[1] >= 1 && r[2] >= 1);
        }
    }

    @Test
    public void moxPelletHasPlutoniumEquivalentEnrichment() {
        MaterialData tails = new MaterialData(0.9, 0.2, 0, 0, 20, 1);
        MaterialData mox = ChemEngine.moxPelletProduct(tails, Tier.MK2);
        assertEquals(ChemEngine.MOX_EQUIVALENT_ENRICHMENT, mox.getEnrichment(), 1e-9);
        assertEquals(0.0, mox.getBurnup(), 1e-9);
    }
}
