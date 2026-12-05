// GÉNÉRÉ par tools/gen_content.py — ne pas éditer à la main.

package com.newreactors.init;

import com.newreactors.core.NRBlock;
import com.newreactors.core.NRItemBlock;
import com.newreactors.core.NROre;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;

public final class ModBlocks {
    public static Block URANIUM_ORE;
    public static Block ZIRCON_ORE;
    public static Block FLUORITE_ORE;
    public static Block SULFUR_ORE;
    public static Block NICKEL_ORE;
    public static Block TIN_ORE;
    public static Block CHROMIUM_ORE;
    public static Block SILVER_ORE;
    public static Block TITANIUM_ORE;
    public static Block BARYTE_ORE;
    public static Block COPPER_ORE;
    public static Block BORON_ORE;
    public static Block LEAD_ORE;
    public static Block NEBRIUM_ORE;
    public static Block LEAD_BLOCK;
    public static Block SHIELDING_BLOCK;
    public static Block BARYTE_CONCRETE;
    public static Block GRAPHITE_BLOCK;

    public static void register() {
        URANIUM_ORE = register(new NROre("uranium_ore", 3.0f, 2, "newreactors:raw_uraninite", 1, 1), "uranium_ore");
        OreDictionary.registerOre("oreUranium", URANIUM_ORE);
        ZIRCON_ORE = register(new NROre("zircon_ore", 3.0f, 2, "newreactors:raw_zircon", 1, 1), "zircon_ore");
        OreDictionary.registerOre("oreZircon", ZIRCON_ORE);
        FLUORITE_ORE = register(new NROre("fluorite_ore", 3.0f, 2, "newreactors:fluorite_dust", 2, 4), "fluorite_ore");
        OreDictionary.registerOre("oreFluorite", FLUORITE_ORE);
        SULFUR_ORE = register(new NROre("sulfur_ore", 3.0f, 2, "newreactors:sulfur_dust", 2, 4), "sulfur_ore");
        OreDictionary.registerOre("oreSulfur", SULFUR_ORE);
        NICKEL_ORE = register(new NRBlock(Material.ROCK, "nickel_ore", 3.0f, 2), "nickel_ore");
        OreDictionary.registerOre("oreNickel", NICKEL_ORE);
        TIN_ORE = register(new NRBlock(Material.ROCK, "tin_ore", 3.0f, 1), "tin_ore");
        OreDictionary.registerOre("oreTin", TIN_ORE);
        CHROMIUM_ORE = register(new NRBlock(Material.ROCK, "chromium_ore", 3.0f, 2), "chromium_ore");
        OreDictionary.registerOre("oreChromium", CHROMIUM_ORE);
        SILVER_ORE = register(new NRBlock(Material.ROCK, "silver_ore", 3.0f, 2), "silver_ore");
        OreDictionary.registerOre("oreSilver", SILVER_ORE);
        TITANIUM_ORE = register(new NRBlock(Material.ROCK, "titanium_ore", 3.0f, 2), "titanium_ore");
        OreDictionary.registerOre("oreTitanium", TITANIUM_ORE);
        BARYTE_ORE = register(new NROre("baryte_ore", 3.0f, 1, "newreactors:baryte_dust", 2, 4), "baryte_ore");
        OreDictionary.registerOre("oreBaryte", BARYTE_ORE);
        COPPER_ORE = register(new NRBlock(Material.ROCK, "copper_ore", 3.0f, 1), "copper_ore");
        OreDictionary.registerOre("oreCopper", COPPER_ORE);
        BORON_ORE = register(new NROre("boron_ore", 3.0f, 2, "newreactors:boron_dust", 1, 3), "boron_ore");
        OreDictionary.registerOre("oreBoron", BORON_ORE);
        LEAD_ORE = register(new NROre("lead_ore", 3.0f, 1, "newreactors:raw_lead", 1, 1), "lead_ore");
        OreDictionary.registerOre("oreLead", LEAD_ORE);
        NEBRIUM_ORE = register(new NROre("nebrium_ore", 5.0f, 3, "newreactors:raw_nebrium", 1, 1), "nebrium_ore");
        OreDictionary.registerOre("oreNebrium", NEBRIUM_ORE);
        LEAD_BLOCK = register(new NRBlock(Material.ROCK, "lead_block", 5.0f, 1), "lead_block");
        OreDictionary.registerOre("blockLead", LEAD_BLOCK);
        SHIELDING_BLOCK = register(new NRBlock(Material.ROCK, "shielding_block", 6.0f, 1), "shielding_block");
        BARYTE_CONCRETE = register(new NRBlock(Material.ROCK, "baryte_concrete", 4.0f, 0), "baryte_concrete");
        GRAPHITE_BLOCK = register(new NRBlock(Material.ROCK, "graphite_block", 1.5f, 0), "graphite_block");
        OreDictionary.registerOre("blockGraphite", GRAPHITE_BLOCK);
    }

    public static int count() { return 18; }

    private static Block register(Block block, String name) {
        block.setRegistryName("newreactors", name);
        GameRegistry.register(block);
        GameRegistry.register(new NRItemBlock(block).setRegistryName("newreactors", name));
        return block;
    }
}
