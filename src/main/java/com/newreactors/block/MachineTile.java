package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.chem.ChemEngine;
import com.newreactors.sim.chem.NebriumChain;
import com.newreactors.sim.chem.MachineStatus;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.MixRecipe;
import com.newreactors.sim.chem.Tier;
import com.newreactors.sim.material.MaterialData;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/**
 * Logique d'une machine de conversion. Entrées/sorties via capabilities items/fluides (pipes, hoppers),
 * énergie via capability Forge (FE = RF).
 * Slots items : 0 = entrée ; 1..3 = sorties (PUREX utilise les trois).
 * Réservoirs : tankIn = entrée ; tankOut = produit ; tankTails = queues (centrifugeuse) ou 2e entrée (mélangeur).
 */
public class MachineTile extends TileEntity implements ITickable {

    /** Forge recrée par défaut le TileEntity moddé à chaque changement d'état (ACTIVE, FACING, FORMED) :
     *  inventaire, fluides et progression seraient perdus. On ne le recrée qu'au changement de bloc. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, net.minecraft.block.state.IBlockState oldState,
                                 net.minecraft.block.state.IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }


    private static final int TANK_CAPACITY = 10000;
    private static final int ENERGY_CAPACITY_TICKS = 200; // buffer = 200 ticks de consommation

    private final ItemStackHandler items = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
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
    public int getTankCapacity() { return TANK_CAPACITY; }

    // ---- État pour la GUI (recalculé à chaque tick, non sauvegardé) ----------
    private MachineStatus status = MachineStatus.OFF;
    /** Ticks restants d'affichage « allumé » : lisse les coupures d'énergie d'un tick. */
    private int litTicks;
    private static final int LIT_HOLD = 20;
    private int remainingTicks = -1;

    public MachineStatus getStatus() { return status; }
    /** Ticks restants du cycle en cours, -1 si aucun cycle. */
    public int getRemainingTicks() { return remainingTicks; }
    public Tier getTier() {
        MachineBlock mb = block();
        return mb == null ? Tier.MK1 : mb.getTier();
    }

    /** Id Forge du fluide du réservoir (0 entrée, 1 sortie, 2 queues/entrée B), -1 si vide. */
    public int getTankFluidId(int tank) {
        FluidTank t = tank == 0 ? tankIn : tank == 1 ? tankOut : tankTails;
        FluidStack f = t.getFluid();
        return f == null || f.amount <= 0 ? -1 : FluidRegistry.getFluidID(f.getFluid());
    }

    private boolean hasInput() {
        return items.getStackInSlot(0) != null || tankIn.getFluidAmount() > 0 || tankTails.getFluidAmount() > 0;
    }

    /** Vrai si une sortie ne peut plus rien recevoir (slot plein ou réservoir plein). */
    private boolean outputFull() {
        for (int i = 1; i < items.getSlots(); i++) {
            ItemStack s = items.getStackInSlot(i);
            if (s != null && s.stackSize >= s.getMaxStackSize()) return true;
        }
        return tankOut.getFluidAmount() >= TANK_CAPACITY || tankTails.getFluidAmount() >= TANK_CAPACITY;
    }

    // ---- Config de faces : -1 = toutes, sinon EnumFacing.ordinal() ----------
    private int faceIn = -1;   // entrée : fluides + insertion d'items (slot 0)
    private int faceOut = -1;  // sortie : extraction de fluides + items (slots 1..3)

    public int getFaceIn() { return faceIn; }
    public int getFaceOut() { return faceOut; }

    /** 0 entrée, 1 sortie. Cycle : toutes → bas → haut → N → S → O → E → toutes. */
    public void cycleFace(int which) {
        if (which == 0) faceIn = nextFace(faceIn);
        else if (which == 1) faceOut = nextFace(faceOut);
        else return;
        markDirty();
    }

    /** Actions GUI : 0 face d'entrée, 1 face de sortie. */
    public void handleButton(int id) {
        cycleFace(id);
    }

