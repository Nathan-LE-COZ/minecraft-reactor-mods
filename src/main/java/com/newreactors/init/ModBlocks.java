// GÉNÉRÉ par tools/gen_content.py — ne pas éditer à la main.

package com.newreactors.init;

import com.newreactors.core.NRBlock;
import com.newreactors.core.NRItemBlock;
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
    public static Block COPPER_ORE;
    public static Block BORON_ORE;
    public static Block LEAD_ORE;
    public static Block LEAD_BLOCK;
    public static Block SHIELDING_BLOCK;
    public static Block BARYTE_CONCRETE;
    public static Block GRAPHITE_BLOCK;

    public static void register() {
        URANIUM_ORE = register(new NRBlock(Material.ROCK, "uranium_ore", 3.0f, 2), "uranium_ore");
        OreDictionary.registerOre("oreUranium", URANIUM_ORE);
        ZIRCON_ORE = register(new NRBlock(Material.ROCK, "zircon_ore", 3.0f, 2), "zircon_ore");
        OreDictionary.registerOre("oreZircon", ZIRCON_ORE);
        FLUORITE_ORE = register(new NRBlock(Material.ROCK, "fluorite_ore", 3.0f, 2), "fluorite_ore");
        OreDictionary.registerOre("oreFluorite", FLUORITE_ORE);
        SULFUR_ORE = register(new NRBlock(Material.ROCK, "sulfur_ore", 3.0f, 2), "sulfur_ore");
        OreDictionary.registerOre("oreSulfur", SULFUR_ORE);
        NICKEL_ORE = register(new NRBlock(Material.ROCK, "nickel_ore", 3.0f, 2), "nickel_ore");
        OreDictionary.registerOre("oreNickel", NICKEL_ORE);
        TIN_ORE = register(new NRBlock(Material.ROCK, "tin_ore", 3.0f, 1), "tin_ore");
        OreDictionary.registerOre("oreTin", TIN_ORE);
        CHROMIUM_ORE = register(new NRBlock(Material.ROCK, "chromium_ore", 3.0f, 2), "chromium_ore");
        OreDictionary.registerOre("oreChromium", CHROMIUM_ORE);
        COPPER_ORE = register(new NRBlock(Material.ROCK, "copper_ore", 3.0f, 1), "copper_ore");
        OreDictionary.registerOre("oreCopper", COPPER_ORE);
        BORON_ORE = register(new NRBlock(Material.ROCK, "boron_ore", 3.0f, 2), "boron_ore");
        OreDictionary.registerOre("oreBoron", BORON_ORE);
        LEAD_ORE = register(new NRBlock(Material.ROCK, "lead_ore", 3.0f, 1), "lead_ore");
        OreDictionary.registerOre("oreLead", LEAD_ORE);
        LEAD_BLOCK = register(new NRBlock(Material.ROCK, "lead_block", 5.0f, 1), "lead_block");
        OreDictionary.registerOre("blockLead", LEAD_BLOCK);
        SHIELDING_BLOCK = register(new NRBlock(Material.ROCK, "shielding_block", 6.0f, 1), "shielding_block");
        BARYTE_CONCRETE = register(new NRBlock(Material.ROCK, "baryte_concrete", 4.0f, 0), "baryte_concrete");
        GRAPHITE_BLOCK = register(new NRBlock(Material.ROCK, "graphite_block", 1.5f, 0), "graphite_block");
        OreDictionary.registerOre("blockGraphite", GRAPHITE_BLOCK);
    }

    public static int count() { return 14; }

    private static Block register(Block block, String name) {
        block.setRegistryName("newreactors", name);
        GameRegistry.register(block);
        GameRegistry.register(new NRItemBlock(block).setRegistryName("newreactors", name));
        return block;
    }
}
