package com.newreactors.block;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.fluid.FluidTransport;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * Réservoir vitré : on voit le fluide monter (rendu {@code client.FluidTankRenderer}). Seau ou conteneur au clic droit,
 * main vide = contenu dans le chat. Cassé à la main, il garde son contenu (NBT de l'objet).
 */
public class FluidTankBlock extends Block implements ITileEntityProvider {

    private final FluidTransport.Carrier carrier;

    public FluidTankBlock(String name, FluidTransport.Carrier carrier) {
        super(Material.GLASS);
        this.carrier = carrier;
        setUnlocalizedName("newreactors." + name);
        setHardness(carrier == FluidTransport.Carrier.NEBRIUM ? 6.0f : 3.0f);
        setResistance(carrier == FluidTransport.Carrier.NEBRIUM ? 30.0f : 10.0f);
        setHarvestLevel("pickaxe", carrier == FluidTransport.Carrier.NEBRIUM ? 3 : 1);
        setSoundType(SoundType.GLASS);
        setCreativeTab(NewReactors.TAB);
    }

    public FluidTransport.Carrier getCarrier() { return carrier; }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @Override
    @SuppressWarnings("deprecation")
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new FluidTankTile(); }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof FluidTankTile)) return false;
        FluidTankTile tank = (FluidTankTile) te;
        if (held != null) {
            if (!held.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null)) return false;
            if (!w.isRemote) FluidUtil.interactWithFluidHandler(held, tank.getHandler(), p);
            return true;
        }
        if (!w.isRemote) {
            FluidStack fs = tank.getFluid();
            if (fs == null) {
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.tank_empty", tank.capacity()));
            } else {
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.tank_content",
                        fs.getLocalizedName(), fs.amount, tank.capacity()));
            }
        }
        return true;
    }

    /** Cassé par un joueur : l'objet garde le fluide. */
    @Override
    public void harvestBlock(World w, EntityPlayer player, BlockPos pos, IBlockState state, TileEntity te, ItemStack tool) {
        player.addStat(StatList.getBlockStats(this));
        player.addExhaustion(0.025f);
        ItemStack drop = new ItemStack(this);
        if (te instanceof FluidTankTile) {
            FluidStack fs = ((FluidTankTile) te).getFluid();
            if (fs != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setTag("Fluid", fs.writeToNBT(new NBTTagCompound()));
                drop.setTagCompound(tag);
            }
        }
        spawnAsEntity(w, pos, drop);
    }

    @Override
    public void onBlockPlacedBy(World w, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        TileEntity te = w.getTileEntity(pos);
        if (te instanceof FluidTankTile && stack.hasTagCompound() && stack.getTagCompound().hasKey("Fluid")) {
            ((FluidTankTile) te).setFluid(FluidStack.loadFluidStackFromNBT(stack.getTagCompound().getCompoundTag("Fluid")));
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    @SuppressWarnings("deprecation")
    public int getComparatorInputOverride(IBlockState state, World w, BlockPos pos) {
        TileEntity te = w.getTileEntity(pos);
        if (!(te instanceof FluidTankTile)) return 0;
        FluidStack fs = ((FluidTankTile) te).getFluid();
        return FluidTransport.comparator(fs == null ? 0 : fs.amount, ((FluidTankTile) te).capacity());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        int cap = FluidTransport.capacity(carrier);
        FluidStack fs = stack.hasTagCompound() && stack.getTagCompound().hasKey("Fluid")
                ? FluidStack.loadFluidStackFromNBT(stack.getTagCompound().getCompoundTag("Fluid")) : null;
        tooltip.add(fs == null ? I18n.format("tooltip.newreactors.tank.empty", cap)
                : I18n.format("tooltip.newreactors.tank.content", fs.getLocalizedName(), fs.amount, cap));
        tooltip.add(I18n.format("tooltip.newreactors.tank.output"));
        tooltip.add(I18n.format(carrier == FluidTransport.Carrier.NEBRIUM ? "tooltip.newreactors.tank.nebrium_ok"
                : "tooltip.newreactors.steel_no_nebrium"));
    }
}
