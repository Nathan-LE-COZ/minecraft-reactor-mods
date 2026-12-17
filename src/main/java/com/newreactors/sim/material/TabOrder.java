package com.newreactors.sim.material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ordre de l'onglet créatif (pur Java) : par catégorie puis dans l'ordre de la chaîne de production.
 * Sans ça, l'onglet suit l'ordre des ID du registre, mélangé dans un gros modpack.
 * Un objet absent de la liste passe à la fin, par ordre alphabétique (test : tout objet du lang doit y être).
 */
public final class TabOrder {

    private static final String[] TIERS = {"mk1", "mk2", "mk3"};
    private static final String[] MACHINES = {"crusher", "leacher", "converter", "centrifuge", "sinter", "pool",
            "purex", "distiller", "mixer", "foundry"};

    public static final List<String> ORDER;
    private static final Map<String, Integer> INDEX = new HashMap<>();

    static {
        List<String> o = new ArrayList<>();
        add(o, "engineer_manual", "reactor_wrench");
        add(o, "geiger_counter", "dosimeter", "potassium_iodide", "filter_iodine", "filter_hepa",
                "hazmat_helmet", "hazmat_chestplate", "hazmat_leggings", "hazmat_boots");
        add(o, "uranium_ore", "zircon_ore", "fluorite_ore", "sulfur_ore", "boron_ore", "baryte_ore", "lead_ore",
                "copper_ore", "tin_ore", "nickel_ore", "silver_ore", "chromium_ore", "titanium_ore", "nebrium_ore");
        add(o, "raw_uraninite", "crushed_uraninite", "raw_zircon", "raw_lead", "raw_nebrium", "fluorite_dust",
                "sulfur_dust", "boron_dust", "baryte_dust", "nebrium_dust", "graphite", "boron_carbide_powder");
        add(o, "copper_ingot", "tin_ingot", "lead_ingot", "nickel_ingot", "silver_ingot", "electrum_ingot",
                "chromium_ingot", "titanium_ingot", "zirconium_ingot", "zircaloy_ingot", "boron_ingot", "steel_ingot",
                "alloy_steel_ingot", "high_pressure_steel_ingot", "inconel_ingot", "nebrium_ingot");
        add(o, "lead_block", "shielding_block", "baryte_concrete", "graphite_block");
        add(o, "yellowcake", "uo2_powder", "uo2_pellet", "zircaloy_tube", "uo2_fuel_assembly", "pu239_oxide_powder",
                "mox_pellet", "mox_fuel_assembly", "spent_fuel_hot", "spent_fuel_cooled", "reprocessed_uranium_ingot",
                "depleted_uranium_ingot", "vitrified_waste", "corium", "lead_cask_empty", "lead_cask_sealed");
        add(o, "uf6_natural_bucket", "uf6_enriched_bucket", "uf6_depleted_bucket", "sulfuric_acid_bucket",
                "hydrofluoric_acid_bucket", "tbp_solvent_bucket", "boric_acid_bucket", "demineralized_water_bucket",
                "clean_steam_bucket", "contaminated_steam_bucket", "exhaust_steam_bucket", "molten_nebrium_bucket",
                "enriched_nebrium_bucket", "depleted_nebrium_bucket");
        for (String m : MACHINES) for (String t : TIERS) o.add(m + "_" + t);
        for (String t : TIERS) o.add("reactor_controller_" + t);
        add(o, "reactor_casing", "reactor_glass", "reactor_water_port", "reactor_steam_port", "reactor_power_port",
                "reactor_access_port", "reactor_fuel_input_port", "reactor_fuel_output_port", "reactor_nebrium_port",
                "reactor_nebrium_output_port", "core_catcher", "steam_separator", "pressurizer", "control_rod_head");
        o.add("fuel_boiler");
        for (String t : TIERS) o.add("turbine_" + t);
        add(o, "turbine_shaft", "turbine_blade_mk1", "turbine_blade_mk2", "turbine_blade_mk3", "bearing_high_speed",
                "drive_shaft", "alternator_copper", "alternator_electrum", "alternator_superconductor",
                "alternator_coil_copper", "alternator_coil_electrum", "alternator_coil_superconductor", "condenser",
                "cooling_tower", "transformer_winding", "ceramic_insulator", "substation", "hv_cable", "lv_cable",
                "battery", "creative_battery");
        add(o, "fluid_pipe", "nebrium_pipe", "fluid_tank", "nebrium_tank", "item_cable", "item_extractor");
        add(o, "nebrium_sword", "nebrium_pickaxe", "nebrium_axe", "nebrium_shovel", "nebrium_hoe",
                "nebrium_helmet", "nebrium_chestplate", "nebrium_leggings", "nebrium_boots");
        add(o, "fallout_soil", "trinitite");
        ORDER = Collections.unmodifiableList(o);
        for (int i = 0; i < o.size(); i++) INDEX.put(o.get(i), i);
    }

    private TabOrder() {}

    private static void add(List<String> o, String... names) {
        Collections.addAll(o, names);
    }

    /** Rang d'un objet (nom de registre sans domaine) ; inconnu = après tous les connus. */
    public static int rank(String name) {
        Integer i = INDEX.get(name);
        return i != null ? i : ORDER.size();
    }

    /** Comparaison de deux noms : rang, puis alphabétique (inconnus), puis métadonnée. */
    public static int compare(String a, int metaA, String b, int metaB) {
        int c = Integer.compare(rank(a), rank(b));
        if (c == 0) c = a.compareTo(b);
        return c != 0 ? c : Integer.compare(metaA, metaB);
    }
}
