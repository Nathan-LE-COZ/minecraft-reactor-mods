package com.newreactors.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.IStringSerializable;

/**
 * Casing de réacteur. Formé, il prend la texture de sa position dans la coque : coin, arête (selon l'axe)
 * ou face. La coque dessine ainsi un cadre sur les arêtes, quelle que soit la taille du réacteur.
 * Meta : 0 = normal ; 1 + (palier - 1) × 5 + partie.
 */
public class ReactorCasingBlock extends FormedBlock {

    public enum Part implements IStringSerializable {
        FACE, CORNER, FRAME_X, FRAME_Y, FRAME_Z;

        @Override
        public String getName() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    public static final PropertyEnum<Part> PART = PropertyEnum.create("part", Part.class);

    public ReactorCasingBlock(Material material, String name, float hardness, int harvestLevel) {
        super(material, name, hardness, harvestLevel);
        setDefaultState(blockState.getBaseState().withProperty(FORMED, Form.NONE).withProperty(PART, Part.FACE));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FORMED, PART);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        Form f = state.getValue(FORMED);
        if (f == Form.NONE) return 0;
        return 1 + (f.ordinal() - 1) * Part.values().length + state.getValue(PART).ordinal();
    }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) {
        if (meta <= 0 || meta > 15) return getDefaultState();
        int n = Part.values().length;
        return getDefaultState()
                .withProperty(FORMED, Form.values()[1 + (meta - 1) / n])
                .withProperty(PART, Part.values()[(meta - 1) % n]);
    }

    /** Partie de la coque d'après la position dans la boîte [min, max] (bornes incluses). */
    public static Part partAt(int x, int y, int z, int x0, int y0, int z0, int x1, int y1, int z1) {
        boolean bx = x == x0 || x == x1, by = y == y0 || y == y1, bz = z == z0 || z == z1;
        int n = (bx ? 1 : 0) + (by ? 1 : 0) + (bz ? 1 : 0);
        if (n >= 3) return Part.CORNER;
        if (n == 2) return !bx ? Part.FRAME_X : !by ? Part.FRAME_Y : Part.FRAME_Z;
        return Part.FACE;
    }
}
