package com.newreactors.block;

import com.newreactors.init.ModItems;
import com.newreactors.init.ModReactors;
import com.newreactors.core.FuelItem;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.material.MaterialData;
import com.newreactors.sim.reactor.ReactorPhysics;
import com.newreactors.sim.reactor.StructureRules;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Contrôleur MK1 : valide le gabarit (casing autour d'un intérieur d'air), consomme les assemblages
 * de l'inventaire (slot 0 = assemblage actif) et fournit la sortie RF/t en direct.
 */
public class ReactorTile extends TileEntity implements ITickable {

    private static final int VALIDATE_EVERY_TICKS = 20;
    private static final int SLOTS = 8;

    private final ItemStackHandler fuel = new ItemStackHandler(SLOTS) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack == null || !(stack.getItem() instanceof FuelItem)) {
                return stack; // seuls les assemblages sont acceptés
            }
            return super.insertItem(slot, stack, simulate);
        }
    };
    private final ProducerEnergy output = new ProducerEnergy();
    private boolean valid;
    private int interiorVolume;
    private int cooldown;

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;

        if (--cooldown <= 0) {
            cooldown = VALIDATE_EVERY_TICKS;
            valid = validateStructure(w);
        }
        if (!valid) {
            output.setRate(0);
            return;
        }

        ItemStack active = fuel.getStackInSlot(0);
        if (active == null || !(active.getItem() instanceof FuelItem)) {
            output.setRate(0);
            return;
        }

        MaterialData d = MaterialNBT.get(active);
        if (d.isDepleted()) {
            // assemblage épuisé : sortie chaude vers la piscine
            ItemStack spent = new ItemStack(ModItems.SPENT_FUEL_HOT);
            MaterialNBT.set(spent, d);
            fuel.setStackInSlot(0, spent);
            output.setRate(0);
            markDirty();
            return;
        }

        double quality = ReactorPhysics.quality(d);
        double wear = d.getBurnup() / MaterialData.MAX_BURNUP;
        output.setRate(ReactorPhysics.outputRf(interiorVolume, quality, wear));

        double burnPerTick = MaterialData.MAX_BURNUP / ReactorPhysics.durationTicks(d.getPurity());
        MaterialNBT.set(active, d.irradiate(burnPerTick));
        markDirty();
    }

    // ---- Validation du gabarit -------------------------------------------

    /**
     * Parcourt l'air connecté au contrôleur : tout bord doit être du casing, et l'intérieur doit rester
     * dans les limites. Le contrôleur doit lui-même être sur la coque.
     */
    private boolean validateStructure(World w) {
        BlockPos c = getPos();
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos n = c.offset(f);
            if (!w.isAirBlock(n) && !isCasing(w, n)) {
                return false;
            }
        }

        Set<BlockPos> interior = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos n = c.offset(f);
            if (w.isAirBlock(n)) queue.add(n);
        }
        if (queue.isEmpty()) return false;

        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;

        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            if (!interior.add(p)) continue;
            if (!StructureRules.isValidVolume(interior.size())) return false;

            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());
            if (!StructureRules.isWithinLimits(maxX - minX + 1, maxY - minY + 1, maxZ - minZ + 1)) return false;

            for (EnumFacing f : EnumFacing.values()) {
                BlockPos n = p.offset(f);
                if (w.isAirBlock(n)) {
                    if (!interior.contains(n)) queue.add(n);
                } else if (!n.equals(c) && !isCasing(w, n)) {
                    return false; // trou dans la coque
                }
            }
        }

        interiorVolume = interior.size();
        return StructureRules.isValidVolume(interiorVolume);
    }

    private static boolean isCasing(World w, BlockPos p) {
        IBlockState s = w.getBlockState(p);
        return s.getBlock() == ModReactors.CASING;
    }

    public boolean isValid() { return valid; }
    public int getInteriorVolume() { return interiorVolume; }

    // ---- Capabilities -----------------------------------------------------

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY
                || capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) return (T) output;
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) fuel;
        return super.getCapability(capability, facing);
    }

    // ---- Persistance (les assemblages sont dans l'inventaire) --------------

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("fuel", fuel.serializeNBT());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        fuel.deserializeNBT(tag.getCompoundTag("fuel"));
    }
}
