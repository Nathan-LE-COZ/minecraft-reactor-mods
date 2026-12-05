package com.newreactors.block;

import com.newreactors.init.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Vue filtrée des emplacements de combustible du contrôleur, pour les ports combustible.
 * IN : insertion d'assemblages neufs (UO2 / MOX) seulement. OUT : extraction des usés et du corium seulement.
 * GUI : insertion d'assemblages neufs, retrait de tout (à la main).
 */
public class FuelPortHandler implements IItemHandlerModifiable {

    public enum Mode { IN, OUT, GUI }

    /** Fournit les emplacements du contrôleur relié (null = port non relié). */
    public interface Source { ItemStackHandler fuel(); }

    private final Source source;
    private final Mode mode;

    public FuelPortHandler(Source source, Mode mode) {
        this.source = source;
        this.mode = mode;
    }

    public static boolean isFresh(ItemStack s) {
        return s != null && (s.getItem() == ModItems.UO2_FUEL_ASSEMBLY || s.getItem() == ModItems.MOX_FUEL_ASSEMBLY);
    }

    public static boolean isWaste(ItemStack s) {
        return s != null && (s.getItem() == ModItems.SPENT_FUEL_HOT || s.getItem() == ModItems.SPENT_FUEL_COOLED
                || s.getItem() == ModItems.CORIUM);
    }

    @Override
    public int getSlots() {
        ItemStackHandler f = source.fuel();
        return f == null ? 0 : f.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        ItemStackHandler f = source.fuel();
        return f == null || slot >= f.getSlots() ? null : f.getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStackHandler f = source.fuel();
        if (f == null || mode == Mode.OUT || !isFresh(stack) || slot >= f.getSlots()) return stack;
        return f.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStackHandler f = source.fuel();
        if (f == null || mode == Mode.IN || slot >= f.getSlots()) return null;
        if (mode == Mode.OUT && !isWaste(f.getStackInSlot(slot))) return null;
        return f.extractItem(slot, amount, simulate);
    }

    /** Synchro des slots de GUI côté client. */
    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        ItemStackHandler f = source.fuel();
        if (f != null && slot < f.getSlots()) f.setStackInSlot(slot, stack);
    }
}
