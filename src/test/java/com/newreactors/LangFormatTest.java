package com.newreactors;

import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.junit.Test;

/** Les textes de GUI et de chat passent par String.format : un « % » seul donne « Format error » en jeu. */
public class LangFormatTest {

    private static final Pattern BAD = Pattern.compile("%(?!%|s|d|(\\d+\\$)?[sd]|\\.\\d+f)");

    @Test
    public void pourcentsEchappesDansGuiEtMessages() throws Exception {
        List<String> bad = new ArrayList<>();
        for (String lang : new String[]{"en_US", "fr_FR"}) {
            for (String line : Files.readAllLines(Paths.get("src/main/resources/assets/newreactors/lang/" + lang + ".lang"),
                    StandardCharsets.UTF_8)) {
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String key = line.substring(0, eq);
                if (!key.startsWith("gui.") && !key.startsWith("msg.")) continue;
                String v = line.substring(eq + 1).replace("%%", "");
                if (BAD.matcher(v).find()) bad.add(lang + ": " + line);
            }
        }
        assertTrue("« % » non échappé (mettre %%) : " + bad, bad.isEmpty());
    }
}
