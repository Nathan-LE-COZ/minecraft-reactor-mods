package com.newreactors.sim.reactor;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReactorThermalTest {

    private static final int MAX = ReactorPhysics.MK1_MAX_RF;

    @Test
    public void noCoolantAtFullPowerMeltsDownAfterAbout2400Ticks() {
        ReactorThermal t = new ReactorThermal();
        int ticks = 0;
        while (t.alert() != ReactorThermal.Alert.MELTDOWN && ticks < 10000) {
            t.step(MAX, false);
            ticks++;
        }
        assertEquals(ReactorThermal.Alert.MELTDOWN, t.alert());
        // sans eau, pas de refroidissement passif tant que le cœur produit
        // 0→80 % : gain 0.05 %/tick → 1600 ticks ; 80→100 % : sortie ÷2 → 0.025 %/tick → 800 ticks
        assertEquals(2400, ticks, 5);
    }

    @Test
    public void petitReacteurSansEauChauffeQuandMeme() {
        // 5×5×5 MK1 : ~112 RF/t (5,6 % de la puissance max)
        ReactorThermal t = new ReactorThermal();
        for (int i = 0; i < 1200; i++) t.step(112, false);
        assertTrue(t.getHeat() > 3.0);
    }

    @Test
    public void petitReacteurAvecEauResteFroid() {
        ReactorThermal t = new ReactorThermal();
        for (int i = 0; i < 1200; i++) t.step(112, true);
        assertEquals(0.0, t.getHeat(), 1e-9);
    }

    @Test
    public void reacteurArreteSansEauRefroidit() {
        ReactorThermal t = new ReactorThermal(40, 0, false);
        for (int i = 0; i < 100; i++) t.step(0, false);
        assertEquals(39.0, t.getHeat(), 1e-6);
    }

    @Test
    public void coolantBalancesFullPowerAndHeatStaysStable() {
        ReactorThermal t = new ReactorThermal();
        for (int i = 0; i < 20000; i++) {
            t.step(MAX, true);
        }
        assertEquals(ReactorThermal.Alert.NORMAL, t.alert());
        assertTrue(t.getHeat() < 1.0);
    }

    @Test
    public void controlRodsReduceOutput() {
        ReactorThermal t = new ReactorThermal(0, 0.5, false);
        assertEquals(MAX / 2, t.step(MAX, true), 1);
    }

    @Test
    public void scramCutsOutputAndHeatDecays() {
        ReactorThermal t = new ReactorThermal(70, 0, false);
        t.scram();
        assertEquals(0, t.step(MAX, false));
        double before = t.getHeat();
        for (int i = 0; i < 100; i++) t.step(MAX, false);
        assertTrue(t.getHeat() < before);
        assertTrue(t.isScrammed());
    }

    @Test
    public void resetScramOnlyBelowThreshold() {
        ReactorThermal hot = new ReactorThermal(60, 0, true);
        assertFalse(hot.resetScram());
        assertTrue(hot.isScrammed());
        ReactorThermal cool = new ReactorThermal(10, 0.3, true);
        assertTrue(cool.resetScram());
        assertFalse(cool.isScrammed());
        assertEquals(0.0, cool.getRodInsertion(), 0.0);
    }

    @Test
    public void alertThresholdsAndDamageHalvesOutput() {
        assertEquals(ReactorThermal.Alert.NORMAL, new ReactorThermal(49.9, 0, false).alert());
        assertEquals(ReactorThermal.Alert.WARNING, new ReactorThermal(50, 0, false).alert());
        assertEquals(ReactorThermal.Alert.DAMAGE, new ReactorThermal(80, 0, false).alert());
        assertEquals(ReactorThermal.Alert.MELTDOWN, new ReactorThermal(100, 0, false).alert());
        ReactorThermal damaged = new ReactorThermal(85, 0, false);
        assertEquals(MAX / 2, damaged.step(MAX, true), 1);
    }

    @Test
    public void alerteSeulementEnAggravation() {
        assertTrue(ReactorThermal.escalated(ReactorThermal.Alert.NORMAL, ReactorThermal.Alert.WARNING));
        assertTrue(ReactorThermal.escalated(ReactorThermal.Alert.WARNING, ReactorThermal.Alert.DAMAGE));
        assertFalse(ReactorThermal.escalated(ReactorThermal.Alert.DAMAGE, ReactorThermal.Alert.WARNING));
        assertFalse(ReactorThermal.escalated(ReactorThermal.Alert.WARNING, ReactorThermal.Alert.WARNING));
    }

    @Test
    public void eauProportionnelleALaPuissance() {
        assertEquals(0, ReactorThermal.coolantDemand(0, 0)[0]);
        assertEquals(1, ReactorThermal.coolantDemand(0, ReactorTier.MK1.maxRf)[0]);
        assertEquals(5, ReactorThermal.coolantDemand(0, ReactorTier.MK2.maxRf)[0]);
        assertEquals(5000, ReactorThermal.coolantDemand(0, ReactorTier.MK3.maxRf)[0]);
        // MK1 à mi-puissance : 500 mB/t de vapeur → 1 mB tous les 2 ticks, le reste est reporté
        long[] r = ReactorThermal.coolantDemand(0, 1000);
        assertEquals(0, r[0]);
        r = ReactorThermal.coolantDemand(r[1], 1000);
        assertEquals(1, r[0]);
        assertEquals(0, r[1]);
    }

    @Test
    public void eauConsommeeEgaleCondensatRendu() {
        for (int rf : new int[] {1, 777, 2000, 12345, 10_000_000}) {
            int steam = SteamCycle.steamForRf(rf);
            assertArrayEquals(CondenserModel.condensate(0, steam), ReactorThermal.coolantDemand(0, rf));
        }
    }

    @Test
    public void reservoirEauSelonPalier() {
        assertEquals(10_000, ReactorThermal.coolantCapacity(ReactorTier.MK1.maxRf));
        assertEquals(10_000, ReactorThermal.coolantCapacity(ReactorTier.MK2.maxRf));
        assertEquals(100_000, ReactorThermal.coolantCapacity(ReactorTier.MK3.maxRf));
    }
}
