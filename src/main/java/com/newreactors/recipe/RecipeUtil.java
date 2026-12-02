package com.newreactors.recipe;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.oredict.OreDictionary;

/** Accès sûrs aux items d'autres mods et aux OreDict avec fallback. */
public final class RecipeUtil {

    private RecipeUtil() {}

    /** Item d'un autre mod (ex. "enderio:itemBasicCapacitor") ou null si le mod est absent. */
    public static ItemStack ext(String modid, String registryName, int meta, int count) {
        if (!Loader.isModLoaded(modid)) return null;
        Item item = Item.getByNameOrId(registryName);
        return item == null ? null : new ItemStack(item, count, meta);
    }

    /** Nom OreDict s'il existe, sinon le fallback (qui peut être un ItemStack, Item, Block ou String). */
    public static Object ore(String name, Object fallback) {
        return OreDictionary.doesOreNameExist(name) ? name : fallback;
    }
}