    /** Vidange d'un réservoir (0 entrée, 1 sortie, 2 queues/entrée B) : débloque une machine encombrée. */
    public void dumpTank(int tank) {
        FluidTank t = tank == 0 ? tankIn : tank == 1 ? tankOut : tankTails;
        if (t.getFluidAmount() <= 0) return;
        t.setFluid(null);
        markDirty();
    }

    private static int nextFace(int f) { return (f + 2) % 7 - 1; }

    private static boolean faceOk(int cfg, EnumFacing f) {
        return cfg < 0 || f == null || f.ordinal() == cfg;
    }

    // ---- Accès au bloc ----------------------------------------------------

    private MachineBlock block() {
        if (getWorld() == null) return null;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof MachineBlock ? (MachineBlock) b : null;
    }

    /** Contenu à lâcher quand la machine est cassée (les fluides sont perdus). */
    public void dropContents(World w, BlockPos p) {
        for (int i = 0; i < items.getSlots(); i++) {
            ItemStack s = items.getStackInSlot(i);
            if (s != null) {
                InventoryHelper.spawnItemStack(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, s);
                items.setStackInSlot(i, null);
            }
        }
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
        if (litTicks > 0) litTicks--;
        MachineBlock.setActive(getWorld(), getPos(), litTicks > 0);
        if (type == MachineType.DISTILLER) pullWaterSources(getWorld());
        pushFluids(getWorld(), type);
        if (!canRun(type, tier)) {
            status = MachineStatus.of(hasInput(), false, false, outputFull());
            remainingTicks = -1;
            if (progress != 0) {
                progress = 0;
                markDirty();
            }
            return;
        }
        remainingTicks = (int) Math.ceil(Math.max(0, type.baseTicks - progress) / tier.speed);
        if (!energy.consume(tier.rfPerTick)) {
            status = MachineStatus.WAITING; // en attente d'énergie
            return;
        }
        status = MachineStatus.ACTIVE;
        litTicks = LIT_HOLD;
        if (type == MachineType.CRUSHER && (getWorld().getTotalWorldTime() + getPos().hashCode()) % 30 == 0) {
            getWorld().playSound(null, getPos(), com.newreactors.init.ModSounds.CRUSHER_RUN,
                    net.minecraft.util.SoundCategory.BLOCKS, 0.6f, 0.9f + 0.1f * tier.ordinal());
        }
        progress += tier.speed;
        if (progress >= type.baseTicks) {
            progress = 0;
            finish(type, tier);
        }
        markDirty();
    }

    // ---- Fluides automatiques ---------------------------------------------

    /** mB/tick poussés au maximum vers les voisins (tuyaux, ports réacteur, machines). */
    public static final int PUSH_PER_TICK = 200;
    /** mB/tick d'eau pris par source d'eau vanilla collée au distillateur (pompe intégrée, source non consommée). */
    public static final int WATER_PER_SOURCE = 50;
    /** Vrai pendant pushFluids : empêche le fluide de revenir dans cette machine par un tuyau. */
    private boolean pushing;

    /** Pousse le produit (tankOut, + queues de la centrifugeuse) vers les voisins des faces de sortie. */
    private void pushFluids(World w, MachineType type) {
        if (tankOut.getFluidAmount() <= 0
                && !(type == MachineType.CENTRIFUGE && tankTails.getFluidAmount() > 0)) return;
        pushing = true;
        try {
            int budget = PUSH_PER_TICK;
            for (EnumFacing f : EnumFacing.values()) {
                if (budget <= 0) break;
                if (!faceOk(faceOut, f)) continue;
                TileEntity te = w.getTileEntity(getPos().offset(f));
                IFluidHandler h = Caps.fluid(te, f.getOpposite());
                if (h == null) continue;
                budget -= pushTank(tankOut, h, budget);
                if (type == MachineType.CENTRIFUGE && budget > 0) budget -= pushTank(tankTails, h, budget);
            }
        } finally {
            pushing = false;
        }
    }

