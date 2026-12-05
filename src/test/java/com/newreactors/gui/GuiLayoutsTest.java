package com.newreactors.gui;

import com.newreactors.sim.chem.MachineType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cohérence de la charte GUI générée (GuiLayouts) : zones, chevauchements, jauges. */
public class GuiLayoutsTest {

    // zone process (intérieur) et rack (intérieur), cf. tools/gui_layouts.py
    private static final int PX0 = 6, PY0 = 20, PX1 = 102, PY1 = 78;
    private static final int RX0 = 107, RX1 = 169;

    @Test
    public void slotsDansLaZoneProcessSansChevauchement() {
        for (MachineType t : MachineType.values()) {
            GuiLayouts.Machine m = GuiLayouts.machine(t.id);
            boolean purex = t == MachineType.PUREX;
            int right = purex ? 144 : PX1;
            int bottom = purex ? 91 : PY1;
            assertEquals(t.id, 4, m.slots.length);
            for (int i = 0; i < 4; i++) {
                int[] s = m.slots[i];
                if (s[0] == GuiLayouts.HIDDEN) continue;
                assertTrue(t.id + " slot " + i, s[0] - 1 >= PX0 && s[0] + 16 <= right && s[1] - 1 >= PY0 && s[1] + 16 <= bottom);
                for (int j = i + 1; j < 4; j++) {
                    int[] o = m.slots[j];
                    if (o[0] == GuiLayouts.HIDDEN) continue;
                    boolean overlap = Math.abs(s[0] - o[0]) < 18 && Math.abs(s[1] - o[1]) < 18;
                    assertFalse(t.id + " slots " + i + "/" + j, overlap);
                }
            }
            if (purex) {
                int[] bar = GuiLayouts.P_BAR;
                assertTrue(bar[0] >= PX0 && bar[0] + bar[2] <= right);
                assertTrue(bar[1] >= PY0 && bar[1] + bar[3] <= bottom);
                for (int[] s : m.slots) {
                    assertTrue("barre PUREX hors des slots", bar[0] >= s[0] + 17 || bar[0] + bar[2] <= s[0] - 1);
                }
            } else {
                assertTrue(t.id + " flèche", m.arrowX >= PX0 && m.arrowX + 24 <= right
                        && m.arrowY >= PY0 && m.arrowY + 16 <= bottom);
            }
        }
    }

    @Test
    public void jaugesEnergiePremiereEtDansLeRack() {
        for (MachineType t : MachineType.values()) {
            GuiLayouts.Machine m = GuiLayouts.machine(t.id);
            assertTrue(t.id, m.gauges.length >= 1 && m.gauges.length <= 4);
            assertEquals(t.id, GuiLayouts.SRC_ENERGY, m.gauges[0]);
            assertEquals(m.gauges.length, m.gaugeX.length);
            boolean purex = t == MachineType.PUREX;
            int left = purex ? 150 : RX0;
            int right = purex ? 205 : RX1;
            for (int i = 0; i < m.gaugeX.length; i++) {
                assertTrue(t.id + " jauge " + i, m.gaugeX[i] >= left && m.gaugeX[i] + 11 <= right);
                if (i > 0) assertEquals(purex ? 24 : 16, m.gaugeX[i] - m.gaugeX[i - 1]);
            }
        }
    }

    @Test
    public void purexTroisSortiesDontDechet() {
        GuiLayouts.Machine m = GuiLayouts.machine(MachineType.PUREX.id);
        assertEquals(GuiLayouts.ROLE_IN, m.slots[0][2]);
        assertEquals(GuiLayouts.ROLE_OUT, m.slots[1][2]);
        assertEquals(GuiLayouts.ROLE_OUT, m.slots[2][2]);
        assertEquals(GuiLayouts.ROLE_WASTE, m.slots[3][2]);
        assertEquals(GuiLayouts.LINE_TBP, m.line2);
    }

    @Test
    public void centrifugeuseSansSlotVisible() {
        for (int[] s : GuiLayouts.machine(MachineType.CENTRIFUGE.id).slots) {
            assertEquals(GuiLayouts.HIDDEN, s[0]);
        }
    }

    @Test
    public void reacteurJaugesDansLeRack() {
        int[] gx = GuiLayouts.R_GAUGE_X;
        assertEquals(6, gx.length);
        assertTrue(gx[0] > GuiLayouts.R_RACK_X0 && gx[5] + 11 < GuiLayouts.R_RACK_X1);
        for (int i = 1; i < gx.length; i++) assertTrue(gx[i] - gx[i - 1] >= 14);
        assertTrue(GuiLayouts.R_GAUGE_Y > GuiLayouts.R_ICON_Y + 8);
        assertTrue(GuiLayouts.R_GAUGE_Y + GuiLayouts.R_GAUGE_H < GuiLayouts.R_ROW_A);
    }

    @Test
    public void couleurFluideConnueEtInconnue() {
        assertEquals(0x3C78E6, GuiLayouts.fluidColor("demineralized_water"));
        assertEquals(0xA0A0A0, GuiLayouts.fluidColor("inconnu"));
        assertEquals(0x808080, GuiLayouts.fluidColor(null));
    }
}
