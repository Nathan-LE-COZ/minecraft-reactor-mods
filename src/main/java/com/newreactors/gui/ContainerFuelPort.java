package com.newreactors.gui;

import com.newreactors.block.FuelPortHandler;
import com.newreactors.block.ReactorPortTile;
import com.newreactors.block.ReactorTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/**
 * Ports combustible (entrée / sortie) : les 8 emplacements du contrôleur relié (neufs seulement à l'insertion),
 * état du réacteur, inventaire du joueur.
 */
public class ContainerFuelPort extends Container {

    public static final int SLOTS = 8, INV_TOP = 84;
    /** Coin haut gauche de l'objet, 2 rangées de 4. */
    public static int slotX(int i) { return 11 + 18 * (i % 4); }
    public static int slotY(int i) { return 26 + 18 * (i / 4); }

    private static final int PROP_LINKED = 0, PROP_TIER = 1, PROP_RUNNING = 2, PROP_HEAT10 = 3;

    private final ReactorPortTile tile;
    private final boolean output;
    private int linked, tier, running, heat10;

    public ContainerFuelPort(InventoryPlayer playerInv, ReactorPortTile tile) {
        this.tile = tile;
        this.output = tile.getKind() == com.newreactors.block.ReactorPortBlock.Kind.FUEL_OUT;
        for (int i = 0; i < SLOTS; i++) {
            addSlotToContainer(new SlotItemHandler(tile.getGuiHandler(), i, slotX(i), slotY(i)) {
                @Override public boolean isItemValid(ItemStack stack) { return FuelPortHandler.isFresh(stack); }
            });
        }
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++)
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, INV_TOP + r * 18));
        for (int c = 0; c < 9; c++) addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, INV_TOP + 58));
    }

    public boolean isOutput() { return output; }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        ReactorTile r = tile.reactor();
        for (IContainerListener l : listeners) {
            IntSync.send(l, this, PROP_LINKED, r != null ? 1 : 0);
            IntSync.send(l, this, PROP_TIER, r == null ? 0 : r.getTier().ordinal());
            IntSync.send(l, this, PROP_RUNNING, r != null && r.getLastOutput() > 0 ? 1 : 0);
            IntSync.send(l, this, PROP_HEAT10, r == null ? 0 : (int) Math.round(r.getThermal().getHeat() * 10));
        }
    }

    @Override
    public void updateProgressBar(int rawId, int value) {
        switch (rawId / 2) {
            case PROP_LINKED: linked = IntSync.receive(linked, rawId, value); break;
            case PROP_TIER: tier = IntSync.receive(tier, rawId, value); break;
            case PROP_RUNNING: running = IntSync.receive(running, rawId, value); break;
            case PROP_HEAT10: heat10 = IntSync.receive(heat10, rawId, value); break;
            default: break;
        }
    }

    public boolean isLinked() { return linked != 0; }
    public int getTier() { return tier; }
    public boolean isRunning() { return running != 0; }
    public int getHeat10() { return heat10; }

    /** Nombre d'objets dans les emplacements du contrôleur répondant au filtre (0 neufs, 1 usés, 2 corium). */
    public int count(int what) {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack s = inventorySlots.get(i).getStack();
            if (s == null) continue;
            boolean corium = s.getItem() == com.newreactors.init.ModItems.CORIUM;
            boolean ok = what == 0 ? FuelPortHandler.isFresh(s) : what == 2 ? corium : FuelPortHandler.isWaste(s) && !corium;
            if (ok) n += s.stackSize;
        }
        return n;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile && tile.reactor() != null
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();
        if (index < SLOTS) {
            ItemStack moving = copy.copy();
            if (!mergeItemStack(moving, SLOTS, inventorySlots.size(), true)) return null;
            slot.decrStackSize(copy.stackSize - moving.stackSize);
            return copy;
        }
        if (!FuelPortHandler.isFresh(stack) || !mergeItemStack(stack, 0, SLOTS, false)) return null;
        if (stack.stackSize == 0) slot.putStack(null); else slot.onSlotChanged();
        return copy;
    }
}