    private int pushTank(FluidTank tank, IFluidHandler h, int max) {
        FluidStack fs = tank.getFluid();
        if (fs == null || fs.amount <= 0) return 0;
        FluidStack offer = fs.copy();
        offer.amount = Math.min(fs.amount, max);
        int n = h.fill(offer, true);
        if (n > 0) {
            tank.drainInternal(n, true);
            markDirty();
        }
        return n;
    }

    /** Distillateur : aspire l'eau des sources vanilla collées sur ses faces d'entrée. */
    private void pullWaterSources(World w) {
        int room = tankIn.getCapacity() - tankIn.getFluidAmount();
        if (room <= 0) return;
        FluidStack cur = tankIn.getFluid();
        if (cur != null && cur.amount > 0 && cur.getFluid() != FluidRegistry.WATER) return;
        int got = 0;
        for (EnumFacing f : EnumFacing.values()) {
            if (!faceOk(faceIn, f)) continue;
            net.minecraft.block.state.IBlockState s = w.getBlockState(getPos().offset(f));
            if (s.getMaterial() == net.minecraft.block.material.Material.WATER
                    && s.getBlock() instanceof net.minecraft.block.BlockLiquid
                    && s.getValue(net.minecraft.block.BlockLiquid.LEVEL) == 0) {
                got += WATER_PER_SOURCE;
            }
        }
        if (got > 0) {
            tankIn.fillInternal(new FluidStack(FluidRegistry.WATER, Math.min(room, got)), true);
            markDirty();
        }
    }

    // ---- Produits (calculés à l'identique dans canRun et finish) ---------

    private ItemStack crusherOut(Tier tier) {
        if (isStack(items.getStackInSlot(0), ModItems.RAW_NEBRIUM)) {
            return new ItemStack(ModItems.NEBRIUM_DUST, ChemEngine.outputCount(NebriumChain.DUST_PER_RAW, tier));
        }
        ItemStack out = new ItemStack(ModItems.CRUSHED_URANINITE, ChemEngine.outputCount(2, tier));
        MaterialNBT.set(out, ChemEngine.applyTier(MaterialNBT.get(items.getStackInSlot(0)), tier));
        return out;
    }

    private ItemStack leacherOut(Tier tier) {
        ItemStack out = new ItemStack(ModItems.YELLOWCAKE, ChemEngine.outputCount(1, tier));
        MaterialNBT.set(out, ChemEngine.applyTier(MaterialNBT.get(items.getStackInSlot(0)), tier));
        return out;
    }

    /** Reconversion : UF6 enrichi -> poudre UO2 (données matière conservées), UF6 appauvri -> lingot d'U appauvri. */
    private ItemStack reconversionOut(Tier tier) {
        FluidStack in = tankIn.getFluid();
        if (in == null) return null;
        if (in.getFluid() == ModFluids.UF6_ENRICHED) {
            ItemStack powder = new ItemStack(ModItems.UO2_POWDER, ChemEngine.outputCount(1, tier));
            MaterialNBT.set(powder, MaterialNBT.read(in.tag));
            return powder;
        }
        if (in.getFluid() == ModFluids.UF6_DEPLETED) {
            return new ItemStack(ModItems.DEPLETED_URANIUM_INGOT, ChemEngine.outputCount(1, tier));
        }
        return null;
    }

    /** Entrée solide du convertisseur : yellowcake, ou lingot d'U retraité (sortie PUREX). */
    private boolean converterFeed() {
        ItemStack s = items.getStackInSlot(0);
        return isStack(s, ModItems.YELLOWCAKE) || isStack(s, ModItems.REPROCESSED_URANIUM_INGOT);
    }

    private FluidStack converterOut(Tier tier) {
        return fluid(ModFluids.UF6_NATURAL, ChemEngine.outputCount(ChemEngine.UF6_PER_YELLOWCAKE_MB, tier),
                ChemEngine.applyTier(MaterialNBT.get(items.getStackInSlot(0)), tier));
    }

