package com.newreactors.block;

import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import java.lang.reflect.Method;

/**
 * Accès tolérant aux blocs des autres mods (câbles, tuyaux, conduits, machines) :
 * capability sur la face demandée, puis sans face (null), puis API historiques
 * (IInventory / ISidedInventory vanilla, API RF CoFH {@code cofh.api.energy} par réflexion, sans dépendance).
 */
public final class Caps {

    private Caps() {}

    // ---- Énergie ------------------------------------------------------------

    public static IEnergyStorage energy(TileEntity te, EnumFacing side) {
        if (te == null) return null;
        if (te.hasCapability(CapabilityEnergy.ENERGY, side)) {
            IEnergyStorage s = te.getCapability(CapabilityEnergy.ENERGY, side);
            if (s != null) return s;
        }
        if (side != null && te.hasCapability(CapabilityEnergy.ENERGY, null)) {
            IEnergyStorage s = te.getCapability(CapabilityEnergy.ENERGY, null);
            if (s != null) return s;
        }
        return Rf.receiver(te, side);
    }

    /** Vrai si le bloc parle énergie sur au moins une face (Forge Energy ou RF CoFH). */
    public static boolean hasEnergy(TileEntity te) {
        if (te == null) return false;
        if (te.hasCapability(CapabilityEnergy.ENERGY, null)) return true;
        for (EnumFacing f : EnumFacing.values()) if (te.hasCapability(CapabilityEnergy.ENERGY, f)) return true;
        return Rf.isRf(te);
    }

    // ---- Fluides ------------------------------------------------------------

    public static IFluidHandler fluid(TileEntity te, EnumFacing side) {
        if (te == null) return null;
        if (te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side)) {
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side);
            if (h != null) return h;
        }
        if (side != null && te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null)) {
            return te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        }
        return null;
    }

    // ---- Objets -------------------------------------------------------------

    public static IItemHandler items(TileEntity te, EnumFacing side) {
        if (te == null) return null;
        if (te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side)) {
            IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side);
            if (h != null) return h;
        }
        if (side != null && te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
            IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
            if (h != null) return h;
        }
        // vieux mods : inventaire vanilla sans capability
        if (te instanceof ISidedInventory && side != null) return new SidedInvWrapper((ISidedInventory) te, side);
        if (te instanceof IInventory) return new InvWrapper((IInventory) te);
        return null;
    }

    // ---- API RF CoFH (1.10.2 : cofh.api.energy) par réflexion ----------------

    static final class Rf {
        private static boolean init;
        private static Class<?> receiverCls, connectionCls;
        private static Method receive, stored, max, canConnect;

        private Rf() {}

        private static synchronized void init() {
            if (init) return;
            init = true;
            try {
                receiverCls = Class.forName("cofh.api.energy.IEnergyReceiver");
                receive = receiverCls.getMethod("receiveEnergy", EnumFacing.class, int.class, boolean.class);
                stored = receiverCls.getMethod("getEnergyStored", EnumFacing.class);
                max = receiverCls.getMethod("getMaxEnergyStored", EnumFacing.class);
            } catch (Throwable t) {
                receiverCls = null;
            }
            try {
                connectionCls = Class.forName("cofh.api.energy.IEnergyConnection");
                canConnect = connectionCls.getMethod("canConnectEnergy", EnumFacing.class);
            } catch (Throwable t) {
                connectionCls = null;
            }
        }

        static boolean isRf(TileEntity te) {
            init();
            return (receiverCls != null && receiverCls.isInstance(te)) || (connectionCls != null && connectionCls.isInstance(te));
        }

        static IEnergyStorage receiver(final TileEntity te, final EnumFacing side) {
            init();
            if (receiverCls == null || !receiverCls.isInstance(te)) return null;
            try {
                if (canConnect != null && connectionCls.isInstance(te) && !(Boolean) canConnect.invoke(te, side)) return null;
            } catch (Throwable t) {
                return null;
            }
            return new IEnergyStorage() {
                @Override public int receiveEnergy(int maxReceive, boolean simulate) { return call(receive, maxReceive, simulate); }
                @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
                @Override public int getEnergyStored() { return call(stored); }
                @Override public int getMaxEnergyStored() { return call(max); }
                @Override public boolean canExtract() { return false; }
                @Override public boolean canReceive() { return true; }

                private int call(Method m, Object... extra) {
                    try {
                        Object[] args = new Object[1 + extra.length];
                        args[0] = side;
                        System.arraycopy(extra, 0, args, 1, extra.length);
                        Object r = m.invoke(te, args);
                        return r instanceof Integer ? (Integer) r : 0;
                    } catch (Throwable t) {
                        return 0;
                    }
                }
            };
        }
    }
}
