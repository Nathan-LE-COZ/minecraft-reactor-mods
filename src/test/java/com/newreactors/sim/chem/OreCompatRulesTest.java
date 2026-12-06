package com.newreactors.sim.chem;

import org.junit.Test;

import static org.junit.Assert.*;

public class OreCompatRulesTest {

    @Test
    public void minerausCommunsSeulement() {
        assertTrue(OreCompatRules.isCommon("copper_ore"));
        assertTrue(OreCompatRules.isCommon("lead_ore"));
        assertFalse(OreCompatRules.isCommon("uranium_ore"));   // chaîne uraninite propre au mod
        assertFalse(OreCompatRules.isCommon("nebrium_ore"));
        assertFalse(OreCompatRules.isCommon("zircon_ore"));
        assertEquals("steam", OreCompatRules.FOREIGN_STEAM);
    }
}