    private ItemStack poolOut() {
        ItemStack cooled = new ItemStack(ModItems.SPENT_FUEL_COOLED);
        MaterialNBT.set(cooled, MaterialNBT.get(items.getStackInSlot(0)));
        return cooled;
    }

    private ItemStack purexPu(Tier tier) {
        ItemStack pu = new ItemStack(ModItems.PU239_OXIDE_POWDER, ChemEngine.purexSplit(tier)[1]);
        MaterialNBT.set(pu, MaterialNBT.get(items.getStackInSlot(0)));
        return pu;
    }

    /** Frittage : poudre UO2 -> pastilles UO2 ; MOX : poudre PuO2 + UF6 appauvri -> pastilles MOX. */
    private ItemStack sinterOut(Tier tier, boolean mox) {
        MaterialData feed = mox
                ? MaterialNBT.read(tankIn.getFluid() == null ? null : tankIn.getFluid().tag)
                : MaterialNBT.get(items.getStackInSlot(0));
        ItemStack pellets = new ItemStack(mox ? ModItems.MOX_PELLET : ModItems.UO2_PELLET,
                ChemEngine.outputCount(ChemEngine.PELLETS_PER_SINTER_BATCH, tier));
        MaterialNBT.set(pellets, mox ? ChemEngine.moxPelletProduct(feed, tier) : ChemEngine.pelletProduct(feed, tier));
        return pellets;
    }

    private FluidStack foundryOut(Tier tier) {
        return new FluidStack(ModFluids.MOLTEN_NEBRIUM, NebriumChain.moltenMb(tier));
    }

    private FluidStack centrifugeProduct(Tier tier) {
        MaterialData feed = MaterialNBT.read(tankIn.getFluid() == null ? null : tankIn.getFluid().tag);
        return fluid(ModFluids.UF6_ENRICHED, centrifugeProductMb(tier), ChemEngine.enrichedProduct(feed, tier));
    }

    private FluidStack centrifugeTails(Tier tier) {
        MaterialData feed = MaterialNBT.read(tankIn.getFluid() == null ? null : tankIn.getFluid().tag);
        return fluid(ModFluids.UF6_DEPLETED, centrifugeTailsMb(tier), ChemEngine.tailsProduct(feed, tier));
    }

    // ---- Conditions de marche --------------------------------------------

