package com.newreactors.sim.material;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class TabOrderTest {

    @Test
    public void toutObjetDuLangEstClasse() throws Exception {
        String lang = new String(Files.readAllBytes(Paths.get("src/main/resources/assets/newreactors/lang/en_US.lang")),
                StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("(?m)^(?:item|tile)\\.newreactors\\.([a-z0-9_]+)\\.name=").matcher(lang);
        Set<String> missing = new HashSet<>();
        int n = 0;
        while (m.find()) {
            n++;
            String name = m.group(1);
            if (TabOrder.rank(name) == TabOrder.ORDER.size()) missing.add(name);
        }
        assertTrue(n > 100);
        assertTrue("Absents de TabOrder : " + missing, missing.isEmpty());
        assertEquals(TabOrder.ORDER.size(), new HashSet<>(TabOrder.ORDER).size()); // pas de doublon
    }

    @Test
    public void ordreDeLaChaine() {
        assertTrue(TabOrder.rank("uranium_ore") < TabOrder.rank("raw_uraninite"));
        assertTrue(TabOrder.rank("yellowcake") < TabOrder.rank("uo2_fuel_assembly"));
        assertTrue(TabOrder.rank("crusher_mk3") < TabOrder.rank("leacher_mk1"));
        assertTrue(TabOrder.rank("zzz_inconnu") > TabOrder.rank("trinitite"));
        assertTrue(TabOrder.compare("a_inconnu", 0, "b_inconnu", 0) < 0);
    }
}
