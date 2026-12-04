package com.newreactors.core;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Bloc de base : dureté, niveau de récolte pioche, onglet créatif. */
public class NRBlock extends Block {
    /** Minerais : modèle à 2 couches (pierre du jeu + éclats transparents), il faut le rendu découpé. */
    private final boolean overlay;

    public NRBlock(Material material, String name, float hardness, int harvestLevel) {
        super(material);
        setUnlocalizedName("newreactors." + name);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(NewReactors.TAB);
        this.overlay = name.endsWith("_ore");
    }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getBlockLayer() {
        return overlay ? net.minecraft.util.BlockRenderLayer.CUTOUT_MIPPED : super.getBlockLayer();
    }
}