    private boolean canRun(MachineType type, Tier tier) {
        switch (type) {
            case CRUSHER:
                return (isStack(items.getStackInSlot(0), ModItems.RAW_URANINITE)
                        || isStack(items.getStackInSlot(0), ModItems.RAW_NEBRIUM))
                        && canInsertSlot(1, crusherOut(tier));
            case FOUNDRY: {
                if (!isStack(items.getStackInSlot(0), ModItems.NEBRIUM_DUST)) return false;
                FluidStack out = foundryOut(tier);
                return mergeFill(tankOut, out, false) == out.amount;
            }
            case LEACHER:
                return isStack(items.getStackInSlot(0), ModItems.CRUSHED_URANINITE)
                        && hasFluid(tankIn, ModFluids.SULFURIC_ACID, ChemEngine.ACID_PER_CRUSHED_MB)
                        && canInsertSlot(1, leacherOut(tier));
            case CONVERTER: {
                if (converterFeed()
                        && hasFluid(tankIn, ModFluids.HYDROFLUORIC_ACID, ChemEngine.HF_PER_YELLOWCAKE_MB)) {
                    FluidStack out = converterOut(tier);
                    return mergeFill(tankOut, out, false) == out.amount; // conversion yellowcake -> UF6
                }
                return tankIn.getFluidAmount() >= ChemEngine.UF6_PER_RECONVERSION_MB
                        && reconversionOut(tier) != null && canInsertSlot(1, reconversionOut(tier)); // reconversion
            }
            case DISTILLER:
            case MIXER:
                return currentMix(type, tier) != null;
            case COOLING_POOL:
                return isStack(items.getStackInSlot(0), ModItems.SPENT_FUEL_HOT)
                        && canInsertSlot(1, poolOut());
            case PUREX: {
                int[] r = ChemEngine.purexSplit(tier);
                return isStack(items.getStackInSlot(0), ModItems.SPENT_FUEL_COOLED)
                        && hasFluid(tankIn, ModFluids.TBP_SOLVENT, ChemEngine.TBP_PER_PUREX_MB)
                        && canInsertSlot(1, new ItemStack(ModItems.REPROCESSED_URANIUM_INGOT, r[0]))
                        && canInsertSlot(2, purexPu(tier))
                        && canInsertSlot(3, new ItemStack(ModItems.VITRIFIED_WASTE, r[2]));
            }
            case SINTER:
                if (isStack(items.getStackInSlot(0), ModItems.UO2_POWDER)) {
                    return canInsertSlot(1, sinterOut(tier, false));
                }
                return hasFluid(tankIn, ModFluids.UF6_DEPLETED, ChemEngine.UF6_PER_SINTER_BATCH_MB)
                        && isStack(items.getStackInSlot(0), ModItems.PU239_OXIDE_POWDER)
                        && canInsertSlot(1, sinterOut(tier, true));
            case CENTRIFUGE: {
                if (hasFluid(tankIn, ModFluids.MOLTEN_NEBRIUM, NebriumChain.CENTRIFUGE_BATCH_MB)) {
                    if (!NebriumChain.canEnrich(tier)) return false; // MK3 uniquement
                    FluidStack p = new FluidStack(ModFluids.ENRICHED_NEBRIUM, NebriumChain.enrichedMb(tier));
                    FluidStack t = new FluidStack(ModFluids.DEPLETED_NEBRIUM, NebriumChain.depletedMb(tier));
                    return mergeFill(tankOut, p, false) == p.amount && mergeFill(tankTails, t, false) == t.amount;
                }
                if (!hasFluid(tankIn, ModFluids.UF6_NATURAL, ChemEngine.CENTRIFUGE_BATCH_MB)) return false;
                FluidStack p = centrifugeProduct(tier);
                FluidStack t = centrifugeTails(tier);
                return mergeFill(tankOut, p, false) == p.amount && mergeFill(tankTails, t, false) == t.amount;
            }
            default:
                return false;
        }
    }

