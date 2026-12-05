package com.newreactors.block;

import com.newreactors.sim.fluid.FluidTransport;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/**
 * Réservoir : un seul fluide, capacité selon la matière (acier 16 000 mB, Nébrium 64 000 mB).
 * Remplissage et vidange par toutes les faces ; pousse lui-même (1000 mB/t par face) par le fond (le dessus pour un
 * gaz) vers le bloc collé, puis par les autres faces vers tuyaux, machines et ports (pas vers un autre réservoir),
 * sauf s'il reçoit un signal redstone. Contenu synchronisé pour le rendu.
 */
public class FluidTankTile extends TileEntity implements ITickable {

    private static final int SYNC_PERIOD = 5;

    private FluidStack fluid;
    private boolean syncPending;
    private boolean pushing;

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public FluidTransport.Carrier carrier() {
        if (getWorld() == null) return FluidTransport.Carrier.STEEL;
        Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof FluidTankBlock ? ((FluidTankBlock) b).getCarrier() : FluidTransport.Carrier.STEEL;
    }

    public int capacity() { return FluidTransport.capacity(carrier()); }

    public FluidStack getFluid() { return fluid == null ? null : fluid.copy(); }

    void setFluid(FluidStack fs) {
        fluid = fs == null || fs.amount <= 0 ? null : fs.copy();
        changed();
    }

    private void changed() {
        markDirty();
        syncPending = true;
    }

    public IFluidHandler getHandler() { return handler; }

    private final IFluidHandler handler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[] {new FluidTankProperties(getFluid(), capacity(), true, true)};
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || resource.amount <= 0 || resource.getFluid() == null) return 0;
            if (!FluidTransport.tankAccepts(carrier(), resource.getFluid().getName())) return 0;
            if (fluid != null && !fluid.isFluidEqual(resource)) return 0;
            int have = fluid == null ? 0 : fluid.amount;
            int n = Math.min(capacity() - have, resource.amount);
            if (n <= 0) return 0;
            if (doFill) {
                if (fluid == null) {
                    fluid = resource.copy();
                    fluid.amount = n;
                } else {
                    fluid.amount += n;
                }
                changed();
            }
            return n;
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (resource == null || fluid == null || !fluid.isFluidEqual(resource)) return null;
            return drain(resource.amount, doDrain);
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            if (fluid == null || maxDrain <= 0) return null;
            FluidStack out = fluid.copy();
            out.amount = Math.min(maxDrain, fluid.amount);
            if (doDrain) {
                fluid.amount -= out.amount;
                if (fluid.amount <= 0) fluid = null;
                changed();
            }
            return out;
        }
    };

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        if (fluid != null && !pushing && !w.isBlockPowered(getPos())) push(w);
        if (syncPending && w.getTotalWorldTime() % SYNC_PERIOD == 0) {
            syncPending = false;
            IBlockState s = w.getBlockState(getPos());
            w.notifyBlockUpdate(getPos(), s, s, 3);
            w.updateComparatorOutputLevel(getPos(), s.getBlock());
        }
    }

    /**
     * Vrai pendant une poussée latérale : les tuyaux ne livrent alors pas aux autres réservoirs
     * (sinon deux réservoirs reliés par tuyau se renverraient le fluide en boucle).
     */
    static boolean sidePush;

    /** Fond d'abord (dessus pour un gaz : colonnes de réservoirs), puis les autres faces vers tuyaux, machines, ports. */
    private void push(World w) {
        EnumFacing main = FluidTransport.outputDown(fluid.getFluid().isGaseous(fluid)) ? EnumFacing.DOWN : EnumFacing.UP;
        pushing = true;
        try {
            pushTo(w, main, false);
            for (EnumFacing f : EnumFacing.values()) {
                if (fluid == null) break;
                if (f != main) pushTo(w, f, true);
            }
        } finally {
            pushing = false;
        }
    }

    private void pushTo(World w, EnumFacing out, boolean side) {
        if (fluid == null) return;
        TileEntity te = w.getTileEntity(getPos().offset(out));
        if (te == null || (side && te instanceof FluidTankTile)
                || !te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, out.getOpposite())) return;
        IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, out.getOpposite());
        if (h == null) return;
        FluidStack offer = fluid.copy();
        offer.amount = Math.min(fluid.amount, FluidTransport.TANK_PUSH_PER_TICK);
        sidePush = side;
        try {
            int n = h.fill(offer, true);
            if (n > 0) handler.drain(n, true);
        } finally {
            sidePush = false;
        }
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) handler;
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (fluid != null) tag.setTag("Fluid", fluid.writeToNBT(new NBTTagCompound()));
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        fluid = tag.hasKey("Fluid") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("Fluid")) : null;
    }

    @Override
    public NBTTagCompound getUpdateTag() { return writeToNBT(new NBTTagCompound()); }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() { return new SPacketUpdateTileEntity(getPos(), 0, getUpdateTag()); }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) { readFromNBT(pkt.getNbtCompound()); }
}
