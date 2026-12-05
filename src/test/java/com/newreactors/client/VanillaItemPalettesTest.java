package com.newreactors.client;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class VanillaItemPalettesTest {
    private static final int[] PALETTE = {0x101010, 0x404040, 0x808080, 0xC0C0C0, 0xFFFFFF};

    @Test
    public void extremesPrennentLesBornesDeLaPalette() {
        int[] px = {0xFF200000, 0xFFFF0000, 0x00FF0000, 0x80900000};
        VanillaItemPalettes.recolor(px, PALETTE);
        assertEquals(0xFF101010, px[0]);
        assertEquals(0xFFFFFFFF, px[1]);
        assertEquals("pixel transparent intact", 0x00FF0000, px[2]);
        assertEquals("alpha conservé", 0x80, px[3] >>> 24);
    }

    @Test
    public void memeLuminositeMemeCouleur() {
        int[] px = {0xFF000000, 0xFF336699, 0xFF993366, 0xFFFFFFFF};
        VanillaItemPalettes.recolor(px, PALETTE);
        assertEquals(px[1], px[2]);
    }

    @Test
    public void masqueNeTouchePasLeSeau() {
        int[] px = {0xFF787878, 0xFF3A66E0, 0xFF5A8AF0};
        VanillaItemPalettes.recolor(px, PALETTE, new boolean[] {false, true, true});
        assertEquals("métal du seau intact", 0xFF787878, px[0]);
        assertEquals(0xFF101010, px[1]);
        assertEquals(0xFFFFFFFF, px[2]);
    }

    @Test
    public void quantilesDuSombreAuClair() {
        int[] q = VanillaItemPalettes.quantiles(new int[] {0xFFFFFFFF, 0xFF000000, 0x00FF0000, 0xFF808080}, 3);
        assertEquals(0x000000, q[0]);
        assertEquals(0x808080, q[1]);
        assertEquals(0xFFFFFF, q[2]);
    }
}
