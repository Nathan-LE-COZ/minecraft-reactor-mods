package com.newreactors.gear;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class NebriumBonusTest {

    @Test
    public void aucunePiece() {
        assertTrue(NebriumBonus.effects(new boolean[4]).isEmpty());
    }

    @Test
    public void unEffetParPiece() {
        List<NebriumBonus.Effect> e = NebriumBonus.effects(new boolean[] {true, false, true, false});
        assertEquals(2, e.size());
        assertEquals("night_vision", e.get(0).potion);
        assertEquals("speed", e.get(1).potion);
    }

    @Test
    public void setCompletAjouteTroisEffets() {
        List<NebriumBonus.Effect> e = NebriumBonus.effects(new boolean[] {true, true, true, true});
        assertEquals(7, e.size());
        assertEquals("haste", e.get(4).potion);
        assertEquals(1, e.get(4).amplifier);
    }
}
