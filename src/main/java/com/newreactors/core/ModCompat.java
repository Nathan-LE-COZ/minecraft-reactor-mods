package com.newreactors.core;

import com.newreactors.init.ModBlocks;
import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.sim.chem.OreCompatRules;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Compatibilité avec les autres mods (pack FTB Beyond 1.10.2) sans dépendance de compilation :
 * dictionnaire de minerais, minerais en double, vapeur « steam » des autres mods.
 */
public final class ModCompat {

    private ModCompat() {}

    /** Alias du dictionnaire : noms utilisés par d'autres mods (TechReborn : « Chrome »). */
    public static void registerAliases() {
        OreDictionary.registerOre("ingotChrome", ModItems.CHROMIUM_INGOT);
        OreDictionary.registerOre("oreChrome", ModBlocks.CHROMIUM_ORE);
    }

    /** Messages inter-mods (à envoyer en init) : The One Probe, SAG Mill d'EnderIO. */
    public static void sendImc() {
        TopCompat.register();
        String enderio = net.minecraftforge.fml.common.Loader.isModLoaded("EnderIO") ? "EnderIO"
                : net.minecraftforge.fml.common.Loader.isModLoaded("enderio") ? "enderio" : null;
        if (enderio != null) {
            net.minecraftforge.fml.common.event.FMLInterModComms.sendMessage(enderio, "recipe:sagmill", OreCompatRules.sagMillXml());
            NewReactors.logger.info("Compat : recettes SAG Mill envoyées à EnderIO");
        }
    }

    /** Après le chargement de tous les mods : coupe nos minerais communs déjà générés par un autre mod. */
    public static void postInit() {
        if (!NRConfig.skipDuplicateOres) return;
        List<String> off = new ArrayList<>();
        for (Map.Entry<String, String[]> e : OreCompatRules.COMMON_ORES.entrySet()) {
            for (String key : e.getValue()) {
                if (providedByOtherMod(key)) {
                    NRConfig.disableOre(e.getKey());
                    off.add(e.getKey() + " (" + key + ")");
                    break;
                }
            }
        }
        if (!off.isEmpty()) NewReactors.logger.info("Compat : minerais fournis par d'autres mods, génération coupée : {}", off);
    }

    private static boolean providedByOtherMod(String oreKey) {
        for (ItemStack s : OreDictionary.getOres(oreKey)) {
            if (s.getItem() != null && s.getItem().getRegistryName() != null
                    && !NewReactors.MODID.equals(s.getItem().getRegistryName().getResourceDomain())) return true;
        }
        return false;
    }

    /** Vapeur propre : la nôtre, ou la vapeur générique « steam » d'un autre mod. */
    public static boolean isCleanSteam(Fluid f) {
        return f != null && (f == ModFluids.CLEAN_STEAM || OreCompatRules.FOREIGN_STEAM.equals(f.getName()));
    }

    /**
     * Remplit {@code h} ; si c'est de la vapeur propre refusée, réessaie en vapeur générique « steam »
     * (turbines Extreme Reactors / Mekanism / Railcraft, dynamos…). Autres fluides : fill normal.
     */
    public static int fillSteam(net.minecraftforge.fluids.capability.IFluidHandler h,
                                net.minecraftforge.fluids.FluidStack s, boolean doFill) {
        int n = h.fill(s, doFill);
        if (n > 0 || s.getFluid() != ModFluids.CLEAN_STEAM) return n;
        Fluid other = foreignSteam();
        return other == null ? 0 : h.fill(new net.minecraftforge.fluids.FluidStack(other, s.amount), doFill);
    }

    /** La vapeur générique enregistrée par un autre mod, ou null. */
    public static Fluid foreignSteam() {
        return FluidRegistry.getFluid(OreCompatRules.FOREIGN_STEAM);
    }
}
