package com.newreactors.core;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Outil de développement : avec {@code -Dnewreactors.audit=<fichier>}, écrit en postInit le registre réel
 * (objets / blocs du mod), le dictionnaire de minerais et toutes les recettes (établi, four) dont l'entrée
 * ou la sortie touche le mod. Lu par {@code tools/audit_obtain.py}. Sans la propriété : ne fait rien.
 */
public final class AuditDump {

    private AuditDump() {}

    public static void run() {
        String path = System.getProperty("newreactors.audit");
        if (path == null || path.isEmpty()) return;
        try (PrintWriter out = new PrintWriter(new File(path), "UTF-8")) {
            for (Item i : Item.REGISTRY) {
                ResourceLocation r = Item.REGISTRY.getNameForObject(i);
                if (r == null || !NewReactors.MODID.equals(r.getResourceDomain())) continue;
                out.println("ITEM\t" + r + "\t" + (i.getHasSubtypes() ? "sub" : "-"));
            }
            for (Block b : Block.REGISTRY) {
                ResourceLocation r = Block.REGISTRY.getNameForObject(b);
                if (r == null || !NewReactors.MODID.equals(r.getResourceDomain())) continue;
                out.println("BLOCK\t" + r + "\t" + (Item.getItemFromBlock(b) == null ? "noitem" : "item"));
            }
            for (String ore : OreDictionary.getOreNames()) {
                for (ItemStack s : OreDictionary.getOres(ore)) out.println("ORE\t" + ore + "\t" + id(s));
            }
            for (IRecipe rec : CraftingManager.getInstance().getRecipeList()) {
                List<String> ins = inputs(rec);
                if (ins == null) continue;
                ItemStack o = rec.getRecipeOutput();
                out.println("CRAFT\t" + (o == null ? "?" : id(o) + "x" + o.stackSize) + "\t" + rec.getClass().getSimpleName()
                        + "\t" + String.join(" ; ", ins));
            }
            for (Map.Entry<ItemStack, ItemStack> e : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
                out.println("SMELT\t" + id(e.getValue()) + "x" + e.getValue().stackSize + "\t-\t" + id(e.getKey()));
            }
            out.println("END");
        } catch (Exception ex) {
            NewReactors.logger.error("Audit : échec d'écriture", ex);
        }
    }

    private static List<String> inputs(IRecipe rec) {
        List<Object> raw = new ArrayList<>();
        if (rec instanceof ShapedOreRecipe) for (Object o : ((ShapedOreRecipe) rec).getInput()) raw.add(o);
        else if (rec instanceof ShapelessOreRecipe) raw.addAll(((ShapelessOreRecipe) rec).getInput());
        else if (rec instanceof ShapedRecipes) for (ItemStack s : ((ShapedRecipes) rec).recipeItems) raw.add(s);
        else if (rec instanceof ShapelessRecipes) raw.addAll(((ShapelessRecipes) rec).recipeItems);
        else return null;
        List<String> out = new ArrayList<>();
        for (Object o : raw) {
            if (o == null) continue;
            if (o instanceof ItemStack) out.add(id((ItemStack) o));
            else if (o instanceof List) {
                List<String> alt = new ArrayList<>();
                for (Object s : (List<?>) o) if (s instanceof ItemStack) alt.add(id((ItemStack) s));
                out.add(alt.isEmpty() ? "EMPTYORE" : String.join("|", alt));
            }
        }
        return out;
    }

    private static String id(ItemStack s) {
        if (s == null || s.getItem() == null) return "null";
        ResourceLocation r = Item.REGISTRY.getNameForObject(s.getItem());
        return r + "@" + s.getMetadata();
    }
}
