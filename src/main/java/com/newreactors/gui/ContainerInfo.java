package com.newreactors.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/** Container générique sans slot : envoie les valeurs d'un InfoTile au GUI (IntSync, 2 × 16 bits). */
public class ContainerInfo extends Container {

    private final TileEntity tile;
    private final int[] values;
    private final GuiInfo.Kind kind;

    public ContainerInfo(TileEntity tile, GuiInfo.Kind kind) {
        this.tile = tile;
        this.kind = kind;
        this.values = new int[kind.count];
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (!(tile instanceof InfoTile)) return;
        int[] v = ((InfoTile) tile).guiValues(kind);
        for (IContainerListener l : listeners) {
            for (int i = 0; i < Math.min(v.length, values.length); i++) IntSync.send(l, this, i, v[i]);
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        int i = rawId / 2;
        if (i >= 0 && i < values.length) values[i] = IntSync.receive(values[i], rawId, value);
    }

    public int get(int i) { return i >= 0 && i < values.length ? values[i] : 0; }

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
