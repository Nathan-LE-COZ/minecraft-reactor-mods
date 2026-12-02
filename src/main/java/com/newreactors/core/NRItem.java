package com.newreactors.core;

import net.minecraft.item.Item;

/** Item de base : nom d'enregistrement + onglet créatif. */
public class NRItem extends Item {
    public NRItem(String name) {
        setUnlocalizedName("newreactors." + name);
        setCreativeTab(NewReactors.TAB);
    }
}
