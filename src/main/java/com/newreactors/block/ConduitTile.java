package com.newreactors.block;

import net.minecraft.item.ItemStack;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import com.newreactors.sim.power.EnergyRoute;
import com.newreactors.sim.power.EnergyRoute.Node;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.FluidTankProperties;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Conduit sans stock : ce qui entre par une face est livré tout de suite aux blocs raccordés au réseau
 * (les blocs non-conduits voisins du réseau), sauf celui d'où ça vient. Énergie : règles de chaîne
 * {@link EnergyRoute}. Fluides : chaque fluide va aux blocs qui l'acceptent (un réseau peut en porter plusieurs) ;
 * le tuyau en acier refuse le Nébrium ({@link com.newreactors.sim.fluid.FluidTransport}).
 */
public class ConduitTile extends TileEntity {

    /** Taille max d'un réseau (nombre de conduits parcourus). */
    public static final int MAX_NETWORK = 2048;
    /** Capacité affichée aux autres mods (le conduit ne stocke rien). */
    private static final int NOMINAL = 1_000_000;

    /** Révision par monde : incrémentée à chaque pose / casse / changement de voisin d'un conduit. */
    private static final Map<World, long[]> REVISION = Collections.synchronizedMap(new WeakHashMap<World, long[]>());
    /** Garde contre la réentrance (une livraison qui retomberait dans un réseau). */
    private static int depth;

    private List<Endpoint> endpoints = Collections.emptyList();
    private long cachedRevision = -1;
    private int roundRobin;

    /** Bloc raccordé au réseau, vu depuis {@code side} (face du bloc tournée vers le conduit). */
    private static final class Endpoint {
        final BlockPos pos;
        final EnumFacing side;
        Endpoint(BlockPos pos, EnumFacing side) { this.pos = pos; this.side = side; }
    }

    public static void invalidate(World w) {
        if (w == null) return;
        synchronized (REVISION) {
            long[] r = REVISION.get(w);
            if (r == null) REVISION.put(w, new long[] {1});
            else r[0]++;
        }
    }

    private static long revision(World w) {
        synchronized (REVISION) {
            long[] r = REVISION.get(w);
            return r == null ? 0 : r[0];
        }
    }

    public ConduitBlock.Kind getKind() {
        if (getWorld() == null) return null;
        Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof ConduitBlock ? ((ConduitBlock) b).getKind() : null;
    }

    /** Blocs raccordés au réseau de ce conduit (parcours en largeur, mis en cache jusqu'au prochain changement). */
    private List<Endpoint> endpoints() {
        World w = getWorld();
        long rev = revision(w);
        if (rev == cachedRevision) return endpoints;
        ConduitBlock.Kind kind = getKind();
        List<Endpoint> out = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Set<String> seenEnd = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(getPos());
        while (!queue.isEmpty() && seen.size() < MAX_NETWORK) {
            BlockPos p = queue.poll();
            if (!seen.add(p)) continue;
            for (EnumFacing f : EnumFacing.values()) {
                BlockPos n = p.offset(f);
                if (!w.isBlockLoaded(n)) continue;
                Block b = w.getBlockState(n).getBlock();
                if (b instanceof ConduitBlock) {
                    if (((ConduitBlock) b).getKind() == kind && !seen.contains(n)) queue.add(n);
                    continue;
                }
                if (w.getTileEntity(n) == null) continue;
                EnumFacing side = f.getOpposite();
                if (seenEnd.add(n.toLong() + ":" + side.ordinal())) out.add(new Endpoint(n, side));
            }
        }
        endpoints = out;
        cachedRevision = rev;
        return out;
    }

    // ---- Énergie ------------------------------------------------------------

