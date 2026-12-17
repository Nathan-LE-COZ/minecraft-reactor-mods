package com.newreactors.gui;

import com.newreactors.block.MachineTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Conteneur d'une machine : slot 0 entrée, slots 1..3 sorties (non alimentables).
 * Positions issues de GuiLayouts (charte GUI) : les slots inutilisés par la machine sont placés hors écran.
 */
public class ContainerMachine extends Container {

    public static final int PROP_PROGRESS = 0, PROP_ENERGY = 1, PROP_ENERGY_MAX = 2,
            PROP_TANK_IN = 3, PROP_TANK_OUT = 4, PROP_TANK_TAILS = 5,
            PROP_FACE_IN = 6, PROP_FACE_OUT = 7,
            PROP_STATUS = 8, PROP_REMAINING = 9, PROP_FLUID_IN = 10, PROP_FLUID_OUT = 11, PROP_FLUID_TAILS = 12;
    public static final int BTN_FACE_IN = 0, BTN_FACE_OUT = 1;
    /** Vidange : BTN_DUMP + GuiLayouts.SRC_IN / SRC_OUT / SRC_TAILS. */
    public static final int BTN_DUMP = 10;

    private final MachineTile tile;
    private final GuiLayouts.Machine layout;
    private final int progress10000;
    private int progress, energy, energyMax, tankIn, tankOut, tankTails, faceIn = -1, faceOut = -1;
    private int status, remaining = -1, fluidIn = -1, fluidOut = -1, fluidTails = -1;

    public ContainerMachine(InventoryPlayer playerInv, MachineTile tile) {
        this.tile = tile;
        this.layout = GuiLayouts.machine(tile.getMachineType().id);
        this.progress10000 = 10000;
        int[][] s = layout.slots;
        addSlotToContainer(new SlotItemHandler(tile.getItemHandler(), 0, s[0][0], s[0][1]));
        // sorties 1..3 : on n'insère pas à la main
        for (int i = 1; i <= 3; i++) addSlotToContainer(outputSlot(tile, i, s[i][0], s[i][1]));
        int top = GuiLayouts.INV_TOP;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, top + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, top + 58));
        }
    }

    private static SlotItemHandler outputSlot(MachineTile tile, int index, int x, int y) {
        return new SlotItemHandler(tile.getItemHandler(), index, x, y) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }
        };
    }

    public MachineTile getTile() { return tile; }
    public GuiLayouts.Machine getLayout() { return layout; }
    public double getProgressFraction() { return progress / (double) progress10000; }
    public int getEnergy() { return energy; }
    public int getEnergyMax() { return energyMax; }
    public int getTankIn() { return tankIn; }
    public int getTankOut() { return tankOut; }
    public int getTankTails() { return tankTails; }
    public int getFaceIn() { return faceIn; }
    public int getFaceOut() { return faceOut; }
    public int getStatusOrdinal() { return status; }
    /** Ticks restants du cycle, -1 si aucun. */
    public int getRemainingTicks() { return remaining; }
    /** Quantité (mB) d'une source de jauge GuiLayouts.SRC_*. */
    public int getTankAmount(int src) {
        return src == GuiLayouts.SRC_IN ? tankIn : src == GuiLayouts.SRC_OUT ? tankOut : tankTails;
    }
    /** Id Forge du fluide d'une source de jauge, -1 si vide. */
    public int getFluidId(int src) {
        return src == GuiLayouts.SRC_IN ? fluidIn : src == GuiLayouts.SRC_OUT ? fluidOut : fluidTails;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        int p = (int) Math.round(tile.getProgressFraction() * progress10000);
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_PROGRESS, p);
            IntSync.send(l, this, PROP_ENERGY, tile.getEnergyStored()); // MK3 : 250 000 RF
            IntSync.send(l, this, PROP_ENERGY_MAX, tile.getEnergyCapacity());
            IntSync.send(l, this, PROP_TANK_IN, tile.getTankInAmount());
            IntSync.send(l, this, PROP_TANK_OUT, tile.getTankOutAmount());
            IntSync.send(l, this, PROP_TANK_TAILS, tile.getTankTailsAmount());
            IntSync.send(l, this, PROP_FACE_IN, tile.getFaceIn());
            IntSync.send(l, this, PROP_FACE_OUT, tile.getFaceOut());
            IntSync.send(l, this, PROP_STATUS, tile.getStatus().ordinal());
            IntSync.send(l, this, PROP_REMAINING, tile.getRemainingTicks());
            IntSync.send(l, this, PROP_FLUID_IN, tile.getTankFluidId(0));
            IntSync.send(l, this, PROP_FLUID_OUT, tile.getTankFluidId(1));
            IntSync.send(l, this, PROP_FLUID_TAILS, tile.getTankFluidId(2));
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_PROGRESS: progress = IntSync.receive(progress, rawId, value); break;
            case PROP_ENERGY: energy = IntSync.receive(energy, rawId, value); break;
            case PROP_ENERGY_MAX: energyMax = IntSync.receive(energyMax, rawId, value); break;
            case PROP_TANK_IN: tankIn = IntSync.receive(tankIn, rawId, value); break;
            case PROP_TANK_OUT: tankOut = IntSync.receive(tankOut, rawId, value); break;
            case PROP_TANK_TAILS: tankTails = IntSync.receive(tankTails, rawId, value); break;
            case PROP_FACE_IN: faceIn = IntSync.receive(faceIn, rawId, value); break;
            case PROP_FACE_OUT: faceOut = IntSync.receive(faceOut, rawId, value); break;
            case PROP_STATUS: status = IntSync.receive(status, rawId, value); break;
            case PROP_REMAINING: remaining = IntSync.receive(remaining, rawId, value); break;
            case PROP_FLUID_IN: fluidIn = IntSync.receive(fluidIn, rawId, value); break;
            case PROP_FLUID_OUT: fluidOut = IntSync.receive(fluidOut, rawId, value); break;
            case PROP_FLUID_TAILS: fluidTails = IntSync.receive(fluidTails, rawId, value); break;
            default: break;
        }
    }

    @Override
    public boolean enchantItem(EntityPlayer playerIn, int id) {
        if (id == BTN_FACE_IN || id == BTN_FACE_OUT) { tile.handleButton(id); return true; }
        if (id > BTN_DUMP + GuiLayouts.SRC_ENERGY && id <= BTN_DUMP + GuiLayouts.SRC_TAILS) {
            int src = id - BTN_DUMP;
            tile.dumpTank(src == GuiLayouts.SRC_IN ? 0 : src == GuiLayouts.SRC_OUT ? 1 : 2);
            return true;
        }
        return false;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < 4) {
            if (!mergeItemStack(stack, 4, inventorySlots.size(), true)) return null;
        } else if (layout.slots[0][0] == GuiLayouts.HIDDEN || !mergeItemStack(stack, 0, 1, false)) {
            return null; // machine sans slot d'entrée visible (centrifugeuse) : pas de transfert
        }
        if (stack.stackSize == 0) slot.putStack(null); else slot.onSlotChanged();
        return copy;
    }
}
