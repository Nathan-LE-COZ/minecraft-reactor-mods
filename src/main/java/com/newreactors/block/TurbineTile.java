package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.sim.reactor.CondenserModel;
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
 * Turbine : vapeur propre -> RF, vapeur détendue -> condenseurs adjacents (MK2/MK3 : 50 % sans condenseur). Débit max 1000 mB/t. Le RF est poussé vers les voisins énergie.
 */
public class TurbineTile extends TileEntity implements ITickable, com.newreactors.gui.InfoTile {

    private final FluidTank steam = new FluidTank(10000);
    private int lastRf;
    private int lastCondensed;
    private int lastMb;
    private boolean sized;
    /** Contrôleur qui pousse sa vapeur en ce moment (posé par ReactorTile autour de ses envois, thread serveur). */
    static BlockPos sendingReactor;
    /** Réacteur qui a fourni la vapeur, et tick monde du dernier apport : le RF part vers ses ports électriques. */
    private BlockPos feeder;
    private long feederTick;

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
        // vapeur détendue vers le condenseur (collé ou par tuyau) ; MK2/MK3 sans condensation : rendement réduit
        int condensed = 0;
        for (EnumFacing f : EnumFacing.values()) {
            if (condensed >= mb) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof TurbineTile || te instanceof ReactorTile || te instanceof ReactorPortTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h != null) condensed += h.fill(new FluidStack(ModFluids.EXHAUST_STEAM, mb - condensed), true);
        }
        lastCondensed = condensed;
        lastMb = mb;
        lastRf = CondenserModel.turbineRf(tier(), mb, condensed);
        pushEnergy(w, lastRf);
        // ronronnement : son de 2 s rejoué toutes les 40 ticks tant que la turbine produit
        if (lastRf > 0 && (w.getTotalWorldTime() + getPos().hashCode()) % 40 == 0) {
            w.playSound(null, getPos(), com.newreactors.init.ModSounds.TURBINE_RUN,
                    net.minecraft.util.SoundCategory.BLOCKS, 0.8f, 1.0f - 0.08f * tier().ordinal());
        }
        markDirty();
    }

    /** Pousse le RF vers les alternateurs, collés ou au bout d'un arbre de transmission (cf. EnergyRoute). */
    private void pushEnergy(World w, int rf) {
        int remaining = rf;
        for (EnumFacing f : EnumFacing.values()) {
            if (remaining <= 0) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (!com.newreactors.sim.power.EnergyRoute.canFeed(com.newreactors.sim.power.EnergyRoute.Node.TURBINE,
                    EnergyNodes.classify(te))) continue;
            if (!te.hasCapability(CapabilityEnergy.ENERGY, f.getOpposite())) continue;
            IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, f.getOpposite());
            if (target != null) {
                remaining -= target.receiveEnergy(remaining, false);
            }
        }
        // Reste : port électrique de la cuve qui a fourni la vapeur (par tuyau ou collée), s'il est récent
        if (remaining > 0 && feeder != null && w.getTotalWorldTime() - feederTick <= 40 && w.isBlockLoaded(feeder)) {
            TileEntity te = w.getTileEntity(feeder);
            if (te instanceof ReactorTile && ((ReactorTile) te).isValid()) {
                remaining -= ((ReactorTile) te).deliverPower(remaining, false);
            }
        }
    }

    /** Réacteur qui alimente cette turbine (null si aucun depuis 2 s). */
    public BlockPos getFeeder() {
        World w = getWorld();
        return feeder != null && w != null && w.getTotalWorldTime() - feederTick <= 40 ? feeder : null;
    }

    public int getLastRf() { return lastRf; }

    @Override
    public int[] guiValues() {
        com.newreactors.sim.reactor.TurbineTier t = tier();
        return new int[] {steam.getFluidAmount(), steam.getCapacity(), lastMb, t.maxSteamPerTick, lastRf, lastCondensed,
                t.ordinal(), getFeeder() != null ? 1 : 0};
    }
    public int getLastCondensed() { return lastCondensed; }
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
            return steam.getTankProperties();
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || !com.newreactors.core.ModCompat.isCleanSteam(resource.getFluid())) return 0;
            // vapeur d'un autre mod (« steam » : Thermal, Mekanism, Railcraft) = vapeur propre
            int n = steam.fill(new FluidStack(ModFluids.CLEAN_STEAM, resource.amount), doFill);
            if (doFill && n > 0 && sendingReactor != null && getWorld() != null) {
                feeder = sendingReactor;
                feederTick = getWorld().getTotalWorldTime();
            }
            return n;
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
