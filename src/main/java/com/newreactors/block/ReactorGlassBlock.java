package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.BlockBreakable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Verre de réacteur : hublot accepté partout dans la coque. Les faces entre deux verres ne sont pas dessinées. */
public class ReactorGlassBlock extends BlockBreakable {

    public ReactorGlassBlock(String name) {
        super(Material.GLASS, false);
        setUnlocalizedName("newreactors." + name);
        setHardness(5.0f);
        setResistance(15.0f);
        setHarvestLevel("pickaxe", 2);
        setSoundType(SoundType.GLASS);
        setCreativeTab(NewReactors.TAB);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }
}
