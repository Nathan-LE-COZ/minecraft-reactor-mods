package com.newreactors.gui;

import com.newreactors.block.ReactorTile;
import com.newreactors.core.FuelItem;
import com.newreactors.sim.material.MaterialData;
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
    public static final int PROP_FACE_COOLANT = 6, PROP_FACE_BORON = 7, PROP_FACE_STEAM = 8, PROP_BORON = 9;
    public static final int BTN_SCRAM = 0, BTN_RESET = 1, BTN_RODS_DOWN = 2, BTN_RODS_UP = 3;
    public static final int BTN_FACE_COOLANT = 4, BTN_FACE_BORON = 5, BTN_FACE_STEAM = 6;
    public static final int BTN_RUN = 7, BTN_PRIMARY = 8, BTN_SECONDARY = 9, BTN_PRESSURIZER = 10;
    /** Télémétrie : entiers mis à l'échelle (k_eff ×1000, MWth ×100, °C ×10, bar ×10, pureté ×10000, % ×100, GWj/t ×100, mSv/h ×10). */
    public static final int PROP_FLAGS = 10, PROP_KEFF = 11, PROP_MWTH = 12, PROP_TEMP = 13, PROP_PRESSURE = 14,
            PROP_PURITY = 15, PROP_ENRICH = 16, PROP_BURNUP = 17, PROP_DOSE = 18,
            PROP_COOLANT = 19, PROP_STEAM = 20, PROP_STEAM_CAP = 21;
    /** Nébrium (MK3) : enrichi et appauvri en mB, boost ×100, port Nébrium présent (0/1). */
    public static final int PROP_NEB_ENR = 22, PROP_NEB_DEP = 23, PROP_BOOST = 24, PROP_NEB_PORT = 25;

    private final ReactorTile tile;
    private final int slotsCount;
    // valeurs côté client, lues depuis les propriétés
    private int heat100, rods100, scram, output, valid, alert;
    private int faceCoolant = -1, faceBoron = -1, faceSteam = -1, boronMb;
    private int coolantMb, steamMb, steamCap = 1;
    public int getCoolantMb() { return coolantMb; }
    public int getSteamMb() { return steamMb; }
    public int getSteamCapacity() { return Math.max(1, steamCap); }
    private int nebEnr, nebDep, boost100 = 100, nebPort;
    public int getNebriumEnrichedMb() { return nebEnr; }
    public int getNebriumDepletedMb() { return nebDep; }
    public double getBoost() { return boost100 / 100.0; }
    public boolean hasNebriumPort() { return nebPort != 0; }
    private int flags = -1, keff1000, mwth100, temp10, pressure10, purity10000 = -1, enrich100 = -1, burnup100 = -1, dose10;

    public boolean isRunning() { return (flags & ReactorTile.FLAG_RUNNING) != 0; }
    public boolean isPrimaryPump() { return (flags & ReactorTile.FLAG_PRIMARY) != 0; }
    public boolean isSecondaryPump() { return (flags & ReactorTile.FLAG_SECONDARY) != 0; }
    public boolean isPressurizerOn() { return (flags & ReactorTile.FLAG_PRESSURIZER) != 0; }
    public boolean isContained() { return flags >= 0 && (flags & ReactorTile.FLAG_CONTAINED) != 0; }
    public double getKEff() { return keff1000 / 1000.0; }
    public double getThermalMw() { return mwth100 / 100.0; }
    public double getCoreTemperature() { return temp10 / 10.0; }
    public double getPressure() { return pressure10 / 10.0; }
    /** Données combustible : négatif = aucun assemblage actif. */
    public double getPurityPercent() { return purity10000 < 0 ? -1 : purity10000 / 100.0; }
    public double getEnrichment() { return enrich100 < 0 ? -1 : enrich100 / 100.0; }
    public double getBurnup() { return burnup100 < 0 ? -1 : burnup100 / 100.0; }
    public double getDoseRate() { return dose10 / 10.0; }

    public int getFaceCoolant() { return faceCoolant; }
    public int getFaceBoron() { return faceBoron; }
    public int getFaceSteam() { return faceSteam; }
    public int getBoronMb() { return boronMb; }

    public ContainerReactor(InventoryPlayer playerInv, ReactorTile tile) {
        this.tile = tile;
        this.slotsCount = tile.getFuelHandler().getSlots();
        for (int i = 0; i < slotsCount; i++) {
            addSlotToContainer(new SlotItemHandler(tile.getFuelHandler(), i, GuiLayouts.R_FUEL_X + 18 * i, GuiLayouts.R_FUEL_Y));
        }
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlotToContainer(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, GuiLayouts.R_INV_TOP + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlotToContainer(new Slot(playerInv, c, 8 + c * 18, GuiLayouts.R_INV_TOP + 58));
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
            IntSync.send(l, this, PROP_OUTPUT, tile.getLastOutput()); // MK3 : jusqu'à 250 k RF/t
            IntSync.send(l, this, PROP_VALID, tile.isValid() ? 1 : 0);
            IntSync.send(l, this, PROP_ALERT, tile.getThermal().alert().ordinal());
            IntSync.send(l, this, PROP_FACE_COOLANT, tile.getFaceCoolant());
            IntSync.send(l, this, PROP_FACE_BORON, tile.getFaceBoron());
            IntSync.send(l, this, PROP_FACE_STEAM, tile.getFaceSteam());
            IntSync.send(l, this, PROP_BORON, tile.getBoronMb());
            IntSync.send(l, this, PROP_FLAGS, tile.getControlFlags());
            IntSync.send(l, this, PROP_KEFF, (int) Math.round(tile.getKEff() * 1000));
            IntSync.send(l, this, PROP_MWTH, (int) Math.round(tile.getThermalMw() * 100));
            IntSync.send(l, this, PROP_TEMP, (int) Math.round(tile.getCoreTemperature() * 10));
            IntSync.send(l, this, PROP_PRESSURE, (int) Math.round(tile.getPressure() * 10));
            MaterialData d = tile.getActiveFuelData();
            IntSync.send(l, this, PROP_PURITY, d == null ? -1 : (int) Math.round(d.getPurity() * 10000));
            IntSync.send(l, this, PROP_ENRICH, d == null ? -1 : (int) Math.round(d.getEnrichment() * 100));
            IntSync.send(l, this, PROP_BURNUP, d == null ? -1 : (int) Math.round(d.getBurnup() * 100));
            IntSync.send(l, this, PROP_COOLANT, tile.getCoolantMb());
            IntSync.send(l, this, PROP_STEAM, tile.getSteamMb());
            IntSync.send(l, this, PROP_STEAM_CAP, tile.getSteamCapacity());
            IntSync.send(l, this, PROP_NEB_ENR, tile.getNebriumEnrichedMb());
            IntSync.send(l, this, PROP_NEB_DEP, tile.getNebriumDepletedMb());
            IntSync.send(l, this, PROP_BOOST, (int) Math.round(tile.getLastBoost() * 100));
            IntSync.send(l, this, PROP_NEB_PORT, tile.hasNebriumPort() ? 1 : 0);
            IntSync.send(l, this, PROP_DOSE, (int) Math.min(Integer.MAX_VALUE, Math.round(tile.getDoseRate() * 10)));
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
            case PROP_FACE_COOLANT: faceCoolant = IntSync.receive(faceCoolant, rawId, value); break;
            case PROP_FACE_BORON: faceBoron = IntSync.receive(faceBoron, rawId, value); break;
            case PROP_FACE_STEAM: faceSteam = IntSync.receive(faceSteam, rawId, value); break;
            case PROP_BORON: boronMb = IntSync.receive(boronMb, rawId, value); break;
            case PROP_FLAGS: flags = IntSync.receive(flags, rawId, value); break;
            case PROP_KEFF: keff1000 = IntSync.receive(keff1000, rawId, value); break;
            case PROP_MWTH: mwth100 = IntSync.receive(mwth100, rawId, value); break;
            case PROP_TEMP: temp10 = IntSync.receive(temp10, rawId, value); break;
            case PROP_PRESSURE: pressure10 = IntSync.receive(pressure10, rawId, value); break;
            case PROP_PURITY: purity10000 = IntSync.receive(purity10000, rawId, value); break;
            case PROP_ENRICH: enrich100 = IntSync.receive(enrich100, rawId, value); break;
            case PROP_BURNUP: burnup100 = IntSync.receive(burnup100, rawId, value); break;
            case PROP_DOSE: dose10 = IntSync.receive(dose10, rawId, value); break;
            case PROP_COOLANT: coolantMb = IntSync.receive(coolantMb, rawId, value); break;
            case PROP_STEAM: steamMb = IntSync.receive(steamMb, rawId, value); break;
            case PROP_STEAM_CAP: steamCap = IntSync.receive(steamCap, rawId, value); break;
            case PROP_NEB_ENR: nebEnr = IntSync.receive(nebEnr, rawId, value); break;
            case PROP_NEB_DEP: nebDep = IntSync.receive(nebDep, rawId, value); break;
            case PROP_BOOST: boost100 = IntSync.receive(boost100, rawId, value); break;
            case PROP_NEB_PORT: nebPort = IntSync.receive(nebPort, rawId, value); break;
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
            case BTN_FACE_COOLANT: tile.handleButton(BTN_FACE_COOLANT); return true;
            case BTN_FACE_BORON: tile.handleButton(BTN_FACE_BORON); return true;
            case BTN_FACE_STEAM: tile.handleButton(BTN_FACE_STEAM); return true;
            case BTN_RUN: case BTN_PRIMARY: case BTN_SECONDARY: case BTN_PRESSURIZER:
                tile.handleButton(id); return true;
            default: return false;
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return tile.getWorld() != null && tile.getWorld().getTileEntity(tile.getPos()) == tile
                && player.getDistanceSq(tile.getPos().getX() + 0.5, tile.getPos().getY() + 0.5, tile.getPos().getZ() + 0.5) <= 1024.0; // 32 blocs : GUI ouvert aussi depuis un port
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
