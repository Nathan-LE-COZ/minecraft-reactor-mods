package com.newreactors.block;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.reactor.ReactorTier;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.IStringSerializable;

/**
 * Bloc de coque à texture normale, ou « formée » selon le palier du réacteur quand le contrôleur a validé
 * la structure (propriété FORMED : none / mk1 / mk2 / mk3, posée et retirée par {@link ReactorTile}).
 */
public class FormedBlock extends Block {

    public enum Form implements IStringSerializable {
        NONE, MK1, MK2, MK3;

        @Override
        public String getName() { return name().toLowerCase(java.util.Locale.ROOT); }

        public static Form of(ReactorTier t) {
            switch (t) {
                case MK2: return MK2;
                case MK3: return MK3;
                default: return MK1;
            }
        }
    }

    public static final PropertyEnum<Form> FORMED = PropertyEnum.create("formed", Form.class);

    public FormedBlock(Material material, String name, float hardness, int harvestLevel) {
        super(material);
        setUnlocalizedName("newreactors." + name);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(NewReactors.TAB);
        setDefaultState(blockState.getBaseState().withProperty(FORMED, Form.NONE));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FORMED);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FORMED).ordinal();
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) {
        Form[] v = Form.values();
        return getDefaultState().withProperty(FORMED, v[Math.max(0, Math.min(v.length - 1, meta))]);
    }

    /** Le bloc ramassé redevient un bloc normal. */
    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }
}
