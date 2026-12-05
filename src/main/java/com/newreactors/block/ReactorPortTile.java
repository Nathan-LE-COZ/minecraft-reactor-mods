package com.newreactors.block;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import com.newreactors.sim.power.EnergyRoute;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.EmptyHandler;

/** Port de coque : délègue au contrôleur qui l'a enregistré à la dernière validation. */
public class ReactorPortTile extends TileEntity implements ITickable {

    /** Forge recrée par défaut le TileEntity moddé à chaque changement d'état (ACTIVE, FACING, FORMED) :
     *  inventaire, fluides et progression seraient perdus. On ne le recrée qu'au changement de bloc. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, net.minecraft.block.state.IBlockState oldState,
                                 net.minecraft.block.state.IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }


    private BlockPos controller;

    /**
     * Port Nébrium : faces d'entrée (bit = EnumFacing.ordinal). Une face par laquelle un tuyau / réservoir a livré de
     * l'enrichi devient face d'entrée : l'appauvri n'y est jamais renvoyé (il polluerait le réseau d'enrichi).
     * Oubliée quand le voisin disparaît.
     */
    private int nebriumInputFaces;

    public int getNebriumInputFaces() { return nebriumInputFaces; }

    private void markNebriumInput(EnumFacing f) {
        if (f == null || (nebriumInputFaces & (1 << f.ordinal())) != 0) return;
        World w = getWorld();
        if (w == null) return;
        TileEntity te = w.getTileEntity(getPos().offset(f));
        // seau à la main : pas de voisin à protéger
        if (te == null || !te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) return;
        nebriumInputFaces |= 1 << f.ordinal();
        markDirty();
    }

