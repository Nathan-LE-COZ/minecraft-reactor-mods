package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.chem.ChemEngine;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.MixRecipe;
import net.minecraftforge.fluids.FluidRegistry;
import com.newreactors.sim.chem.Tier;
import com.newreactors.sim.material.MaterialData;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Logique d'une machine de conversion. Entrées/sorties via capabilities items/fluides (pipes, hoppers),
 * énergie via capability Forge (FE = RF).
 * Slots items : 0 = entrée, 1 = sortie.
 */
public class MachineTile extends TileEntity implements ITickable {

    private static final int TANK_CAPACITY = 10000;
    private static final int ENERGY_CAPACITY_TICKS = 200; // buffer = 200 ticks de consommation

    /** Slot 0 = entrée ; slots 1..3 = sorties (PUREX utilise les trois). */
    private final ItemStackHandler items = new ItemStackHandler(4);
    private final FluidTank tankIn = new FluidTank(TANK_CAPACITY);
    private final FluidTank tankOut = new FluidTank(TANK_CAPACITY);
    private final FluidTank tankTails = new FluidTank(TANK_CAPACITY);
    /** Capacité initiale au maximum (MK3) ; ajustée au palier réel au premier tick. */
    private final MachineEnergy energy = new MachineEnergy(Tier.MK3.rfPerTick * ENERGY_CAPACITY_TICKS, Tier.MK3.rfPerTick * 2);
    private boolean energyConfigured;
    private double progress;

    // ---- Accès pour la GUI et les tests ------------------------------------

    public ItemStackHandler getItemHandler() { return items; }
    public double getProgressFraction() {
        MachineBlock mb = block();
        return mb == null ? 0 : Math.min(1.0, progress / mb.getMachineType().baseTicks);
    }
    public MachineType getMachineType() {
        MachineBlock mb = block();
        return mb == null ? MachineType.CRUSHER : mb.getMachineType();
    }
    public int getEnergyStored() { return energy.getEnergyStored(); }
    public int getEnergyCapacity() { return energy.getMaxEnergyStored(); }
    public int getTankInAmount() { return tankIn.getFluidAmount(); }
    public int getTankOutAmount() { return tankOut.getFluidAmount(); }
    public int getTankTailsAmount() { return tankTails.getFluidAmount(); }

    // ---- Accès au bloc ----------------------------------------------------

    private MachineBlock block() {
        if (getWorld() == null) return null;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof MachineBlock ? (MachineBlock) b : null;
    }

    // ---- Tick -------------------------------------------------------------

    @Override
    public void update() {
        if (getWorld() == null || getWorld().isRemote) return;
        MachineBlock mb = block();
        if (mb == null) return;
        MachineType type = mb.getMachineType();
        Tier tier = mb.getTier();

        if (!energyConfigured) {
            energy.configure(tier.rfPerTick * ENERGY_CAPACITY_TICKS, tier.rfPerTick * 2);
            energyConfigured = true;
        }
        if (!canRun(type, tier)) {
            progress = 0;
            return;
        }
        if (!energy.consume(tier.rfPerTick)) {
            return; // en attente d'énergie
        }
        progress += tier.speed;
        if (progress >= type.baseTicks) {
            progress = 0;
            finish(type, tier);
        }
        markDirty();
    }

