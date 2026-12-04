package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.init.ModReactors;
import com.newreactors.sim.reactor.CondenserModel;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Condenseur : reçoit la vapeur détendue des turbines (collées ou par tuyau, fluide exhaust_steam par capability)
 * dans la limite de sa capacité de refroidissement, et rend de l'eau déminéralisée aux voisins (réacteur, tuyaux).
 * Refroidissement : blocs de tour aéroréfrigérante connectés + sources d'eau adjacentes (prise d'eau)
 * + eau vanilla amenée par tuyau ou aspirée dans un réservoir collé (consommée, cf. CondenserModel).
 */
public class CondenserTile extends TileEntity implements ITickable, com.newreactors.gui.InfoTile {

    private static final int SCAN_EVERY_TICKS = 20;
    /** Eau aspirée par tick dans chaque réservoir voisin, au plus. */
    private static final int PULL_PER_TICK = 1_000;

    private final FluidTank water = new FluidTank(16_000);
    /** Eau de refroidissement (vanilla), entrée par tuyau ou aspirée. */
    private final FluidTank cooling = new FluidTank(8_000);
    private int towers, sources, scanCooldown;
    /** Tick monde du budget courant ; le budget repart à la capacité à chaque nouveau tick. */
    private long budgetTick = -1;
    private long budget;
    /** Vapeur condensée pas encore convertie en eau (< CONDENSATE_RATIO). */
    private long remainder;
    /** Dernier tick monde où la turbine a offert de la vapeur, et ce qui a été accepté (diagnostic). */
    private long lastOfferTick = -1;
    private int lastOffered, lastAccepted;

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        if (--scanCooldown <= 0) {
            scanCooldown = SCAN_EVERY_TICKS;
            scan(w);
        }
        pushWater(w);
        pullCooling(w);
    }

    /**
     * Condense jusqu'à {@code mb} de vapeur ce tick. Renvoie la quantité acceptée (0 si pas de refroidissement).
     * Appelé par TurbineTile ; le surplus d'eau quand le réservoir est plein est perdu (purge).
     */
    public int accept(int mb) {
        return accept(mb, true);
    }

    /** Version simulable (remplissage par capability : turbine collée ou tuyau de vapeur détendue). */
    public int accept(int mb, boolean doIt) {
        World w = getWorld();
        if (w == null || mb <= 0) return 0;
        long now = w.getTotalWorldTime();
        long available = now != budgetTick ? CondenserModel.capacity(towers, sources) : budget;
        int fixed = (int) Math.min(mb, available);
        int take = fixed;
        int used = 0;
        if (take < mb) {
            // complément par l'eau de refroidissement amenée par tuyau
            used = CondenserModel.coolingWaterNeeded(mb - take, cooling.getFluidAmount());
            take = (int) Math.min(mb, take + (long) used * CondenserModel.COOLING_WATER_RATIO);
        }
        if (!doIt) return take;
        if (now != budgetTick) {
            budgetTick = now;
            budget = CondenserModel.capacity(towers, sources);
        }
        budget -= fixed;
        if (used > 0) cooling.drainInternal(used, true);
        if (lastOfferTick != now) {
            lastOffered = 0;
            lastAccepted = 0;
        }
        lastOfferTick = now;
        lastOffered += mb;
        if (take <= 0) return 0;
        lastAccepted += take;
        long[] r = CondenserModel.condensate(remainder, take);
        remainder = r[1];
        if (r[0] > 0) {
            water.fillInternal(new FluidStack(ModFluids.DEMINERALIZED_WATER, (int) Math.min(Integer.MAX_VALUE, r[0])), true);
        }
        markDirty();
        return take;
    }

    private void scan(World w) {
        BlockPos c = getPos();
        int src = 0;
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos n = c.offset(f);
            IBlockState s = w.getBlockState(n);
            if (s.getMaterial() == Material.WATER && s.getBlock() instanceof BlockLiquid
                    && s.getValue(BlockLiquid.LEVEL) == 0) {
                src++; // source d'eau (prise d'eau externe)
            } else if (s.getBlock() == ModReactors.COOLING_TOWER) {
                queue.add(n);
            }
        }
        // blocs de tour connectés entre eux, plafonnés
        Set<BlockPos> seen = new HashSet<>();
        while (!queue.isEmpty() && seen.size() < CondenserModel.MAX_TOWER_BLOCKS) {
            BlockPos p = queue.poll();
            if (!seen.add(p)) continue;
            for (EnumFacing f : EnumFacing.values()) {
                BlockPos n = p.offset(f);
                if (!seen.contains(n) && w.getBlockState(n).getBlock() == ModReactors.COOLING_TOWER) queue.add(n);
            }
        }
        sources = src;
        towers = seen.size();
    }

    /** Pousse l'eau vers les voisins qui en acceptent (réacteur, tuyaux), sauf turbines et condenseurs. */
    private void pushWater(World w) {
        for (EnumFacing f : EnumFacing.values()) {
            if (water.getFluidAmount() <= 0) return;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof TurbineTile || te instanceof CondenserTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h == null) continue;
            int filled = h.fill(new FluidStack(ModFluids.DEMINERALIZED_WATER, water.getFluidAmount()), true);
            if (filled > 0) water.drainInternal(filled, true);
        }
    }

    /** Aspire l'eau vanilla des réservoirs voisins (hors turbines, condenseurs) tant que le réservoir n'est pas plein. */
    private void pullCooling(World w) {
        for (EnumFacing f : EnumFacing.values()) {
            int room = cooling.getCapacity() - cooling.getFluidAmount();
            if (room <= 0) return;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof TurbineTile || te instanceof CondenserTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h == null) continue;
            FluidStack got = h.drain(new FluidStack(FluidRegistry.WATER, Math.min(room, PULL_PER_TICK)), true);
            if (got != null && got.amount > 0) cooling.fillInternal(got, true);
        }
    }

    public long getLastOfferTick() { return lastOfferTick; }
    public int getLastOffered() { return lastOffered; }
    public int getLastAccepted() { return lastAccepted; }

    public int getTowers() { return towers; }

    @Override
    public int[] guiValues() {
        boolean recent = getWorld() != null && lastOfferTick >= 0 && getWorld().getTotalWorldTime() - lastOfferTick <= 40;
        return new int[] {towers, sources, (int) Math.min(Integer.MAX_VALUE, getCapacity()),
                cooling.getFluidAmount(), cooling.getCapacity(), water.getFluidAmount(), water.getCapacity(),
                recent ? lastOffered : 0, recent ? lastAccepted : 0};
    }
    public int getSources() { return sources; }
    public long getCapacity() { return CondenserModel.capacity(towers, sources); }
    public FluidTank getWaterTank() { return water; }
    public FluidTank getCoolingTank() { return cooling; }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) waterHandler;
        return super.getCapability(capability, facing);
    }

    /** Entrée : eau vanilla de refroidissement. Sortie : eau déminéralisée condensée. */
    private final IFluidHandler waterHandler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[] {water.getTankProperties()[0], cooling.getTankProperties()[0]};
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null) return 0;
            if (resource.getFluid() == ModFluids.EXHAUST_STEAM) return accept(resource.amount, doFill);
            if (resource.getFluid() != FluidRegistry.WATER) return 0;
            return cooling.fillInternal(resource, doFill);
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (resource == null || resource.getFluid() != ModFluids.DEMINERALIZED_WATER) return null;
            return water.drainInternal(resource.amount, doDrain);
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) { return water.drainInternal(maxDrain, doDrain); }
    };

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("water", water.writeToNBT(new NBTTagCompound()));
        tag.setTag("cooling", cooling.writeToNBT(new NBTTagCompound()));
        tag.setLong("remainder", remainder);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        water.readFromNBT(tag.getCompoundTag("water"));
        cooling.readFromNBT(tag.getCompoundTag("cooling"));
        remainder = tag.getLong("remainder");
    }
}
