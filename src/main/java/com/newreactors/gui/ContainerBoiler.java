package com.newreactors.gui;

import com.newreactors.block.BoilerTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Chaudière de démarrage : 1 slot combustible, valeurs eau / vapeur / chauffe synchronisées (IntSync). */
public class ContainerBoiler extends Container {

    public static final int INV_TOP = 84;
    public static final int FUEL_X = 22, FUEL_Y = 49;
    public static final int WATER = 0, WATER_CAP = 1, STEAM = 2, STEAM_CAP = 3, BURN = 4, BURN_MAX = 5, LAST = 6;

    private final BoilerTile tile;
    private final int[] values = new int[7];

    public ContainerBoiler(InventoryPlayer playerInv, BoilerTile tile) {
        this.tile = tile;
        addSlotToContainer(new SlotItemHandler(tile.getFuel(), 0, FUEL_X, FUEL_Y) {
            @Override public boolean isItemValid(ItemStack stack) { return BoilerTile.isFuel(stack); }
        });
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, INV_TOP + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, INV_TOP + 58));
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int[] v = tile.guiValues();
        for (IContainerListener l : listeners)
            for (int i = 0; i < values.length; i++) IntSync.send(l, this, i, v[i]);
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        int i = rawId / 2;
        if (i >= 0 && i < values.length) values[i] = IntSync.receive(values[i], rawId, value);
    }

    public int get(int i) { return values[i]; }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    /** Maj-clic : combustible de l'inventaire → foyer ; foyer → inventaire. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!mergeItemStack(stack, 1, inventorySlots.size(), true)) return null;
        } else {
            if (!BoilerTile.isFuel(stack) || !mergeItemStack(stack, 0, 1, false)) return null;
        }
        if (stack.stackSize <= 0) slot.putStack(null);
        else slot.onSlotChanged();
        return copy;
    }
}