    private int routeEnergy(EnumFacing from, int amount, boolean simulate) {
        World w = getWorld();
        ConduitBlock.Kind kind = getKind();
        if (w == null || w.isRemote || kind == null || kind.node == null || amount <= 0 || depth > 0) return 0;
        BlockPos srcPos = from == null ? null : getPos().offset(from);
        Node source = srcPos == null ? Node.CONSUMER : EnergyNodes.classify(w.getTileEntity(srcPos));
        if (!EnergyRoute.canFeed(source, kind.node)) return 0;
        List<Endpoint> list = endpoints();
        if (list.isEmpty()) return 0;
        int sent = 0;
        depth++;
        try {
            int start = roundRobin++ % list.size();
            for (int i = 0; i < list.size() && sent < amount; i++) {
                Endpoint e = list.get((start + i) % list.size());
                if (e.pos.equals(srcPos)) continue;
                TileEntity te = w.getTileEntity(e.pos);
                if (te == null || !EnergyRoute.canDeliver(source, kind.node, EnergyNodes.classify(te))) continue;
                if (!te.hasCapability(CapabilityEnergy.ENERGY, e.side)) continue;
                IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, e.side);
                if (target != null) sent += target.receiveEnergy(amount - sent, simulate);
            }
        } finally {
            depth--;
        }
        return sent;
    }

    private final class EnergyFace implements IEnergyStorage {
        private final EnumFacing side;
        EnergyFace(EnumFacing side) { this.side = side; }
        @Override public int receiveEnergy(int maxReceive, boolean simulate) { return routeEnergy(side, maxReceive, simulate); }
        @Override public int extractEnergy(int maxExtract, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return 0; }
        @Override public int getMaxEnergyStored() { return NOMINAL; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    }

    // ---- Fluides ------------------------------------------------------------

    private int routeFluid(EnumFacing from, FluidStack resource, boolean doFill) {
        World w = getWorld();
        if (w == null || w.isRemote || resource == null || resource.amount <= 0 || depth > 0) return 0;
        ConduitBlock.Kind kind = getKind();
        if (kind == null || !com.newreactors.sim.fluid.FluidTransport.accepts(kind.carrier(),
                resource.getFluid() == null ? null : resource.getFluid().getName())) return 0;
        BlockPos srcPos = from == null ? null : getPos().offset(from);
        List<Endpoint> list = endpoints();
        if (list.isEmpty()) return 0;
        int sent = 0;
        depth++;
        try {
            int start = roundRobin++ % list.size();
            for (int i = 0; i < list.size() && sent < resource.amount; i++) {
                Endpoint e = list.get((start + i) % list.size());
                if (e.pos.equals(srcPos)) continue;
                TileEntity te = w.getTileEntity(e.pos);
                if (te instanceof FluidTankTile && FluidTankTile.sidePush) continue;
                if (te == null || !te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, e.side)) continue;
                IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, e.side);
                if (h == null) continue;
                FluidStack part = resource.copy();
                part.amount = resource.amount - sent;
                sent += com.newreactors.core.ModCompat.fillSteam(h, part, doFill);
            }
        } finally {
            depth--;
        }
        return sent;
    }

    private final class FluidFace implements IFluidHandler {
        private final EnumFacing side;
        FluidFace(EnumFacing side) { this.side = side; }
        @Override public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[] {new FluidTankProperties(null, NOMINAL, true, false)};
        }
        @Override public int fill(FluidStack resource, boolean doFill) { return routeFluid(side, resource, doFill); }
        @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }
        @Override public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    }

    // ---- Objets ------------------------------------------------------------

    /** Livre l'objet au premier inventaire du réseau qui l'accepte (tourniquet) ; renvoie le reste. */
    private ItemStack routeItem(EnumFacing from, ItemStack stack, boolean simulate) {
        World w = getWorld();
        if (w == null || w.isRemote || stack == null || stack.stackSize <= 0 || depth > 0) return stack;
        BlockPos srcPos = from == null ? null : getPos().offset(from);
        List<Endpoint> list = endpoints();
        if (list.isEmpty()) return stack;
        ItemStack rest = stack;
        depth++;
        try {
            int start = Math.floorMod(simulate ? roundRobin : roundRobin++, list.size());
            for (int i = 0; i < list.size() && rest != null; i++) {
                Endpoint e = list.get((start + i) % list.size());
                if (e.pos.equals(srcPos)) continue;
                TileEntity te = w.getTileEntity(e.pos);
                if (te == null || te instanceof ItemExtractorTile
                        || !te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, e.side)) continue;
                IItemHandler h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, e.side);
                if (h != null) rest = ItemHandlerHelper.insertItem(h, rest, simulate);
            }
        } finally {
            depth--;
        }
        return rest;
    }

    /** Face d'entrée d'objets : un emplacement virtuel toujours vide, rien ne se retire. */
    private final class ItemFace implements IItemHandler {
        private final EnumFacing side;
        ItemFace(EnumFacing side) { this.side = side; }
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) { return null; }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return routeItem(side, stack, simulate); }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return null; }
    }

    private final ItemFace[] itemFaces = new ItemFace[7];
    private final EnergyFace[] energyFaces = new EnergyFace[7];
    private final FluidFace[] fluidFaces = new FluidFace[7];

    {
        for (EnumFacing f : EnumFacing.values()) {
            energyFaces[f.ordinal()] = new EnergyFace(f);
            fluidFaces[f.ordinal()] = new FluidFace(f);
            itemFaces[f.ordinal()] = new ItemFace(f);
        }
        itemFaces[6] = new ItemFace(null);
        energyFaces[6] = new EnergyFace(null);
        fluidFaces[6] = new FluidFace(null);
    }

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        ConduitBlock.Kind k = getKind();
        if (k != null && k.isFluid() && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return true;
        if (k != null && k.node != null && capability == CapabilityEnergy.ENERGY) return true;
        if (k == ConduitBlock.Kind.ITEM && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return true;
        return super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        int i = facing == null ? 6 : facing.ordinal();
        ConduitBlock.Kind k = getKind();
        if (k != null && k.isFluid() && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) fluidFaces[i];
        if (k != null && k.node != null && capability == CapabilityEnergy.ENERGY) return (T) energyFaces[i];
        if (k == ConduitBlock.Kind.ITEM && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) itemFaces[i];
        return super.getCapability(capability, facing);
    }
}
