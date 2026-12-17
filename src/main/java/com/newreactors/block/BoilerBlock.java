package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Chaudière de démarrage : foyer en façade (allumé quand elle chauffe), GUI combustible / eau / vapeur. */
public class BoilerBlock extends Block implements ITileEntityProvider {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool ACTIVE = PropertyBool.create("active");

    public BoilerBlock(String name) {
        super(Material.IRON);
        setUnlocalizedName("newreactors." + name);
        setHardness(3.5f);
        setResistance(17.0f);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(NewReactors.TAB);
        setDefaultState(blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(ACTIVE, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, ACTIVE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta & 3)).withProperty(ACTIVE, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(ACTIVE) ? 4 : 0);
    }

    @Override
    public IBlockState onBlockPlaced(World world, BlockPos pos, EnumFacing side, float hx, float hy, float hz,
                                     int meta, EntityLivingBase placer) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    /** Foyer allumé : éclaire comme un four. */
    @Override
    public int getLightValue(IBlockState state, IBlockAccess world, BlockPos pos) {
        if (state.getBlock() == this && state.getValue(ACTIVE)) return 13;
        return super.getLightValue(state, world, pos);
    }

    public static void setActive(World world, BlockPos pos, boolean active) {
        IBlockState s = world.getBlockState(pos);
        if (s.getBlock() instanceof BoilerBlock && s.getValue(ACTIVE) != active) {
            world.setBlockState(pos, s.withProperty(ACTIVE, active), 3);
        }
    }

    /** Fumée au-dessus et flammes devant le foyer quand elle chauffe. */
    @Override
    public void randomDisplayTick(IBlockState state, World w, BlockPos pos, Random rand) {
        if (!state.getValue(ACTIVE)) return;
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        w.spawnParticle(EnumParticleTypes.CLOUD, x + (rand.nextDouble() - 0.5) * 0.3, y + 1.05, z + (rand.nextDouble() - 0.5) * 0.3, 0, 0.05, 0);
        EnumFacing f = state.getValue(FACING);
        double off = 0.52, side = (rand.nextDouble() - 0.5) * 0.5;
        double px = x + f.getFrontOffsetX() * off + (f.getAxis() == EnumFacing.Axis.Z ? side : 0);
        double pz = z + f.getFrontOffsetZ() * off + (f.getAxis() == EnumFacing.Axis.X ? side : 0);
        w.spawnParticle(EnumParticleTypes.FLAME, px, y + 0.3, pz, 0, 0, 0);
    }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (p.isSneaking()) return false;
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof BoilerTile)) return false;
        // combustible en main : directement dans le foyer (le seau de lave est un combustible, pas de l'eau)
        if (BoilerTile.isFuel(held)) {
            if (!w.isRemote) {
                ItemStack rest = ((BoilerTile) te).getFuel().insertItem(0, held.copy(), false);
                if (!p.capabilities.isCreativeMode) p.setHeldItem(hand, rest);
            }
            return true;
        }
        if (com.newreactors.core.BucketHelper.interact(w, pos, p, hand, held, side)) return true;
        if (!w.isRemote) p.openGui(NewReactors.instance, com.newreactors.gui.GuiHandler.BOILER, w, pos.getX(), pos.getY(), pos.getZ());
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof BoilerTile) ((BoilerTile) te).dropContents();
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new BoilerTile();
    }
}
