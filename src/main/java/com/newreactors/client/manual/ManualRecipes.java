package com.newreactors.client.manual;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lit les recettes réellement enregistrées (établi + four) pour les afficher dans le manuel.
 * Le manuel reste donc toujours synchro avec ModRecipes, sans recopier les patterns.
 */
public final class ManualRecipes {

    /** Une recette affichable : 9 cases (liste d'alternatives OreDict, vide = case vide) + résultat. */
    public static final class Grid {
        public final List<List<ItemStack>> cells;
        public final ItemStack output;
        public final boolean smelting;

        Grid(List<List<ItemStack>> cells, ItemStack output, boolean smelting) {
            this.cells = cells;
            this.output = output;
            this.smelting = smelting;
        }
    }

    private static Map<String, List<Grid>> cache;
    private static Field shapedWidth;
    private static Field shapedHeight;

    private ManualRecipes() {}

    /** Recettes produisant cet item (même item + même meta). Liste vide si aucune. */
    public static List<Grid> forOutput(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return Collections.emptyList();
        build();
        List<Grid> l = cache.get(key(stack));
        return l == null ? Collections.<Grid>emptyList() : l;
    }

    private static String key(ItemStack s) {
        int meta = s.getMetadata() == OreDictionary.WILDCARD_VALUE ? 0 : s.getMetadata();
        return s.getItem().getRegistryName() + "@" + meta;
    }

    private static void build() {
        if (cache != null) return;
        cache = new HashMap<>();
        for (IRecipe r : CraftingManager.getInstance().getRecipeList()) {
            ItemStack out = r.getRecipeOutput();
            if (out == null || out.getItem() == null) continue;
            List<List<ItemStack>> cells = cells(r);
            if (cells == null) continue;
            add(out, new Grid(cells, out, false));
        }
        for (Map.Entry<ItemStack, ItemStack> e : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
            ItemStack out = e.getValue();
            if (out == null || out.getItem() == null || e.getKey() == null) continue;
            List<List<ItemStack>> cells = emptyCells();
            cells.set(4, expand(e.getKey()));
            add(out, new Grid(cells, out, true));
        }
    }

    private static void add(ItemStack out, Grid g) {
        String k = key(out);
        List<Grid> l = cache.get(k);
        if (l == null) {
            l = new ArrayList<>();
            cache.put(k, l);
        }
        l.add(g);
    }

    /** Convertit une recette en grille 3×3, null si le type de recette n'est pas lisible. */
    private static List<List<ItemStack>> cells(IRecipe r) {
        List<List<ItemStack>> cells = emptyCells();
        if (r instanceof ShapedOreRecipe) {
            Object[] in = ((ShapedOreRecipe) r).getInput();
            int w = shapedDim(r, true);
            int h = shapedDim(r, false);
            if (w <= 0 || h <= 0 || w > 3 || h > 3) return null;
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) cells.set(y * 3 + x, expand(in[y * w + x]));
            return cells;
        }
        if (r instanceof ShapedRecipes) {
            ShapedRecipes s = (ShapedRecipes) r;
            if (s.recipeWidth > 3 || s.recipeHeight > 3) return null;
            for (int y = 0; y < s.recipeHeight; y++) {
                for (int x = 0; x < s.recipeWidth; x++) {
                    cells.set(y * 3 + x, expand(s.recipeItems[y * s.recipeWidth + x]));
                }
            }
            return cells;
        }
        List<?> in = null;
        if (r instanceof ShapelessOreRecipe) in = ((ShapelessOreRecipe) r).getInput();
        if (r instanceof ShapelessRecipes) in = ((ShapelessRecipes) r).recipeItems;
        if (in == null || in.size() > 9) return null;
        for (int i = 0; i < in.size(); i++) cells.set(i, expand(in.get(i)));
        return cells;
    }

    private static int shapedDim(IRecipe r, boolean width) {
        try {
            if (shapedWidth == null) {
                shapedWidth = ShapedOreRecipe.class.getDeclaredField("width");
                shapedHeight = ShapedOreRecipe.class.getDeclaredField("height");
                shapedWidth.setAccessible(true);
                shapedHeight.setAccessible(true);
            }
            return (width ? shapedWidth : shapedHeight).getInt(r);
        } catch (ReflectiveOperationException e) {
            return -1;
        }
    }

    private static List<List<ItemStack>> emptyCells() {
        List<List<ItemStack>> cells = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) cells.add(Collections.<ItemStack>emptyList());
        return cells;
    }

    /** ItemStack ou liste OreDict -> alternatives affichables (méta joker ramenée à 0). */
    private static List<ItemStack> expand(Object o) {
        List<ItemStack> out = new ArrayList<>();
        if (o instanceof ItemStack) {
            out.add(normalize((ItemStack) o));
        } else if (o instanceof List) {
            for (Object e : (List<?>) o) if (e instanceof ItemStack) out.add(normalize((ItemStack) e));
        }
        return out;
    }

    private static ItemStack normalize(ItemStack s) {
        ItemStack c = s.copy();
        c.stackSize = 1;
        if (c.getMetadata() == OreDictionary.WILDCARD_VALUE) c.setItemDamage(0);
        return c;
    }
}
