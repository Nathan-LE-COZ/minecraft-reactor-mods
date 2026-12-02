package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Contrôleur du réacteur MK1 : valide le multiblock et fournit la sortie électrique. */
public class ReactorControllerBlock extends Block implements ITileEntityProvider {

    public ReactorControllerBlock(String name) {
        super(Material.IRON);
        setUnlocalizedName("newreactors." + name);
        setHardness(5.0f);
        setResistance(30.0f);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(NewReactors.TAB);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new ReactorTile();
    }
}