    private void finish(MachineType type, Tier tier) {
        switch (type) {
            case CRUSHER: {
                ItemStack out = crusherOut(tier);
                items.extractItem(0, 1, false);
                items.insertItem(1, out, false);
                break;
            }
            case LEACHER: {
                ItemStack out = leacherOut(tier);
                items.extractItem(0, 1, false);
                tankIn.drainInternal(ChemEngine.ACID_PER_CRUSHED_MB, true);
                items.insertItem(1, out, false);
                break;
            }
            case CONVERTER: {
                if (converterFeed()
                        && hasFluid(tankIn, ModFluids.HYDROFLUORIC_ACID, ChemEngine.HF_PER_YELLOWCAKE_MB)) {
                    FluidStack out = converterOut(tier);
                    items.extractItem(0, 1, false);
                    tankIn.drainInternal(ChemEngine.HF_PER_YELLOWCAKE_MB, true);
                    mergeFill(tankOut, out, true);
                } else {
                    ItemStack out = reconversionOut(tier);
                    tankIn.drainInternal(ChemEngine.UF6_PER_RECONVERSION_MB, true);
                    if (out != null) items.insertItem(1, out, false);
                }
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
                ItemStack cooled = poolOut();
                items.extractItem(0, 1, false);
                items.insertItem(1, cooled, false);
                break;
            }
            case PUREX: {
                int[] r = ChemEngine.purexSplit(tier);
                ItemStack pu = purexPu(tier);
                items.extractItem(0, 1, false);
                tankIn.drainInternal(ChemEngine.TBP_PER_PUREX_MB, true);
                items.insertItem(1, new ItemStack(ModItems.REPROCESSED_URANIUM_INGOT, r[0]), false);
                items.insertItem(2, pu, false);
                items.insertItem(3, new ItemStack(ModItems.VITRIFIED_WASTE, r[2]), false);
                break;
            }
            case SINTER: {
                boolean mox = !isStack(items.getStackInSlot(0), ModItems.UO2_POWDER);
                ItemStack pellets = sinterOut(tier, mox);
                items.extractItem(0, 1, false); // 1 poudre UO2, ou 1 poudre PuO2 pour le MOX
                if (mox) tankIn.drainInternal(ChemEngine.UF6_PER_SINTER_BATCH_MB, true);
                items.insertItem(1, pellets, false);
                break;
            }
            case FOUNDRY: {
                FluidStack out = foundryOut(tier);
                items.extractItem(0, 1, false);
                mergeFill(tankOut, out, true);
                break;
            }
            case CENTRIFUGE: {
                if (hasFluid(tankIn, ModFluids.MOLTEN_NEBRIUM, NebriumChain.CENTRIFUGE_BATCH_MB)) {
                    tankIn.drainInternal(NebriumChain.CENTRIFUGE_BATCH_MB, true);
                    mergeFill(tankOut, new FluidStack(ModFluids.ENRICHED_NEBRIUM, NebriumChain.enrichedMb(tier)), true);
                    mergeFill(tankTails, new FluidStack(ModFluids.DEPLETED_NEBRIUM, NebriumChain.depletedMb(tier)), true);
                    break;
                }
                FluidStack p = centrifugeProduct(tier);
                FluidStack t = centrifugeTails(tier);
                tankIn.drainInternal(ChemEngine.CENTRIFUGE_BATCH_MB, true);
                mergeFill(tankOut, p, true);
                mergeFill(tankTails, t, true);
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

    // ---- Fluides acceptés en entrée ------------------------------------------

    /** Fluides que tankIn accepte selon le type de machine (évite de bloquer la machine avec un fluide inutile). */
    private static boolean acceptsIn(MachineType type, Fluid f) {
        String n = f.getName();
        switch (type) {
            case LEACHER: return f == ModFluids.SULFURIC_ACID;
            case CONVERTER: return f == ModFluids.HYDROFLUORIC_ACID || f == ModFluids.UF6_ENRICHED || f == ModFluids.UF6_DEPLETED;
            case CENTRIFUGE: return f == ModFluids.UF6_NATURAL || f == ModFluids.MOLTEN_NEBRIUM;
            case SINTER: return f == ModFluids.UF6_DEPLETED; // MOX uniquement ; l'UO2 arrive en poudre
            case PUREX: return f == ModFluids.TBP_SOLVENT;
            case DISTILLER:
            case MIXER:
                for (MixRecipe r : MixRecipe.forMachine(type)) if (r.fluidA.equals(n)) return true;
                return false;
            default: return false; // concasseur, piscine : pas de fluide
        }
    }

    /** Second fluide du mélangeur (stocké dans tankTails). */
    private static boolean acceptsSecond(MachineType type, Fluid f) {
        if (type != MachineType.MIXER) return false;
        for (MixRecipe r : MixRecipe.forMachine(type)) if (f.getName().equals(r.fluidB)) return true;
        return false;
    }

    /**
     * Remplit un réservoir en mélangeant les lots du même fluide : les données matière (NBT) sont moyennées
     * au lieu de refuser le remplissage (FluidTank refuse deux FluidStack de tags différents).
     */
    private static int mergeFill(FluidTank tank, FluidStack res, boolean doFill) {
        if (res == null || res.amount <= 0) return 0;
        FluidStack cur = tank.getFluid();
        if (cur == null || cur.isFluidEqual(res)) return tank.fillInternal(res, doFill);
        if (cur.getFluid() != res.getFluid()) return 0;
        int n = Math.min(res.amount, tank.getCapacity() - cur.amount);
        if (n <= 0) return 0;
        if (doFill) {
            MaterialData mixed = MaterialData.mix(MaterialNBT.read(cur.tag), cur.amount, MaterialNBT.read(res.tag), n);
            tank.setFluid(fluid(cur.getFluid(), cur.amount + n, mixed));
        }
        return n;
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

    private static boolean isStack(ItemStack in, Item item) {
        return in != null && in.stackSize >= 1 && in.getItem() == item;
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
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) (facing == null ? anySide : sides[facing.ordinal()]);
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) (facing == null ? anySide : sides[facing.ordinal()]);
        return super.getCapability(capability, facing);
    }

    /**
     * Vue par face (pipes/hoppers/fluides). Items : insertion slot 0 si faceIn, extraction slots 1..3 si faceOut.
     * Fluides : entrée si faceIn (tankIn, ou tankTails pour le 2e fluide du mélangeur), sortie si faceOut
     * (tankOut puis tankTails pour la centrifugeuse).
     */
    private final class SideHandler implements IItemHandler, IFluidHandler {
        private final EnumFacing side; // null = pas de restriction

        SideHandler(EnumFacing side) { this.side = side; }

        @Override
        public int getSlots() { return items.getSlots(); }

        @Override
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 && faceOk(faceIn, side) ? items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot != 0 && faceOk(faceOut, side) ? items.extractItem(slot, amount, simulate) : null;
        }

        @Override
        public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[] {
                    tankIn.getTankProperties()[0], tankOut.getTankProperties()[0], tankTails.getTankProperties()[0]};
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (pushing || resource == null || resource.getFluid() == null || !faceOk(faceIn, side)) return 0;
            MachineType type = getMachineType();
            int n = 0;
            if (acceptsIn(type, resource.getFluid())) n = mergeFill(tankIn, resource, doFill);
            if (n == 0 && acceptsSecond(type, resource.getFluid())) n = mergeFill(tankTails, resource, doFill);
            if (n > 0 && doFill) markDirty();
            return n;
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (!faceOk(faceOut, side)) return null;
            FluidStack d = tankOut.drain(resource, doDrain);
            if (d == null && getMachineType() == MachineType.CENTRIFUGE) {
                d = tankTails.drain(resource, doDrain);
            }
            if (d != null && doDrain) markDirty();
            return d;
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            if (!faceOk(faceOut, side)) return null;
            FluidStack d = tankOut.drain(maxDrain, doDrain);
            if (d == null && getMachineType() == MachineType.CENTRIFUGE) {
                d = tankTails.drain(maxDrain, doDrain);
            }
            if (d != null && doDrain) markDirty();
            return d;
        }
    }

    private final SideHandler anySide = new SideHandler(null);
    private final SideHandler[] sides = new SideHandler[] {
            new SideHandler(EnumFacing.DOWN), new SideHandler(EnumFacing.UP),
            new SideHandler(EnumFacing.NORTH), new SideHandler(EnumFacing.SOUTH),
            new SideHandler(EnumFacing.WEST), new SideHandler(EnumFacing.EAST)
    };

    // ---- Persistance ------------------------------------------------------

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("items", items.serializeNBT());
        tag.setTag("tankIn", tankIn.writeToNBT(new NBTTagCompound()));
        tag.setTag("tankOut", tankOut.writeToNBT(new NBTTagCompound()));
        tag.setTag("tankTails", tankTails.writeToNBT(new NBTTagCompound()));
        tag.setInteger("faceIn", faceIn);
        tag.setInteger("faceOut", faceOut);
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
        if (tag.hasKey("faceIn")) faceIn = tag.getInteger("faceIn");
        if (tag.hasKey("faceOut")) faceOut = tag.getInteger("faceOut");
        energy.setStored(tag.getInteger("energy"));
        progress = tag.getDouble("progress");
    }
}
