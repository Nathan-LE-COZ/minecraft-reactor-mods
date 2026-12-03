package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;

/**
 * Bloc de coque à deux textures : normale, ou « formée » quand le contrôleur a validé la structure
 * (propriété FORMED, posée et retirée par {@link ReactorTile}).
 */
public class FormedBlock extends Block {

    public static final PropertyBool FORMED = PropertyBool.create("formed");

    public FormedBlock(Material material, String name, float hardness, int harvestLevel) {
        super(material);
        setUnlocalizedName("newreactors." + name);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(NewReactors.TAB);
        setDefaultState(blockState.getBaseState().withProperty(FORMED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FORMED);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FORMED) ? 1 : 0;
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FORMED, (meta & 1) == 1);
    }

    /** Le bloc ramassé redevient un bloc normal. */
    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }
}
