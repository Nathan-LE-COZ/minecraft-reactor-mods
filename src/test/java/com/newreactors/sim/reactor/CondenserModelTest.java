package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class CondenserModelTest {

    @Test
    public void capaciteToursEtSources() {
        assertEquals(0, CondenserModel.capacity(0, 0));
        assertEquals(2 * CondenserModel.TOWER_MB_PER_BLOCK + 3 * CondenserModel.WATER_SOURCE_MB,
                CondenserModel.capacity(2, 3));
    }

    @Test
    public void toursPlafonnees() {
        assertEquals(CondenserModel.capacity(CondenserModel.MAX_TOWER_BLOCKS, 0), CondenserModel.capacity(500, 0));
    }

    @Test
    public void tourMaxCouvreTurbineMk3() {
        assertTrue(CondenserModel.capacity(CondenserModel.MAX_TOWER_BLOCKS, 0) >= TurbineTier.MK3.maxSteamPerTick);
    }

    @Test
    public void condensatAvecReste() {
        long[] r = CondenserModel.condensate(0, 1500);
        assertEquals(1, r[0]);
        assertEquals(500, r[1]);
        r = CondenserModel.condensate(r[1], 600);
        assertEquals(1, r[0]);
        assertEquals(100, r[1]);
    }

    @Test
    public void mk1BoucleFermeeAPleinePuissance() {
        // MK1 max 2 000 RF/t → 1 000 mB/t de vapeur → 1 mB/t d'eau = consommation du réacteur
        int steam = SteamCycle.steamForRf(ReactorTier.MK1.maxRf);
        assertEquals(1, CondenserModel.condensate(0, steam)[0]);
        assertEquals(1, ReactorThermal.coolantDemand(0, ReactorTier.MK1.maxRf)[0]);
    }

    @Test
    public void turbineSansCondenseur() {
        assertEquals(2000, CondenserModel.turbineRf(TurbineTier.MK1, 1000, 0)); // MK1 : pas de pénalité
        assertEquals(10000, CondenserModel.turbineRf(TurbineTier.MK2, 10000, 0)); // moitié de 20 000
        assertEquals(20000, CondenserModel.turbineRf(TurbineTier.MK2, 10000, 10000));
        assertEquals(15000, CondenserModel.turbineRf(TurbineTier.MK3, 10000, 5000));
        assertEquals(2000, CondenserModel.turbineRf(TurbineTier.MK3, 1000, 99999)); // condensé borné au débit
    }

    @Test
    public void eauDeRefroidissementParTuyau() {
        assertEquals(10, CondenserModel.coolingWaterNeeded(1000, 8000)); // MK1 pleine puissance : 10 mB/t
        assertEquals(1, CondenserModel.coolingWaterNeeded(1, 8000));     // arrondi au-dessus
        assertEquals(5, CondenserModel.coolingWaterNeeded(10000, 5));    // borné au stock
        assertEquals(0, CondenserModel.coolingWaterNeeded(1000, 0));
        assertEquals(0, CondenserModel.coolingWaterNeeded(0, 8000));
        // une source d'eau = 20 mB/t d'eau amenée
        assertEquals(CondenserModel.WATER_SOURCE_MB / CondenserModel.COOLING_WATER_RATIO,
                CondenserModel.coolingWaterNeeded(CondenserModel.WATER_SOURCE_MB, 8000));
    }
}
