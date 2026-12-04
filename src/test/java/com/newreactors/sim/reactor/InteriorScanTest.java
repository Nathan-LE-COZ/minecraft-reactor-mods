package com.newreactors.sim.reactor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import com.newreactors.sim.reactor.InteriorScan.Cell;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

public class InteriorScanTest {

    /** Coque 5×5×5 (0..4) posée sur un sol en y = -1, air partout ailleurs. Contrôleur en (2, 2, 0), face nord. */
    private static InteriorScan.Grid cube(Set<String> holes) {
        return (x, y, z) -> {
            if (y < 0) return Cell.OTHER; // sol (herbe, terre)
            boolean in = x >= 0 && x <= 4 && y >= 0 && y <= 4 && z >= 0 && z <= 4;
            if (!in) return Cell.AIR;
            boolean shell = x == 0 || x == 4 || y == 0 || y == 4 || z == 0 || z == 4;
            if (shell && !holes.contains(x + "," + y + "," + z)) return Cell.SHELL;
            return Cell.AIR;
        };
    }

    @Test
    public void controleurSurUneFaceAvecAirDevant() {
        InteriorScan.Result r = InteriorScan.find(cube(new HashSet<>()), ReactorTier.MK1, 2, 2, 0);
        assertNotNull(r);
        assertEquals(27, r.volume);
        assertEquals(1, r.minX);
        assertEquals(3, r.maxZ);
    }

    @Test
    public void trouDansLaCoque() {
        Set<String> holes = new HashSet<>();
        holes.add("4,2,2");
        assertNull(InteriorScan.find(cube(holes), ReactorTier.MK1, 2, 2, 0));
    }

    @Test
    public void reacteurTropGrandPourLePalier() {
        // intérieur 11×11×11 (coque 0..12) : refusé en MK1 (max 9), accepté en MK2
        InteriorScan.Grid big = (x, y, z) -> {
            if (y < 0) return Cell.OTHER;
            boolean in = x >= 0 && x <= 12 && y >= 0 && y <= 12 && z >= 0 && z <= 12;
            if (!in) return Cell.AIR;
            return (x == 0 || x == 12 || y == 0 || y == 12 || z == 0 || z == 12) ? Cell.SHELL : Cell.AIR;
        };
        assertNull(InteriorScan.find(big, ReactorTier.MK1, 6, 6, 0));
        assertNotNull(InteriorScan.find(big, ReactorTier.MK2, 6, 6, 0));
    }
}
