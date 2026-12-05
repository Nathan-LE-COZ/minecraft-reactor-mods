package com.newreactors.block;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Extracteur : toutes les {@link #PERIOD} ticks, tire jusqu'à {@link #BATCH} objets d'un emplacement de l'inventaire
 * avant qui passent le filtre (9 fantômes, liste blanche ou noire ; objet + métadonnée, NBT ignoré) et les pousse
 * par l'arrière. Filtre vide en liste noire = tout passe.
 */
public class ItemExtractorTile extends TileEntity implements ITickable {

    public static final int PERIOD = 10, BATCH = 8, FILTER_SLOTS = 9;

    private final ItemStackHandler filter = new ItemStackHandler(FILTER_SLOTS) {
        @Override protected void onContentsChanged(int slot) { markDirty(); }
    };
    private boolean whitelist;
    private int lastMoved;

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public ItemStackHandler getFilter() { return filter; }
    public boolean isWhitelist() { return whitelist; }
    public void toggleWhitelist() { whitelist = !whitelist; markDirty(); }
    /** Objets déplacés au dernier passage. */
    public int getLastMoved() { return lastMoved; }

    public EnumFacing front() {
        IBlockState s = getWorld().getBlockState(getPos());
        return s.getBlock() instanceof ItemExtractorBlock ? s.getValue(ItemExtractorBlock.FACING) : EnumFacing.NORTH;
    }

    public boolean passes(ItemStack s) {
        if (s == null) return false;
        boolean listed = false;
        for (int i = 0; i < FILTER_SLOTS; i++) {
            ItemStack f = filter.getStackInSlot(i);
            if (f != null && f.getItem() == s.getItem() && (!f.getHasSubtypes() || f.getMetadata() == s.getMetadata())) {
                listed = true;
                break;
            }
        }
        return whitelist == listed;
    }

    private IItemHandler handler(EnumFacing dir) {
        TileEntity te = getWorld().getTileEntity(getPos().offset(dir));
        if (te == null || te instanceof ItemExtractorTile) return null;
        EnumFacing side = dir.getOpposite();
        return te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side)
                ? te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, side) : null;
    }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote || w.getTotalWorldTime() % PERIOD != 0) return;
        if (w.isBlockPowered(getPos())) { lastMoved = 0; return; }   // signal redstone = pause
        EnumFacing front = front();
        IItemHandler src = handler(front), dst = handler(front.getOpposite());
        int moved = 0;
        if (src != null && dst != null) {
            for (int i = 0; i < src.getSlots() && moved == 0; i++) {
                ItemStack peek = src.extractItem(i, BATCH, true);
                if (peek == null || !passes(peek)) continue;
                ItemStack rest = ItemHandlerHelper.insertItem(dst, peek, true);
                int n = peek.stackSize - (rest == null ? 0 : rest.stackSize);
                if (n <= 0) continue;
                ItemStack taken = src.extractItem(i, n, false);
                if (taken == null) continue;
                ItemStack back = ItemHandlerHelper.insertItem(dst, taken, false);
                moved = taken.stackSize - (back == null ? 0 : back.stackSize);
                if (back != null) ItemHandlerHelper.insertItem(src, back, false);   // rendu si la cible a changé d'avis
            }
        }
        lastMoved = moved;
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("filter", filter.serializeNBT());
        tag.setBoolean("whitelist", whitelist);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        filter.deserializeNBT(tag.getCompoundTag("filter"));
        whitelist = tag.getBoolean("whitelist");
    }
}
