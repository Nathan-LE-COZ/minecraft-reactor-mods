package com.newreactors.core;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Bloc de base : dureté, niveau de récolte pioche, onglet créatif. */
public class NRBlock extends Block {
    public NRBlock(Material material, String name, float hardness, int harvestLevel) {
        super(material);
        setUnlocalizedName("newreactors." + name);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(NewReactors.TAB);
    }
}
