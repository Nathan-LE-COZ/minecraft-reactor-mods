package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.sim.reactor.SteamCycle;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

/**
 * Turbine MK1 : vapeur propre -> RF. Débit max 1000 mB/t. Le RF est poussé vers les voisins énergie.
 */
public class TurbineTile extends TileEntity implements ITickable {

    private final FluidTank steam = new FluidTank(10000);
    private int lastRf;
    private boolean sized;

    private com.newreactors.sim.reactor.TurbineTier tier() {
        if (getWorld() == null) return com.newreactors.sim.reactor.TurbineTier.MK1;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof TurbineBlock ? ((TurbineBlock) b).getTier() : com.newreactors.sim.reactor.TurbineTier.MK1;
    }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        if (!sized) {
            steam.setCapacity(tier().tankCapacity);
            sized = true;
        }

        FluidStack available = steam.getFluid();
        int mb = 0;
        if (available != null && available.getFluid() == ModFluids.CLEAN_STEAM) {
            mb = Math.min(tier().maxSteamPerTick, available.amount);
            steam.drainInternal(mb, true);
        }
        lastRf = SteamCycle.rfForSteam(mb);
        pushEnergy(w, lastRf);
        markDirty();
    }

    /** Pousse le RF vers les voisins qui acceptent l'énergie. */
    private void pushEnergy(World w, int rf) {
        int remaining = rf;
        for (EnumFacing f : EnumFacing.values()) {
            if (remaining <= 0) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof TurbineTile) continue;
            if (!te.hasCapability(CapabilityEnergy.ENERGY, f.getOpposite())) continue;
            IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, f.getOpposite());
            if (target != null) {
                remaining -= target.receiveEnergy(remaining, false);
            }
        }
    }

    public int getLastRf() { return lastRf; }
    public FluidTank getSteamTank() { return steam; }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) steamHandler;
        return super.getCapability(capability, facing);
    }

    /** Accepte uniquement la vapeur propre. */
    private final IFluidHandler steamHandler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[0];
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || resource.getFluid() != ModFluids.CLEAN_STEAM) return 0;
            return steam.fill(resource, doFill);
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            return null;
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            return null;
        }
    };

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("steam", steam.writeToNBT(new NBTTagCompound()));
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        steam.readFromNBT(tag.getCompoundTag("steam"));
    }
}
