package com.newreactors.client.manual;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** Charge assets/newreactors/manual/<langue>.json (langue du client, sinon en_US). Surchargeable par resource pack. */
public final class ManualLoader {

    private ManualLoader() {}

    public static JsonObject load() {
        Minecraft mc = Minecraft.getMinecraft();
        String code = mc.getLanguageManager().getCurrentLanguage().getLanguageCode();
        for (String c : new String[] {code, normalize(code), "en_US"}) {
            try {
                IResource r = mc.getResourceManager().getResource(new ResourceLocation(NewReactors.MODID, "manual/" + c + ".json"));
                try (Reader in = new InputStreamReader(r.getInputStream(), StandardCharsets.UTF_8)) {
                    return new JsonParser().parse(in).getAsJsonObject();
                }
            } catch (Exception e) {
                // langue absente ou JSON invalide : on tente la suivante
                if (!(e instanceof java.io.FileNotFoundException)) {
                    NewReactors.logger.warn("Manuel : lecture de {} impossible ({})", c, e.toString());
                }
            }
        }
        return null;
    }

    /** "fr_fr" -> "fr_FR" (codes 1.11+ en minuscules). */
    private static String normalize(String code) {
        int u = code.indexOf('_');
        return u < 0 ? code : code.substring(0, u).toLowerCase() + "_" + code.substring(u + 1).toUpperCase();
    }
}
