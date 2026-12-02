package com.newreactors.recipe;

import com.newreactors.material.MaterialNBT;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;

/**
 * Assemblage combustible : copie les données matière (NRMaterial) d'une pastille vers l'assemblage.
 * Sans ça, l'assemblage sortirait avec l'uranium naturel par défaut.
 */
public class FuelAssemblyRecipe extends ShapelessOreRecipe {

    public FuelAssemblyRecipe(ItemStack result, Object... ingredients) {
        super(result, ingredients);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        ItemStack out = super.getCraftingResult(inv).copy();
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (s != null && s.hasTagCompound() && s.getTagCompound().hasKey(MaterialNBT.KEY)) {
                MaterialNBT.set(out, MaterialNBT.get(s));
                break;
            }
        }
        return out;
    }
}
