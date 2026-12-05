package com.newreactors.block;

import com.newreactors.core.NRBlock;
import com.newreactors.core.NewReactors;
import com.newreactors.core.WrenchItem;
import com.newreactors.gui.GuiHandler;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Extracteur d'objets : posé contre un inventaire (face avant = FACING, tournée vers lui), il en tire les objets
 * qui passent son filtre et les pousse par sa face arrière (câble d'objets, coffre…).
 * Clic main vide = GUI filtre ; clic avec la clé = tourner la face avant.
 * Modèle réduit : hotte contre l'inventaire, petit corps, manchon de la section du câble à l'arrière.
 */
public class ItemExtractorBlock extends NRBlock implements ITileEntityProvider {

    public static final PropertyDirection FACING = PropertyDirection.create("facing");

    public ItemExtractorBlock(String name) {
        super(Material.IRON, name, 2.5f, 1);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING); }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) { return getDefaultState().withProperty(FACING, EnumFacing.getFront(meta & 7)); }

    @Override
    public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getIndex(); }

    /** Face avant tournée vers le bloc contre lequel on le pose. */
    @Override
    @SuppressWarnings("deprecation")
    public IBlockState onBlockPlaced(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return getDefaultState().withProperty(FACING, side.getOpposite());
    }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (p.isSneaking()) return false;
        if (held != null && held.getItem() instanceof WrenchItem) {
            if (!w.isRemote) {
                EnumFacing next = EnumFacing.getFront((state.getValue(FACING).getIndex() + 1) % 6);
                w.setBlockState(pos, state.withProperty(FACING, next), 3);
            }
            return true;
        }
        if (held != null) return false;
        if (!w.isRemote) p.openGui(NewReactors.instance, GuiHandler.EXTRACTOR, w, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World w, BlockPos pos, IBlockState state) {
        ConduitTile.invalidate(w);
        super.breakBlock(w, pos, state);
    }

    @Override
    public void onBlockAdded(World w, BlockPos pos, IBlockState state) { ConduitTile.invalidate(w); }

    /** Boîte de la hotte + corps + manchon (plein sur l'axe avant / arrière, 12×12 en travers). */
    @Override
    @SuppressWarnings("deprecation")
    public net.minecraft.util.math.AxisAlignedBB getBoundingBox(IBlockState state, net.minecraft.world.IBlockAccess w, BlockPos pos) {
        double a = 2 / 16.0, b = 14 / 16.0;
        switch (state.getValue(FACING).getAxis()) {
            case X: return new net.minecraft.util.math.AxisAlignedBB(0, a, a, 1, b, b);
            case Y: return new net.minecraft.util.math.AxisAlignedBB(a, 0, a, b, 1, b);
            default: return new net.minecraft.util.math.AxisAlignedBB(a, a, 0, b, b, 1);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new ItemExtractorTile(); }
}
