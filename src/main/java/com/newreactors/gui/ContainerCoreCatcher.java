package com.newreactors.gui;

import com.newreactors.block.CoreCatcherTile;
import com.newreactors.block.ReactorTile;
import com.newreactors.sim.reactor.ReactorAuxRules;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Core catcher : 4 slots de corium (retrait seul, sous 30 % de chaleur), télémétrie du cœur au-dessus. */
public class ContainerCoreCatcher extends Container {

    public static final int INV_TOP = 84;
    /** Slots 2×2 (coin haut gauche de l'objet). */
    public static final int[][] SLOTS = {{13, 29}, {31, 29}, {13, 47}, {31, 47}};
    private static final int PROP_HEAT10 = 0, PROP_TEMP = 1, PROP_CONTAINED = 2, PROP_EXTRACT = 3, PROP_LINKED = 4;

    private final CoreCatcherTile tile;
    private int heat10, temp, contained, extract, linked;

    public ContainerCoreCatcher(InventoryPlayer playerInv, CoreCatcherTile tile) {
        this.tile = tile;
        for (int i = 0; i < ReactorAuxRules.CATCHER_SLOTS; i++) {
            addSlotToContainer(new SlotItemHandler(tile.getGuardedHandler(), i, SLOTS[i][0], SLOTS[i][1]) {
                @Override public boolean isItemValid(ItemStack stack) { return false; }
                @Override public boolean canTakeStack(EntityPlayer p) {
                    return p.worldObj.isRemote ? extract != 0 : ContainerCoreCatcher.this.tile.canExtract();
                }
            });
        }
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, INV_TOP + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, INV_TOP + 58));
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        ReactorTile r = tile.reactor();
        double heat = tile.reactorHeat();
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_HEAT10, (int) Math.round(heat * 10));
            IntSync.send(l, this, PROP_TEMP, r == null ? 0 : (int) Math.round(r.getCoreTemperature()));
            IntSync.send(l, this, PROP_CONTAINED, r != null && r.isContained() ? 1 : 0);
            IntSync.send(l, this, PROP_EXTRACT, tile.canExtract() ? 1 : 0);
            IntSync.send(l, this, PROP_LINKED, r != null ? 1 : 0);
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_HEAT10: heat10 = IntSync.receive(heat10, rawId, value); break;
            case PROP_TEMP: temp = IntSync.receive(temp, rawId, value); break;
            case PROP_CONTAINED: contained = IntSync.receive(contained, rawId, value); break;
            case PROP_EXTRACT: extract = IntSync.receive(extract, rawId, value); break;
            case PROP_LINKED: linked = IntSync.receive(linked, rawId, value); break;
            default: break;
        }
    }

    public int getHeat10() { return heat10; }
    public int getTemp() { return temp; }
    public boolean isContained() { return contained != 0; }
    public boolean canExtract() { return extract != 0; }
    public boolean isLinked() { return linked != 0; }

    public int coriumCount() {
        int n = 0;
        for (int i = 0; i < ReactorAuxRules.CATCHER_SLOTS; i++) {
            ItemStack s = inventorySlots.get(i).getStack();
            if (s != null) n += s.stackSize;
        }
        return n;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index >= ReactorAuxRules.CATCHER_SLOTS) return null;   // rien ne s'insère dans le core catcher
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack() || !slot.canTakeStack(player)) return null;
        ItemStack copy = slot.getStack().copy();
        ItemStack moving = copy.copy();
        if (!mergeItemStack(moving, ReactorAuxRules.CATCHER_SLOTS, inventorySlots.size(), true)) return null;
        slot.decrStackSize(copy.stackSize - moving.stackSize);   // retrait via le handler gardé
        return copy;
    }
}