    private boolean canRun(MachineType type, Tier tier) {
        switch (type) {
            case CRUSHER: {
                ItemStack in = items.getStackInSlot(0);
                return isStack(in, ModItems.RAW_URANINITE)
                        && canInsertOut(new ItemStack(ModItems.CRUSHED_URANINITE, ChemEngine.outputCount(2, tier)));
            }
            case LEACHER: {
                ItemStack in = items.getStackInSlot(0);
                return isStack(in, ModItems.CRUSHED_URANINITE)
                        && hasFluid(tankIn, ModFluids.SULFURIC_ACID, ChemEngine.ACID_PER_CRUSHED_MB)
                        && canInsertOut(new ItemStack(ModItems.YELLOWCAKE, ChemEngine.outputCount(1, tier)));
            }
            case CONVERTER: {
                ItemStack in = items.getStackInSlot(0);
                return isStack(in, ModItems.YELLOWCAKE)
                        && hasFluid(tankIn, ModFluids.HYDROFLUORIC_ACID, ChemEngine.HF_PER_YELLOWCAKE_MB)
                        && tankOut.fillInternal(new FluidStack(ModFluids.UF6_NATURAL, ChemEngine.outputCount(ChemEngine.UF6_PER_YELLOWCAKE_MB, tier)), false) > 0;
            }
            case DISTILLER:
            case MIXER:
                return currentMix(type, tier) != null;
            case COOLING_POOL:
                return isStack(items.getStackInSlot(0), ModItems.SPENT_FUEL_HOT)
                        && canInsertSlot(1, new ItemStack(ModItems.SPENT_FUEL_COOLED));
            case PUREX: {
                int[] r = ChemEngine.purexSplit(tier);
                return isStack(items.getStackInSlot(0), ModItems.SPENT_FUEL_COOLED)
                        && hasFluid(tankIn, ModFluids.TBP_SOLVENT, ChemEngine.TBP_PER_PUREX_MB)
                        && canInsertSlot(1, new ItemStack(ModItems.REPROCESSED_URANIUM_INGOT, r[0]))
                        && canInsertSlot(2, new ItemStack(ModItems.PLUTONIUM239_INGOT, r[1]))
                        && canInsertSlot(3, new ItemStack(ModItems.VITRIFIED_WASTE, r[2]));
            }
            case SINTER:
                if (hasFluid(tankIn, ModFluids.UF6_ENRICHED, ChemEngine.UF6_PER_SINTER_BATCH_MB)) {
                    return canInsertSlot(1, new ItemStack(ModItems.UO2_PELLET, ChemEngine.outputCount(ChemEngine.PELLETS_PER_SINTER_BATCH, tier)));
                }
                return hasFluid(tankIn, ModFluids.UF6_DEPLETED, ChemEngine.UF6_PER_SINTER_BATCH_MB)
                        && isStack(items.getStackInSlot(0), ModItems.PLUTONIUM239_INGOT)
                        && canInsertSlot(1, new ItemStack(ModItems.MOX_PELLET, ChemEngine.outputCount(ChemEngine.PELLETS_PER_SINTER_BATCH, tier)));
            case CENTRIFUGE:
                return hasFluid(tankIn, ModFluids.UF6_NATURAL, ChemEngine.CENTRIFUGE_BATCH_MB)
                        && hasSpace(tankOut, centrifugeProductMb(tier))
                        && hasSpace(tankTails, centrifugeTailsMb(tier));
            default:
                return false;
        }
    }

