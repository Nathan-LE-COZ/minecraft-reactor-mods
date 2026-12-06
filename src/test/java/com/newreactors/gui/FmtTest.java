package com.newreactors.gui;

import static org.junit.Assert.assertEquals;

import java.util.Locale;
import org.junit.Test;

public class FmtTest {
    @Test
    public void milliersSansEspaceInsecable() {
        Locale old = Locale.getDefault();
        try {
            Locale.setDefault(Locale.FRANCE);
            assertEquals("161 000 / 400 000 RF", Fmt.f("%,d / %,d RF", 161000, 400000));
        } finally {
            Locale.setDefault(old);
        }
    }
}
