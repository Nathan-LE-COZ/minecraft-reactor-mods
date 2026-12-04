package com.newreactors.gui;

import com.newreactors.block.BatteryTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.item.ItemStack;

/** Batterie : pas de slot, synchro de la charge et des flux (RF/t) vers le GUI. */
public class ContainerBattery extends Container {

    private static final int PROP_ENERGY = 0, PROP_IN = 1, PROP_OUT = 2, PROP_CREATIVE = 3;

    private final BatteryTile tile;
    private int energy, in, out, creative;

    public ContainerBattery(BatteryTile tile) {
        this.tile = tile;
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_ENERGY, tile.getEnergy());
            IntSync.send(l, this, PROP_IN, tile.getLastIn());
            IntSync.send(l, this, PROP_OUT, tile.getLastOut());
            IntSync.send(l, this, PROP_CREATIVE, tile.isCreative() ? 1 : 0);
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_ENERGY: energy = IntSync.receive(energy, rawId, value); break;
            case PROP_IN: in = IntSync.receive(in, rawId, value); break;
            case PROP_OUT: out = IntSync.receive(out, rawId, value); break;
            case PROP_CREATIVE: creative = IntSync.receive(creative, rawId, value); break;
            default: break;
        }
    }

    public int getEnergy() { return energy; }
    public int getIn() { return in; }
    public int getOut() { return out; }
    public boolean isCreative() { return creative != 0; }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        return null;
    }
}
