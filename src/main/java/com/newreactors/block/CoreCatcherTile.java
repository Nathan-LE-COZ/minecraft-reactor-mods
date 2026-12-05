package com.newreactors.block;

import com.newreactors.init.ModItems;
import com.newreactors.sim.reactor.ReactorAuxRules;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Core catcher MK3 (sous le contrôleur) : reçoit le corium d'une fusion contenue.
 * Rien ne s'y insère ; le corium ne se retire (main, trémie) qu'une fois le cœur sous 30 % de chaleur.
 */
public class CoreCatcherTile extends TileEntity {

    private final ItemStackHandler stored = new ItemStackHandler(ReactorAuxRules.CATCHER_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) { markDirty(); }
    };

    /** Vue externe (GUI, trémie) : insertion refusée, extraction seulement à froid. */
    private final IItemHandlerModifiable guarded = new IItemHandlerModifiable() {
        /** Utilisé par les slots de GUI (synchro client). */
        @Override public void setStackInSlot(int slot, ItemStack stack) { stored.setStackInSlot(slot, stack); }
        @Override public int getSlots() { return stored.getSlots(); }
        @Override public ItemStack getStackInSlot(int slot) { return stored.getStackInSlot(slot); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return canExtract() ? stored.extractItem(slot, amount, simulate) : null;
        }
    };

    public IItemHandler getGuardedHandler() { return guarded; }

    /** Contrôleur au-dessus, null s'il n'y en a pas. */
    public ReactorTile reactor() {
        if (getWorld() == null) return null;
        TileEntity te = getWorld().getTileEntity(getPos().up());
        return te instanceof ReactorTile ? (ReactorTile) te : null;
    }

    public double reactorHeat() {
        ReactorTile r = reactor();
        return r == null ? 0.0 : r.getThermal().getHeat();
    }

    public boolean canExtract() { return ReactorAuxRules.canExtractCorium(reactorHeat()); }

    /** Fusion contenue : le combustible fondu tombe ici. */
    public void receiveCorium(int count) {
        ItemStack rest = new ItemStack(ModItems.CORIUM, count);
        for (int i = 0; i < stored.getSlots() && rest != null; i++) rest = stored.insertItem(i, rest, false);
    }

    public int coriumCount() {
        int n = 0;
        for (int i = 0; i < stored.getSlots(); i++) {
            ItemStack s = stored.getStackInSlot(i);
            if (s != null) n += s.stackSize;
        }
        return n;
    }

    public boolean isEmpty() { return coriumCount() == 0; }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) guarded;
        return super.getCapability(capability, facing);
    }

    /** Casse du bloc : le corium est lâché quoi qu'il arrive. */
    public void dropContents() {
        for (int i = 0; i < stored.getSlots(); i++) {
            ItemStack s = stored.getStackInSlot(i);
            if (s != null) net.minecraft.inventory.InventoryHelper.spawnItemStack(getWorld(),
                    getPos().getX() + 0.5, getPos().getY() + 0.5, getPos().getZ() + 0.5, s);
            stored.setStackInSlot(i, null);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("corium", stored.serializeNBT());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("corium")) stored.deserializeNBT(tag.getCompoundTag("corium"));
    }
}