    private void forgetVanishedInputs(World w) {
        if (nebriumInputFaces == 0) return;
        for (EnumFacing f : EnumFacing.values()) {
            if ((nebriumInputFaces & (1 << f.ordinal())) == 0) continue;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || !te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) {
                nebriumInputFaces &= ~(1 << f.ordinal());
                markDirty();
            }
        }
    }

    /** Vue par face du port Nébrium : remplit l'enrichi du contrôleur et retient la face d'entrée. */
    private final class NebriumFace implements IFluidHandler {
        private final EnumFacing face;
        NebriumFace(EnumFacing face) { this.face = face; }
        private IFluidHandler target() { ReactorTile r = reactor(); return r == null ? EMPTY_FLUID : r.getNebriumHandler(); }
        @Override public IFluidTankProperties[] getTankProperties() { return target().getTankProperties(); }
        @Override public int fill(FluidStack resource, boolean doFill) {
            int n = target().fill(resource, doFill);
            if (doFill && n > 0) markNebriumInput(face);
            return n;
        }
        @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return target().drain(resource, doDrain); }
        @Override public FluidStack drain(int maxDrain, boolean doDrain) { return target().drain(maxDrain, doDrain); }
    }

    private final IFluidHandler[] nebriumFaces = new IFluidHandler[7];

    public ReactorPortBlock.Kind getKind() {
        if (getWorld() == null) return null;
        Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof ReactorPortBlock ? ((ReactorPortBlock) b).getKind() : null;
    }

    void setController(BlockPos c) {
        if (c == null ? controller == null : c.equals(controller)) return;
        controller = c;
        markDirty();
    }

    /** Contrôleur relié, si la structure est valide et que ce port en fait partie ; null sinon. */
    public ReactorTile reactor() {
        World w = getWorld();
        if (w == null || controller == null || !w.isBlockLoaded(controller)) return null;
        TileEntity te = w.getTileEntity(controller);
        if (!(te instanceof ReactorTile)) return null;
        ReactorTile r = (ReactorTile) te;
        return r.isValid() && r.hasPort(getPos()) ? r : null;
    }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        ReactorPortBlock.Kind k = getKind();
        if (k == ReactorPortBlock.Kind.STEAM) {
            ReactorTile r = reactor();
            if (r != null) r.pushSteamFromPort(w, getPos());
        } else if (k == ReactorPortBlock.Kind.NEBRIUM) {
            ReactorTile r = reactor();
            forgetVanishedInputs(w);
            if (r != null) r.pushDepletedFromPort(w, getPos(), nebriumInputFaces);
        } else if (k == ReactorPortBlock.Kind.FUEL_OUT && w.getTotalWorldTime() % PUSH_PERIOD == 0) {
            pushWaste(w);
        }
    }

    /** Port combustible usé : cadence d'éjection (ticks), un objet par emplacement et par passage. */
    public static final int PUSH_PERIOD = 10;

    private final FuelPortHandler.Source fuelSource = () -> {
        ReactorTile r = reactor();
        return r == null ? null : r.getFuelHandler();
    };
    private final FuelPortHandler fuelIn = new FuelPortHandler(fuelSource, FuelPortHandler.Mode.IN);
    private final FuelPortHandler fuelOut = new FuelPortHandler(fuelSource, FuelPortHandler.Mode.OUT);
    private final FuelPortHandler fuelGui = new FuelPortHandler(fuelSource, FuelPortHandler.Mode.GUI);

    /** Vue des emplacements du contrôleur pour la GUI du port (neufs seulement en entrée, retrait libre). */
    public FuelPortHandler getGuiHandler() { return fuelGui; }

    /** Pousse les assemblages usés et le corium vers les inventaires voisins hors réacteur (câble d'objets, coffre…). */
    private void pushWaste(World w) {
        if (reactor() == null) return;
        for (EnumFacing f : EnumFacing.values()) {
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof ReactorTile || te instanceof ReactorPortTile) continue;
            if (!te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IItemHandler target = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, f.getOpposite());
            if (target == null) continue;
            for (int i = 0; i < fuelOut.getSlots(); i++) {
                net.minecraft.item.ItemStack one = fuelOut.extractItem(i, 1, true);
                if (one == null) continue;
                if (net.minecraftforge.items.ItemHandlerHelper.insertItem(target, one, true) != null) continue;
                net.minecraftforge.items.ItemHandlerHelper.insertItem(target, fuelOut.extractItem(i, 1, false), false);
            }
        }
    }

    /** Port non relié : aucun réservoir. */
    private static final IFluidHandler EMPTY_FLUID = new IFluidHandler() {
        @Override public IFluidTankProperties[] getTankProperties() { return new IFluidTankProperties[0]; }
        @Override public int fill(FluidStack resource, boolean doFill) { return 0; }
        @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }
        @Override public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    };

    /** Port d'eau : remplissage seulement. Port de vapeur : vidange seulement (pompes d'autres mods). */
    private final IFluidHandler fluid = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            ReactorTile r = reactor();
            if (r == null) return new IFluidTankProperties[0];
            return getKind() == ReactorPortBlock.Kind.WATER ? r.getPortWaterHandler().getTankProperties()
                    : r.getSteamTankProperties();
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            ReactorTile r = reactor();
            if (r == null || getKind() != ReactorPortBlock.Kind.WATER) return 0;
            return r.getPortWaterHandler().fill(resource, doFill);
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            ReactorTile r = reactor();
            if (r == null || resource == null || getKind() != ReactorPortBlock.Kind.STEAM) return null;
            FluidStack d = r.drainSteam(resource.amount, false);
            if (d == null || !d.isFluidEqual(resource)) return null;
            return r.drainSteam(resource.amount, doDrain);
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            ReactorTile r = reactor();
            if (r == null || getKind() != ReactorPortBlock.Kind.STEAM) return null;
            return r.drainSteam(maxDrain, doDrain);
        }
    };

    /**
     * Port électrique : pas de stock. Reçoit seulement d'une turbine ou d'un arbre collés (renvoyé tout de suite
     * vers la sortie par le contrôleur) ; la sortie vers ligne HT / sous-station est poussée par le contrôleur.
     */
    private final IEnergyStorage[] energy = new IEnergyStorage[7];

    private IEnergyStorage energyFace(final EnumFacing side) {
        int i = side == null ? 6 : side.ordinal();
        if (energy[i] == null) {
            energy[i] = new IEnergyStorage() {
                @Override
                public int receiveEnergy(int maxReceive, boolean simulate) {
                    ReactorTile r = reactor();
                    if (r == null || side == null || maxReceive <= 0) return 0;
                    EnergyRoute.Node src = EnergyNodes.classify(getWorld().getTileEntity(getPos().offset(side)));
                    if (src != EnergyRoute.Node.TURBINE && src != EnergyRoute.Node.SHAFT) return 0;
                    return r.deliverPower(maxReceive, simulate);
                }
                @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
                @Override public int getEnergyStored() { return 0; }
                @Override public int getMaxEnergyStored() { return 0; }
                @Override public boolean canExtract() { return false; }
                @Override public boolean canReceive() { return reactor() != null; }
            };
        }
        return energy[i];
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        ReactorPortBlock.Kind k = getKind();
        if ((k == ReactorPortBlock.Kind.ACCESS || k == ReactorPortBlock.Kind.FUEL_IN || k == ReactorPortBlock.Kind.FUEL_OUT)
                && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return true;
        if ((k == ReactorPortBlock.Kind.WATER || k == ReactorPortBlock.Kind.STEAM || k == ReactorPortBlock.Kind.NEBRIUM)
                && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return true;
        if (k == ReactorPortBlock.Kind.POWER && capability == CapabilityEnergy.ENERGY) return true;
        return super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        ReactorPortBlock.Kind k = getKind();
        if (k == ReactorPortBlock.Kind.ACCESS && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            ReactorTile r = reactor();
            IItemHandler h = r == null ? EmptyHandler.INSTANCE : r.getFuelHandler();
            return (T) h;
        }
        if (k == ReactorPortBlock.Kind.FUEL_IN && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) fuelIn;
        if (k == ReactorPortBlock.Kind.FUEL_OUT && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) fuelOut;
        if (k == ReactorPortBlock.Kind.NEBRIUM && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            int i = facing == null ? 6 : facing.ordinal();
            if (nebriumFaces[i] == null) nebriumFaces[i] = new NebriumFace(facing);
            return (T) nebriumFaces[i];
        }
        if ((k == ReactorPortBlock.Kind.WATER || k == ReactorPortBlock.Kind.STEAM)
                && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return (T) fluid;
        }
        if (k == ReactorPortBlock.Kind.POWER && capability == CapabilityEnergy.ENERGY) return (T) energyFace(facing);
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (controller != null) tag.setLong("controller", controller.toLong());
        if (nebriumInputFaces != 0) tag.setByte("nebriumIn", (byte) nebriumInputFaces);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        controller = tag.hasKey("controller") ? BlockPos.fromLong(tag.getLong("controller")) : null;
        nebriumInputFaces = tag.getByte("nebriumIn") & 0x3F;
    }
}
