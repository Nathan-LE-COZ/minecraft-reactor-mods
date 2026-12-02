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
 * Condenseur : reçoit la vapeur détendue des turbines adjacentes (appel direct, pas de capability)
 * dans la limite de sa capacité de refroidissement, et rend de l'eau déminéralisée aux voisins (réacteur, tuyaux).
 * Refroidissement : blocs de tour aéroréfrigérante connectés + sources d'eau adjacentes (prise d'eau).
 */
public class CondenserTile extends TileEntity implements ITickable {

    private static final int SCAN_EVERY_TICKS = 20;

    private final FluidTank water = new FluidTank(16_000);
    private int towers, sources, scanCooldown;
    /** Tick monde du budget courant ; le budget repart à la capacité à chaque nouveau tick. */
    private long budgetTick = -1;
    private long budget;
    /** Vapeur condensée pas encore convertie en eau (< CONDENSATE_RATIO). */
    private long remainder;

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        if (--scanCooldown <= 0) {
            scanCooldown = SCAN_EVERY_TICKS;
            scan(w);
        }
        pushWater(w);
    }

    /**
     * Condense jusqu'à {@code mb} de vapeur ce tick. Renvoie la quantité acceptée (0 si pas de refroidissement).
     * Appelé par TurbineTile ; le surplus d'eau quand le réservoir est plein est perdu (purge).
     */
    public int accept(int mb) {
        World w = getWorld();
        if (w == null || mb <= 0) return 0;
        long now = w.getTotalWorldTime();
        if (now != budgetTick) {
            budgetTick = now;
            budget = CondenserModel.capacity(towers, sources);
        }
        int take = (int) Math.min(mb, budget);
        if (take <= 0) return 0;
        budget -= take;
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

    public int getTowers() { return towers; }
    public int getSources() { return sources; }
    public long getCapacity() { return CondenserModel.capacity(towers, sources); }
    public FluidTank getWaterTank() { return water; }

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

    /** Sortie seule : l'eau condensée peut être pompée, rien ne peut être injecté. */
    private final IFluidHandler waterHandler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() { return water.getTankProperties(); }

        @Override
        public int fill(FluidStack resource, boolean doFill) { return 0; }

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
        tag.setLong("remainder", remainder);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        water.readFromNBT(tag.getCompoundTag("water"));
        remainder = tag.getLong("remainder");
    }
}
