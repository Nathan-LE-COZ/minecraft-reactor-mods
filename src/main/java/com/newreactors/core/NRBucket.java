package com.newreactors.core;

import com.newreactors.material.MaterialNBT;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.fluids.BlockFluidBase;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Seau plein d'un fluide du mod, compatible Forge :
 * - capability fluide propre (le {@code FluidBucketWrapper} vanilla ne connaît que eau, lave, lait et seau universel,
 *   et un {@code ItemBucket} nu passe par le FluidContainerRegistry) : FluidUtil, distributeurs, réservoirs et tuyaux
 *   des autres mods voient le contenu et peuvent le vider (le seau redevient un seau vide) ;
 * - seau vide vanilla sur une source posée : {@link #onFillBucket} la ramasse (le seau vanilla ne gère que l'eau et la lave).
 * Les données matière (NBT, enrichissement UF6) suivent le seau.
 */
public class NRBucket extends ItemBucket {

    private final Fluid fluid;

    public NRBucket(Block fluidBlock, Fluid fluid) {
        super(fluidBlock);
        this.fluid = fluid;
        setContainerItem(Items.BUCKET);
    }

    public Fluid getFluid() { return fluid; }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, NBTTagCompound nbt) {
        return new FluidBucketWrapper(stack) {
            @Override
            public FluidStack getFluid() {
                if (!(container.getItem() instanceof NRBucket)) return super.getFluid();
                FluidStack fs = new FluidStack(((NRBucket) container.getItem()).fluid, Fluid.BUCKET_VOLUME);
                if (container.hasTagCompound() && container.getTagCompound().hasKey(MaterialNBT.KEY)) {
                    fs.tag = container.getTagCompound().copy();
                }
                return fs;
            }
        };
    }

    /** Seau vide vanilla visé sur une source d'un fluide du mod : la ramasse dans le seau du mod. */
    public static final class PickUp {
        @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.HIGH)
        public void onFillBucket(FillBucketEvent e) {
            if (e.getResult() != Event.Result.DEFAULT) return;
            ItemStack held = e.getEmptyBucket();
            RayTraceResult t = e.getTarget();
            if (held == null || held.getItem() != Items.BUCKET || t == null || t.typeOfHit != RayTraceResult.Type.BLOCK) return;
            World w = e.getWorld();
            BlockPos pos = t.getBlockPos();
            IBlockState s = w.getBlockState(pos);
            if (!(s.getBlock() instanceof BlockFluidBase) || s.getValue(BlockFluidBase.LEVEL) != 0) return;
            Fluid f = ((BlockFluidBase) s.getBlock()).getFluid();
            ItemStack filled = BucketHelper.bucketOf(f);
            if (filled == null || !(filled.getItem() instanceof NRBucket)) return;
            if (!w.isBlockModifiable(e.getEntityPlayer(), pos)) return;
            w.setBlockToAir(pos);
            e.setFilledBucket(filled);
            e.setResult(Event.Result.ALLOW);
        }
    }
}
