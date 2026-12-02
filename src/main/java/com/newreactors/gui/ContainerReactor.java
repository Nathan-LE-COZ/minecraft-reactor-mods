package com.newreactors.gui;

import com.newreactors.block.ReactorTile;
import com.newreactors.core.FuelItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Conteneur du contrôleur MK1. Synchronisation via propriétés entières (heat×100, rods×100, ...).
 * Boutons : Container.enchantItem(id) côté serveur — 0 SCRAM, 1 réarmer, 2 barres −10 %, 3 barres +10 %.
 */
public class ContainerReactor extends Container {

    public static final int PROP_HEAT = 0, PROP_RODS = 1, PROP_SCRAM = 2, PROP_OUTPUT = 3, PROP_VALID = 4, PROP_ALERT = 5;
    public static final int BTN_SCRAM = 0, BTN_RESET = 1, BTN_RODS_DOWN = 2, BTN_RODS_UP = 3;

    private final ReactorTile tile;
    private final int slotsCount;
    // valeurs côté client, lues depuis les propriétés
    private int heat100, rods100, scram, output, valid, alert;

    public ContainerReactor(InventoryPlayer playerInv, ReactorTile tile) {
        this.tile = tile;
        this.slotsCount = tile.getFuelHandler().getSlots();
        for (int i = 0; i < slotsCount; i++) {
            addSlotToContainer(new SlotItemHandler(tile.getFuelHandler(), i, 16 + 18 * i, 24));
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 104 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, 162));
        }
    }

    public ReactorTile getTile() { return tile; }
    public int getHeatPercent100() { return heat100; }
    public int getRodsPercent100() { return rods100; }
    public boolean isScrammed() { return scram != 0; }
    public int getOutput() { return output; }
    public boolean isValid() { return valid != 0; }
    public int getAlertOrdinal() { return alert; }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_HEAT, (int) Math.round(tile.getThermal().getHeat() * 100));
            IntSync.send(l, this, PROP_RODS, (int) Math.round(tile.getThermal().getRodInsertion() * 100));
            IntSync.send(l, this, PROP_SCRAM, tile.getThermal().isScrammed() ? 1 : 0);
            IntSync.send(l, this, PROP_OUTPUT, tile.getLastOutput()); // MK3 : jusqu'à 10 M RF/t
            IntSync.send(l, this, PROP_VALID, tile.isValid() ? 1 : 0);
            IntSync.send(l, this, PROP_ALERT, tile.getThermal().alert().ordinal());
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_HEAT: heat100 = IntSync.receive(heat100, rawId, value); break;
            case PROP_RODS: rods100 = IntSync.receive(rods100, rawId, value); break;
            case PROP_SCRAM: scram = IntSync.receive(scram, rawId, value); break;
            case PROP_OUTPUT: output = IntSync.receive(output, rawId, value); break;
            case PROP_VALID: valid = IntSync.receive(valid, rawId, value); break;
            case PROP_ALERT: alert = IntSync.receive(alert, rawId, value); break;
            default: break;
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer playerIn, int id) {
        switch (id) {
            case BTN_SCRAM: tile.handleButton(BTN_SCRAM); return true;
            case BTN_RESET: tile.handleButton(BTN_RESET); return true;
            case BTN_RODS_DOWN: tile.handleButton(BTN_RODS_DOWN); return true;
            case BTN_RODS_UP: tile.handleButton(BTN_RODS_UP); return true;
            default: return false;
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        ItemStack result = null;
        Slot slot = inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index < slotsCount) {
                if (!mergeItemStack(stack, slotsCount, inventorySlots.size(), true)) return null;
            } else if (stack.getItem() instanceof FuelItem) {
                if (!mergeItemStack(stack, 0, slotsCount, false)) return null;
            } else {
                return null;
            }
            if (stack.stackSize == 0) slot.putStack(null); else slot.onSlotChanged();
        }
        return result;
    }
}