    private void finish(MachineType type, Tier tier) {
        switch (type) {
            case CRUSHER: {
                MaterialData d = ChemEngine.applyTier(MaterialNBT.get(items.extractItem(0, 1, false)), tier);
                ItemStack out = new ItemStack(ModItems.CRUSHED_URANINITE, ChemEngine.outputCount(2, tier));
                MaterialNBT.set(out, d);
                items.insertItem(1, out, false);
                break;
            }
            case LEACHER: {
                MaterialData d = ChemEngine.applyTier(MaterialNBT.get(items.extractItem(0, 1, false)), tier);
                tankIn.drainInternal(ChemEngine.ACID_PER_CRUSHED_MB, true);
                ItemStack out = new ItemStack(ModItems.YELLOWCAKE, ChemEngine.outputCount(1, tier));
                MaterialNBT.set(out, d);
                items.insertItem(1, out, false);
                break;
            }
            case CONVERTER: {
                MaterialData d = ChemEngine.applyTier(MaterialNBT.get(items.extractItem(0, 1, false)), tier);
                tankIn.drainInternal(ChemEngine.HF_PER_YELLOWCAKE_MB, true);
                tankOut.fillInternal(fluid(ModFluids.UF6_NATURAL, ChemEngine.outputCount(ChemEngine.UF6_PER_YELLOWCAKE_MB, tier), d), true);
                break;
            }
            case DISTILLER:
            case MIXER: {
                MixRecipe r = currentMix(type, tier);
                if (r == null) break;
                tankIn.drainInternal(r.mbA, true);
                if (r.fluidB != null) tankTails.drainInternal(r.mbB, true);
                if (r.itemIn != null) items.extractItem(0, 1, false);
                tankOut.fillInternal(new FluidStack(FluidRegistry.getFluid(r.fluidOut), mixOutput(r, tier)), true);
                break;
            }
            case COOLING_POOL: {
                MaterialData d = MaterialNBT.get(items.extractItem(0, 1, false));
                ItemStack cooled = new ItemStack(ModItems.SPENT_FUEL_COOLED);
                MaterialNBT.set(cooled, d);
                items.insertItem(1, cooled, false);
                break;
            }
            case PUREX: {
                MaterialData d = MaterialNBT.get(items.extractItem(0, 1, false));
                tankIn.drainInternal(ChemEngine.TBP_PER_PUREX_MB, true);
                int[] r = ChemEngine.purexSplit(tier);
                items.insertItem(1, new ItemStack(ModItems.REPROCESSED_URANIUM_INGOT, r[0]), false);
                ItemStack pu = new ItemStack(ModItems.PLUTONIUM239_INGOT, r[1]);
                MaterialNBT.set(pu, d);
                items.insertItem(2, pu, false);
                items.insertItem(3, new ItemStack(ModItems.VITRIFIED_WASTE, r[2]), false);
                break;
            }
            case SINTER: {
                MaterialData feed = MaterialNBT.read(tankIn.getFluid() == null ? null : tankIn.getFluid().tag);
                boolean mox = tankIn.getFluid() != null && tankIn.getFluid().getFluid() == ModFluids.UF6_DEPLETED;
                tankIn.drainInternal(ChemEngine.UF6_PER_SINTER_BATCH_MB, true);
                if (mox) {
                    // MOX : uranium appauvri + plutonium-239 (1 lingot consommé)
                    items.extractItem(0, 1, false);
                }
                ItemStack pellets = new ItemStack(mox ? ModItems.MOX_PELLET : ModItems.UO2_PELLET,
                        ChemEngine.outputCount(ChemEngine.PELLETS_PER_SINTER_BATCH, tier));
                MaterialNBT.set(pellets, ChemEngine.pelletProduct(feed, tier));
                items.insertItem(1, pellets, false);
                break;
            }
            case CENTRIFUGE: {
                MaterialData feed = MaterialNBT.read(tankIn.getFluid() == null ? null : tankIn.getFluid().tag);
                tankIn.drainInternal(ChemEngine.CENTRIFUGE_BATCH_MB, true);
                tankOut.fillInternal(fluid(ModFluids.UF6_ENRICHED, centrifugeProductMb(tier), ChemEngine.enrichedProduct(feed, tier)), true);
                tankTails.fillInternal(fluid(ModFluids.UF6_DEPLETED, centrifugeTailsMb(tier), ChemEngine.tailsProduct(feed, tier)), true);
                break;
            }
            default:
                break;
        }
    }

    // ---- Recettes chimiques (distillateur, mélangeur) ------------------------

    /** Quantité produite : mbOut × rendement du palier. */
    private static int mixOutput(MixRecipe r, Tier tier) {
        return (int) Math.round(r.mbOut * ChemEngine.yieldFactor(tier));
    }

    /**
     * Première recette exécutable : item d'entrée présent (si requis), fluide A dans tankIn,
     * fluide B dans tankTails (mélangeur), place dans tankOut.
     */
    private MixRecipe currentMix(MachineType type, Tier tier) {
        for (MixRecipe r : MixRecipe.forMachine(type)) {
            if (r.itemIn != null && !isItemNamed(items.getStackInSlot(0), r.itemIn)) continue;
            if (!hasFluidNamed(tankIn, r.fluidA, r.mbA)) continue;
            if (r.fluidB != null && !hasFluidNamed(tankTails, r.fluidB, r.mbB)) continue;
            if (!canFillFluid(tankOut, r.fluidOut, mixOutput(r, tier))) continue;
            return r;
        }
        return null;
    }

    private static boolean isItemNamed(ItemStack stack, String name) {
        return stack != null && stack.stackSize >= 1 && stack.getItem().getRegistryName() != null
                && stack.getItem().getRegistryName().getResourcePath().equals(name);
    }

