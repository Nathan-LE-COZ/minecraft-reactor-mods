package com.newreactors.sim.reactor;

import static org.junit.Assert.assertEquals;

import java.util.List;
import org.junit.Test;

public class RodLayoutTest {

    @Test
    public void reacteur5x5x5QuatreBarres() {
        List<int[]> c = RodLayout.columns(3, 3);
        assertEquals(4, c.size());
    }

    @Test
    public void centreEnPremier() {
        List<int[]> c = RodLayout.columns(5, 5);
        assertEquals(9, c.size());
        assertEquals(2, c.get(0)[0]);
        assertEquals(2, c.get(0)[1]);
    }

    @Test
    public void colonnesChargeesProportionnelles() {
        assertEquals(0, RodLayout.loadedColumns(9, 0, 8));
        assertEquals(2, RodLayout.loadedColumns(9, 1, 8));
        assertEquals(1, RodLayout.loadedColumns(4, 1, 8));
        assertEquals(9, RodLayout.loadedColumns(9, 8, 8));
    }
}
