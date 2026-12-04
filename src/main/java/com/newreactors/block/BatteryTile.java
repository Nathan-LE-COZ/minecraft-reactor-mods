package com.newreactors.block;

import com.newreactors.sim.power.EnergyRoute;
import com.newreactors.sim.power.EnergyRoute.Node;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Batterie du réseau basse tension : se charge depuis la sous-station ou le câble BT, alimente machines et câbles BT.
 * Survie : vide à la pose. Créative : source infinie, ne se charge pas.
 */
public class BatteryTile extends TileEntity implements ITickable {

    public static final int CAPACITY = 1_000_000;
    public static final int RATE = 10_000;
    public static final int CREATIVE_RATE = 100_000;

    private int energy;
    /** Flux du dernier tick complet (RF/t), pour le GUI. */
    private int accIn, accOut, lastIn, lastOut;

    public int getLastIn() { return lastIn; }
    public int getLastOut() { return lastOut; }

    public boolean isCreative() {
        if (getWorld() == null) return false;
        Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof BatteryBlock && ((BatteryBlock) b).isCreative();
    }

    public int getEnergy() { return isCreative() ? CAPACITY : energy; }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        lastIn = accIn;
        lastOut = accOut;
        accIn = 0;
        accOut = 0;
        boolean creative = isCreative();
        int budget = creative ? CREATIVE_RATE : Math.min(RATE, energy);
        for (EnumFacing f : EnumFacing.values()) {
            if (budget <= 0) break;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (!EnergyRoute.canFeed(Node.BATTERY, EnergyNodes.classify(te))) continue;
            if (!te.hasCapability(CapabilityEnergy.ENERGY, f.getOpposite())) continue;
            IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, f.getOpposite());
            if (target == null) continue;
            int sent = target.receiveEnergy(budget, false);
            budget -= sent;
            accOut += sent;
            if (!creative && sent > 0) {
                energy -= sent;
                markDirty();
            }
        }
    }

    private final class Face implements IEnergyStorage {
        private final EnumFacing side;
        Face(EnumFacing side) { this.side = side; }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (isCreative() || maxReceive <= 0) return 0;
            if (side != null && getWorld() != null) {
                Node src = EnergyNodes.classify(getWorld().getTileEntity(getPos().offset(side)));
                if (!EnergyRoute.canFeed(src, Node.BATTERY)) return 0;
            }
            int n = Math.min(Math.min(RATE, maxReceive), CAPACITY - energy);
            if (!simulate && n > 0) {
                energy += n;
                accIn += n;
                markDirty();
            }
            return n;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (isCreative()) {
                int c = Math.min(maxExtract, CREATIVE_RATE);
                if (!simulate) accOut += c;
                return c;
            }
            int n = Math.min(Math.min(RATE, maxExtract), energy);
            if (!simulate && n > 0) {
                energy -= n;
                accOut += n;
                markDirty();
            }
            return n;
        }

        @Override public int getEnergyStored() { return getEnergy(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return !isCreative(); }
    }

    private final Face[] faces = new Face[7];

    {
        for (EnumFacing f : EnumFacing.values()) faces[f.ordinal()] = new Face(f);
        faces[6] = new Face(null);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) return (T) faces[facing == null ? 6 : facing.ordinal()];
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("energy", energy);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        energy = tag.getInteger("energy");
    }
}
