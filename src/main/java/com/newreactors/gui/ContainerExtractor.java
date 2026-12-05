package com.newreactors.gui;

import com.newreactors.block.ItemExtractorTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Extracteur : 9 emplacements fantômes de filtre (copie de l'objet tenu, clic main vide = vider), mode liste. */
public class ContainerExtractor extends Container {

    public static final int INV_TOP = 92, BTN_MODE = 0;
    public static int slotX(int i) { return 12 + 18 * (i % 3); }
    public static int slotY(int i) { return 24 + 18 * (i / 3); }
    private static final int PROP_WHITE = 0, PROP_MOVED = 1, PROP_FACE = 2;

    private final ItemExtractorTile tile;
    private int white, moved, face;

    public ContainerExtractor(InventoryPlayer playerInv, ItemExtractorTile tile) {
        this.tile = tile;
        for (int i = 0; i < ItemExtractorTile.FILTER_SLOTS; i++) {
            addSlotToContainer(new SlotItemHandler(tile.getFilter(), i, slotX(i), slotY(i)) {
                @Override public boolean isItemValid(ItemStack stack) { return false; }
                @Override public boolean canTakeStack(EntityPlayer p) { return false; }
            });
        }
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, INV_TOP + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, INV_TOP + 58));
    }

    /** Emplacement fantôme : copie (×1) de l'objet tenu, ou vidé si la main est vide. */
    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType type, EntityPlayer player) {
        if (slotId >= 0 && slotId < ItemExtractorTile.FILTER_SLOTS) {
            ItemStack held = player.inventory.getItemStack();
            ItemStack ghost = null;
            if (held != null) { ghost = held.copy(); ghost.stackSize = 1; }
            tile.getFilter().setStackInSlot(slotId, ghost);
            return null;
        }
        return super.slotClick(slotId, dragType, type, player);
    }

    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slot) { return slot.slotNumber >= ItemExtractorTile.FILTER_SLOTS; }

    @Override
    public boolean enchantItem(EntityPlayer player, int id) {
        if (id == BTN_MODE) { tile.toggleWhitelist(); return true; }
        return false;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_WHITE, tile.isWhitelist() ? 1 : 0);
            IntSync.send(l, this, PROP_MOVED, tile.getLastMoved());
            IntSync.send(l, this, PROP_FACE, tile.front().getIndex());
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_WHITE: white = IntSync.receive(white, rawId, value); break;
            case PROP_MOVED: moved = IntSync.receive(moved, rawId, value); break;
            case PROP_FACE: face = IntSync.receive(face, rawId, value); break;
            default: break;
        }
    }

    public boolean isWhitelist() { return white != 0; }
    public int getMoved() { return moved; }
    public int getFace() { return face; }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    /** Shift-clic depuis l'inventaire : ajoute l'objet au premier emplacement de filtre libre. */
    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        if (index < ItemExtractorTile.FILTER_SLOTS) return null;
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack ghost = slot.getStack().copy();
        ghost.stackSize = 1;
        for (int i = 0; i < ItemExtractorTile.FILTER_SLOTS; i++) {
            ItemStack f = tile.getFilter().getStackInSlot(i);
            if (f != null && ItemStack.areItemsEqual(f, ghost)) return null;
        }
        for (int i = 0; i < ItemExtractorTile.FILTER_SLOTS; i++) {
            if (tile.getFilter().getStackInSlot(i) == null) { tile.getFilter().setStackInSlot(i, ghost); break; }
        }
        return null;
    }
}
