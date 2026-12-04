package com.newreactors.block;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.Tier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Bloc de machine : un bloc par couple (type, palier). Le TileEntity lit type/palier depuis ce bloc. */
public class MachineBlock extends Block implements ITileEntityProvider {

    /** Face avant (écran) tournée vers le joueur à la pose. Purement visuel : les faces E/S restent absolues. */
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    /** Machine en marche : face avant allumée (variante _front_on). Meta bit 2. */
    public static final PropertyBool ACTIVE = PropertyBool.create("active");

    private final MachineType type;
    private final Tier tier;

    public MachineBlock(MachineType type, Tier tier, String name) {
        super(Material.IRON);
        this.type = type;
        this.tier = tier;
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

    /** Four de frittage allumé : éclaire comme un four vanilla. */
    @Override
    public int getLightValue(IBlockState state, net.minecraft.world.IBlockAccess world, BlockPos pos) {
        // lire l'état passé (pas le monde) : World.setBlockState compare l'ancien et le nouvel état pour relancer l'éclairage
        if (state.getBlock() == this && state.getValue(ACTIVE) && type == MachineType.SINTER) return 13;
        return super.getLightValue(state, world, pos);
    }

    /** Change uniquement l'état visuel : le TileEntity est conservé (même bloc). */
    public static void setActive(World world, BlockPos pos, boolean active) {
        IBlockState s = world.getBlockState(pos);
        if (s.getBlock() instanceof MachineBlock && s.getValue(ACTIVE) != active) {
            world.setBlockState(pos, s.withProperty(ACTIVE, active), 3);
        }
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    public MachineType getMachineType() { return type; }
    public Tier getTier() { return tier; }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, ItemStack heldItem, EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking()) return false; // permet de poser un bloc contre la machine
        if (com.newreactors.core.BucketHelper.interact(world, pos, player, hand, heldItem, side)) return true;
        if (!world.isRemote) {
            player.openGui(NewReactors.instance, com.newreactors.gui.GuiHandler.MACHINE, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    /** Lâche l'inventaire avant de retirer le TileEntity. */
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof MachineTile) ((MachineTile) te).dropContents(world, pos);
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new MachineTile();
    }
}
