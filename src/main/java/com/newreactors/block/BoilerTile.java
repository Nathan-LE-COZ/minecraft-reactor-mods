package com.newreactors.block;

import com.newreactors.core.ModCompat;
import com.newreactors.init.ModFluids;
import com.newreactors.sim.power.BoilerModel;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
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
 * Chaudière de démarrage : combustible de four + eau → vapeur propre poussée aux voisins (turbine MK1, tuyau).
 * Eau : seau, tuyau, ou sources d'eau collées (50 mB/t chacune). Le feu se met en veille sans eau ou vapeur pleine :
 * le combustible n'est pas gaspillé. Voir {@link BoilerModel}.
 */
public class BoilerTile extends TileEntity implements ITickable {

    private final FluidTank water = new FluidTank(BoilerModel.WATER_CAPACITY);
    private final FluidTank steam = new FluidTank(BoilerModel.STEAM_CAPACITY);
    private int burn;
    private int burnMax;
    private int lastSteam;
    private int litTicks;

    /** Slot combustible : n'accepte que ce qui brûle au four ; le contenant rendu (seau vide) se retire. */
    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isFuel(stack) ? super.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        protected void onContentsChanged(int slot) { markDirty(); }
    };

    public static boolean isFuel(ItemStack s) {
        return s != null && TileEntityFurnace.getItemBurnTime(s) > 0;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;
        pullWaterSources(w);

        int room = steam.getCapacity() - steam.getFluidAmount();
        boolean ok = BoilerModel.canBoil(water.getFluidAmount(), room);
        if (ok && burn <= 0) ok = ignite();
        lastSteam = 0;
        if (ok && burn > 0) {
            burn--;
            water.drainInternal(BoilerModel.WATER_PER_TICK, true);
            steam.fillInternal(new FluidStack(ModFluids.CLEAN_STEAM, BoilerModel.STEAM_PER_TICK), true);
            lastSteam = BoilerModel.STEAM_PER_TICK;
            litTicks = 20;
            markDirty();
        }
        pushSteam(w);
        if (litTicks > 0) litTicks--;
        BoilerBlock.setActive(w, getPos(), litTicks > 0);
    }

    /** Consomme un combustible du slot. */
    private boolean ignite() {
        ItemStack s = fuel.getStackInSlot(0);
        int t = BoilerModel.burnTicks(s == null ? 0 : TileEntityFurnace.getItemBurnTime(s));
        if (t <= 0) return false;
        ItemStack container = s.getItem().getContainerItem(s);
        s = s.copy();
        s.stackSize--;
        fuel.setStackInSlot(0, s.stackSize <= 0 ? (container != null ? container.copy() : null) : s);
        burn = burnMax = t;
        return true;
    }

    private void pullWaterSources(World w) {
        int room = water.getCapacity() - water.getFluidAmount();
        if (room <= 0) return;
        FluidStack cur = water.getFluid();
        if (cur != null && cur.amount > 0 && cur.getFluid() != FluidRegistry.WATER) return;
        int got = 0;
        for (EnumFacing f : EnumFacing.values()) {
            IBlockState s = w.getBlockState(getPos().offset(f));
            if (s.getMaterial() == Material.WATER && s.getBlock() instanceof BlockLiquid
                    && s.getValue(BlockLiquid.LEVEL) == 0) {
                got += BoilerModel.WATER_PER_SOURCE;
            }
        }
        if (got > 0) water.fillInternal(new FluidStack(FluidRegistry.WATER, Math.min(got, room)), true);
    }

    private void pushSteam(World w) {
        for (EnumFacing f : EnumFacing.values()) {
            FluidStack s = steam.getFluid();
            if (s == null || s.amount <= 0) return;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof BoilerTile) continue;
            IFluidHandler h = Caps.fluid(te, f.getOpposite());
            if (h == null) continue;
            int n = ModCompat.fillSteam(h, new FluidStack(ModFluids.CLEAN_STEAM, Math.min(s.amount, BoilerModel.PUSH_PER_TICK)), true);
            if (n > 0) steam.drainInternal(n, true);
        }
    }

    static boolean acceptsWater(Fluid f) {
        return f == FluidRegistry.WATER || f == ModFluids.DEMINERALIZED_WATER;
    }

    /** Entrée : eau (vanilla ou déminéralisée). Sortie : vapeur propre seulement. */
    private final IFluidHandler handler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            IFluidTankProperties[] a = water.getTankProperties(), b = steam.getTankProperties();
            return new IFluidTankProperties[] {a[0], b[0]};
        }

        @Override
        public int fill(FluidStack r, boolean doFill) {
            if (r == null || !acceptsWater(r.getFluid())) return 0;
            FluidStack cur = water.getFluid();
            // eau vanilla et déminéralisée se mélangent : la chaudière ne garde que de l'eau vanilla
            if (cur != null && cur.amount > 0 && cur.getFluid() != FluidRegistry.WATER) return 0;
            return water.fillInternal(new FluidStack(FluidRegistry.WATER, r.amount), doFill);
        }

        @Override
        public FluidStack drain(FluidStack r, boolean doDrain) {
            return r == null || !ModCompat.isCleanSteam(r.getFluid()) ? null : steam.drainInternal(r.amount, doDrain);
        }

        @Override
        public FluidStack drain(int max, boolean doDrain) {
            return steam.drainInternal(max, doDrain);
        }
    };

    @Override
    public boolean hasCapability(Capability<?> cap, EnumFacing facing) {
        return cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY || cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || super.hasCapability(cap, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> cap, EnumFacing facing) {
        if (cap == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) handler;
        if (cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) fuel;
        return super.getCapability(cap, facing);
    }

    public IItemHandler getFuel() { return fuel; }

    /** Valeurs GUI : eau, vapeur, capacités, chauffe restante / max, vapeur produite ce tick. */
    public int[] guiValues() {
        return new int[] {water.getFluidAmount(), water.getCapacity(), steam.getFluidAmount(), steam.getCapacity(),
                burn, burnMax, lastSteam};
    }

    public void dropContents() {
        ItemStack s = fuel.getStackInSlot(0);
        if (s != null) net.minecraft.inventory.InventoryHelper.spawnItemStack(getWorld(),
                getPos().getX() + 0.5, getPos().getY() + 0.5, getPos().getZ() + 0.5, s);
        fuel.setStackInSlot(0, null);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("water", water.writeToNBT(new NBTTagCompound()));
        tag.setTag("steam", steam.writeToNBT(new NBTTagCompound()));
        tag.setTag("fuel", fuel.serializeNBT());
        tag.setInteger("burn", burn);
        tag.setInteger("burnMax", burnMax);
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        water.readFromNBT(tag.getCompoundTag("water"));
        steam.readFromNBT(tag.getCompoundTag("steam"));
        if (tag.hasKey("fuel")) fuel.deserializeNBT(tag.getCompoundTag("fuel"));
        burn = tag.getInteger("burn");
        burnMax = tag.getInteger("burnMax");
    }
}
