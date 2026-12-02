package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Condenseur : collé à une turbine, refroidi par une tour aéroréfrigérante ou des sources d'eau. */
public class CondenserBlock extends Block implements ITileEntityProvider {

    public CondenserBlock(String name) {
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
        return new CondenserTile();
    }
}
