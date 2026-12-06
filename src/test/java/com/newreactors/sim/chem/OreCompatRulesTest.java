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

    @Test
    public void sagMillXmlBienForme() throws Exception {
        String xml = OreCompatRules.sagMillXml();
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new java.io.ByteArrayInputStream(xml.getBytes("UTF-8")));
        assertEquals(OreCompatRules.SAG_MILL.length, xml.split("<recipe ").length - 1);
        assertTrue(xml.contains("itemName=\"raw_zircon\" number=\"2\""));
        for (String[] r : OreCompatRules.SAG_MILL) assertFalse(OreCompatRules.isCommon(r[0]));
    }
}
