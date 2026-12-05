package com.newreactors.block;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.power.EnergyRoute;
import com.newreactors.sim.power.EnergyRoute.Node;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;

/**
 * Conduit à connexions : tuyau (fluides, acier ou Nébrium), arbre de transmission, ligne HT, câble BT, câble d'objets.
 * Les connexions sont calculées à l'affichage (getActualState) ; le transport passe par {@link ConduitTile}.
 */
public class ConduitBlock extends Block implements ITileEntityProvider {

    public enum Kind {
        PIPE(null, 3), SHAFT(Node.SHAFT, 2), HV(Node.HV, 3), LV(Node.LV, 2), ITEM(null, 3), NEBRIUM_PIPE(null, 3);

        /** Rôle énergie (null pour le tuyau et le câble d'objets). */
        public final Node node;
        /** Demi-épaisseur du conduit en pixels (sur 16). */
        public final int radius;

        Kind(Node node, int radius) {
            this.node = node;
            this.radius = radius;
        }

        /** Tuyau (acier ou Nébrium). */
        public boolean isFluid() { return this == PIPE || this == NEBRIUM_PIPE; }

        /** Matière du tuyau pour les règles de transport ; null si ce n'est pas un tuyau. */
        public com.newreactors.sim.fluid.FluidTransport.Carrier carrier() {
            return this == PIPE ? com.newreactors.sim.fluid.FluidTransport.Carrier.STEEL
                    : this == NEBRIUM_PIPE ? com.newreactors.sim.fluid.FluidTransport.Carrier.NEBRIUM : null;
        }
    }

    public static final PropertyBool NORTH = PropertyBool.create("north");
    public static final PropertyBool SOUTH = PropertyBool.create("south");
    public static final PropertyBool EAST = PropertyBool.create("east");
    public static final PropertyBool WEST = PropertyBool.create("west");
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyBool DOWN = PropertyBool.create("down");

    private final Kind kind;

    public ConduitBlock(String name, Kind kind, float hardness) {
        super(Material.IRON);
        this.kind = kind;
        setUnlocalizedName("newreactors." + name);
        setHardness(hardness);
        setResistance(hardness * 3.0f);
        setHarvestLevel("pickaxe", 0);
        setCreativeTab(NewReactors.TAB);
        setDefaultState(blockState.getBaseState().withProperty(NORTH, false).withProperty(SOUTH, false)
                .withProperty(EAST, false).withProperty(WEST, false).withProperty(UP, false).withProperty(DOWN, false));
    }

    public Kind getKind() { return kind; }

    public static PropertyBool prop(EnumFacing f) {
        switch (f) {
            case NORTH: return NORTH;
            case SOUTH: return SOUTH;
            case EAST: return EAST;
            case WEST: return WEST;
            case UP: return UP;
            default: return DOWN;
        }
    }

    /** Connexion visuelle vers {@code f} : même conduit, ou bloc compatible (capability fluide / maillon d'énergie). */
    public boolean connects(IBlockAccess w, BlockPos pos, EnumFacing f) {
        BlockPos n = pos.offset(f);
        Block b = w.getBlockState(n).getBlock();
        if (b instanceof ConduitBlock) return ((ConduitBlock) b).kind == kind;
        TileEntity te = w.getTileEntity(n);
        if (te == null) return false;
        if (kind.isFluid()) return te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
        if (kind == Kind.ITEM && te instanceof ItemExtractorTile) {
            // le câble ne se raccorde qu'au manchon arrière de l'extracteur
            IBlockState s = w.getBlockState(n);
            return s.getBlock() instanceof ItemExtractorBlock && s.getValue(ItemExtractorBlock.FACING) == f;
        }
        if (kind == Kind.ITEM) return te.hasCapability(net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, f.getOpposite());
        Node other = EnergyNodes.classify(te);
        return other != null && (EnergyRoute.canFeed(other, kind.node) || EnergyRoute.canFeed(kind.node, other));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, NORTH, SOUTH, EAST, WEST, UP, DOWN);
    }

    @Override
    public int getMetaFromState(IBlockState state) { return 0; }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getStateFromMeta(int meta) { return getDefaultState(); }

    @Override
    @SuppressWarnings("deprecation")
    public IBlockState getActualState(IBlockState state, IBlockAccess w, BlockPos pos) {
        IBlockState s = state;
        for (EnumFacing f : EnumFacing.values()) s = s.withProperty(prop(f), connects(w, pos, f));
        return s;
    }

    @Override
    @SuppressWarnings("deprecation")
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess w, BlockPos pos) {
        double r = kind.radius / 16.0, lo = 0.5 - r, hi = 0.5 + r;
        double x0 = lo, y0 = lo, z0 = lo, x1 = hi, y1 = hi, z1 = hi;
        if (connects(w, pos, EnumFacing.WEST)) x0 = 0;
        if (connects(w, pos, EnumFacing.EAST)) x1 = 1;
        if (connects(w, pos, EnumFacing.DOWN)) y0 = 0;
        if (connects(w, pos, EnumFacing.UP)) y1 = 1;
        if (connects(w, pos, EnumFacing.NORTH)) z0 = 0;
        if (connects(w, pos, EnumFacing.SOUTH)) z1 = 1;
        return new AxisAlignedBB(x0, y0, z0, x1, y1, z1);
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public void neighborChanged(IBlockState state, World w, BlockPos pos, Block blockIn) {
        ConduitTile.invalidate(w);
    }

    @Override
    public void onBlockAdded(World w, BlockPos pos, IBlockState state) {
        ConduitTile.invalidate(w);
    }

    @Override
    public void breakBlock(World w, BlockPos pos, IBlockState state) {
        ConduitTile.invalidate(w);
        super.breakBlock(w, pos, state);
    }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public void addInformation(net.minecraft.item.ItemStack stack, net.minecraft.entity.player.EntityPlayer player,
                               java.util.List<String> tooltip, boolean advanced) {
        if (kind == Kind.PIPE) tooltip.add(net.minecraft.client.resources.I18n.format("tooltip.newreactors.steel_no_nebrium"));
        if (kind == Kind.NEBRIUM_PIPE) tooltip.add(net.minecraft.client.resources.I18n.format("tooltip.newreactors.nebrium_pipe"));
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new ConduitTile(); }
}
