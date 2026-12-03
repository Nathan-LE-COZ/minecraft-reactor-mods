package com.newreactors.block;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.EmptyHandler;

/** Port de coque : délègue au contrôleur qui l'a enregistré à la dernière validation. */
public class ReactorPortTile extends TileEntity implements ITickable {

    private BlockPos controller;

    public ReactorPortBlock.Kind getKind() {
        if (getWorld() == null) return null;
        Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof ReactorPortBlock ? ((ReactorPortBlock) b).getKind() : null;
    }

    void setController(BlockPos c) {
        if (c == null ? controller == null : c.equals(controller)) return;
        controller = c;
        markDirty();
    }

    /** Contrôleur relié, si la structure est valide et que ce port en fait partie ; null sinon. */
    public ReactorTile reactor() {
        World w = getWorld();
        if (w == null || controller == null || !w.isBlockLoaded(controller)) return null;
        TileEntity te = w.getTileEntity(controller);
        if (!(te instanceof ReactorTile)) return null;
        ReactorTile r = (ReactorTile) te;
        return r.isValid() && r.hasPort(getPos()) ? r : null;
    }

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote || getKind() != ReactorPortBlock.Kind.STEAM) return;
        ReactorTile r = reactor();
        if (r != null) r.pushSteamFromPort(w, getPos());
    }

    /** Port d'eau : remplissage seulement. Port de vapeur : vidange seulement (pompes d'autres mods). */
    private final IFluidHandler fluid = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            ReactorTile r = reactor();
            if (r == null) return new IFluidTankProperties[0];
            return getKind() == ReactorPortBlock.Kind.WATER ? r.getPortWaterHandler().getTankProperties()
                    : r.getSteamTankProperties();
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            ReactorTile r = reactor();
            if (r == null || getKind() != ReactorPortBlock.Kind.WATER) return 0;
            return r.getPortWaterHandler().fill(resource, doFill);
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            ReactorTile r = reactor();
            if (r == null || resource == null || getKind() != ReactorPortBlock.Kind.STEAM) return null;
            FluidStack d = r.drainSteam(resource.amount, false);
            if (d == null || !d.isFluidEqual(resource)) return null;
            return r.drainSteam(resource.amount, doDrain);
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            ReactorTile r = reactor();
            if (r == null || getKind() != ReactorPortBlock.Kind.STEAM) return null;
            return r.drainSteam(maxDrain, doDrain);
        }
    };

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        ReactorPortBlock.Kind k = getKind();
        if (k == ReactorPortBlock.Kind.ACCESS) {
            if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return true;
        } else if (k != null && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return true;
        }
        return super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        ReactorPortBlock.Kind k = getKind();
        if (k == ReactorPortBlock.Kind.ACCESS && capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            ReactorTile r = reactor();
            IItemHandler h = r == null ? EmptyHandler.INSTANCE : r.getFuelHandler();
            return (T) h;
        }
        if (k != null && k != ReactorPortBlock.Kind.ACCESS && capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return (T) fluid;
        }
        return super.getCapability(capability, facing);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (controller != null) tag.setLong("controller", controller.toLong());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        controller = tag.hasKey("controller") ? BlockPos.fromLong(tag.getLong("controller")) : null;
    }
}