    private static boolean hasFluidNamed(FluidTank tank, String name, int amount) {
        FluidStack s = tank.getFluid();
        return s != null && s.getFluid().getName().equals(name) && s.amount >= amount;
    }

    private static boolean canFillFluid(FluidTank tank, String name, int amount) {
        FluidStack s = tank.getFluid();
        if (s != null && !s.getFluid().getName().equals(name)) return false;
        return tank.getCapacity() - tank.getFluidAmount() >= amount;
    }

    // ---- Helpers ----------------------------------------------------------

    private static int centrifugeProductMb(Tier tier) {
        return ChemEngine.centrifuge(tier, ChemEngine.CENTRIFUGE_BATCH_MB)[0];
    }

    private static int centrifugeTailsMb(Tier tier) {
        return ChemEngine.centrifuge(tier, ChemEngine.CENTRIFUGE_BATCH_MB)[1];
    }

    private static boolean hasFluid(FluidTank tank, Fluid fluid, int amount) {
        FluidStack s = tank.getFluid();
        return s != null && s.getFluid() == fluid && s.amount >= amount;
    }

    private static boolean hasSpace(FluidTank tank, int amount) {
        return tank.getCapacity() - tank.getFluidAmount() >= amount;
    }

    private static boolean isStack(ItemStack in, net.minecraft.item.Item item) {
        return in != null && in.stackSize >= 1 && in.getItem() == item;
    }

    private boolean canInsertOut(ItemStack stack) {
        return canInsertSlot(1, stack);
    }

    private boolean canInsertSlot(int slot, ItemStack stack) {
        ItemStack rest = items.insertItem(slot, stack, true);
        return rest == null || rest.stackSize == 0;
    }

    private static FluidStack fluid(Fluid fluid, int amount, MaterialData data) {
        FluidStack fs = new FluidStack(fluid, amount);
        fs.tag = new NBTTagCompound();
        MaterialNBT.write(fs.tag, data);
        return fs;
    }

    // ---- Capabilities -----------------------------------------------------

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityEnergy.ENERGY
                || capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityEnergy.ENERGY) return (T) energy;
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) items;
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) fluidHandler;
        return super.getCapability(capability, facing);
    }

    /** Entrée : tankIn uniquement. Sortie : tankOut puis tankTails. */
    private final IFluidHandler fluidHandler = new IFluidHandler() {
        @Override
        public net.minecraftforge.fluids.capability.IFluidTankProperties[] getTankProperties() {
            return new net.minecraftforge.fluids.capability.IFluidTankProperties[0];
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            int n = tankIn.fill(resource, doFill);
            if (n == 0 && getMachineType() == MachineType.MIXER) {
                return tankTails.fill(resource, doFill); // 2e entrée du mélangeur
            }
            return n;
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            FluidStack d = tankOut.drain(resource, doDrain);
            if (d == null && getMachineType() == MachineType.CENTRIFUGE) {
                d = tankTails.drain(resource, doDrain);
            }
            return d;
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            FluidStack d = tankOut.drain(maxDrain, doDrain);
            if (d == null && getMachineType() == MachineType.CENTRIFUGE) {
                d = tankTails.drain(maxDrain, doDrain);
            }
            return d;
        }
    };

    // ---- Persistance ------------------------------------------------------

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("items", items.serializeNBT());
        tag.setTag("tankIn", tankIn.writeToNBT(new NBTTagCompound()));
        tag.setTag("tankOut", tankOut.writeToNBT(new NBTTagCompound()));
        tag.setTag("tankTails", tankTails.writeToNBT(new NBTTagCompound()));
        tag.setInteger("energy", energy.getEnergyStored());
        tag.setDouble("progress", progress);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        items.deserializeNBT(tag.getCompoundTag("items"));
        tankIn.readFromNBT(tag.getCompoundTag("tankIn"));
        tankOut.readFromNBT(tag.getCompoundTag("tankOut"));
        tankTails.readFromNBT(tag.getCompoundTag("tankTails"));
        energy.setStored(tag.getInteger("energy"));
        progress = tag.getDouble("progress");
    }
}
