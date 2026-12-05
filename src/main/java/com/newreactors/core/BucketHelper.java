package com.newreactors.core;

import com.newreactors.material.MaterialNBT;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;

/**
 * Clic droit avec un seau sur un bloc à réservoir (machines, contrôleur).
 * Seau plein (mod ou eau) -> remplit l'entrée ; seau vide -> vide la sortie. Les données matière (NBT)
 * du fluide suivent le seau, pour ne pas perdre l'enrichissement de l'UF6 en le transvasant.
 * Autres conteneurs (seau universel, réservoirs d'autres mods) : FluidUtil de Forge.
 */
public final class BucketHelper {

    private static final int BUCKET_MB = 1000;
    private static final String SUFFIX = "_bucket";

    private BucketHelper() {}

    /** @return true si l'objet tenu est un conteneur de fluide (le GUI ne s'ouvre pas). */
    public static boolean interact(World w, BlockPos pos, EntityPlayer p, EnumHand hand, ItemStack held, EnumFacing side) {
        if (held == null) return false;
        Fluid full = fluidOf(held.getItem());
        boolean empty = held.getItem() == Items.BUCKET;
        boolean other = full == null && !empty && FluidUtil.getFluidHandler(held) != null;
        if (full == null && !empty && !other) return false;
        if (w.isRemote) return true;

        TileEntity te = w.getTileEntity(pos);
        if (te == null || !te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side)) return false;
        IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, side);
        if (h == null) return false;

        if (full != null) {
            FluidStack fs = new FluidStack(full, BUCKET_MB);
            if (held.hasTagCompound() && held.getTagCompound().hasKey(MaterialNBT.KEY)) fs.tag = held.getTagCompound().copy();
            if (h.fill(fs, false) == BUCKET_MB) {
                h.fill(fs, true);
                if (!p.capabilities.isCreativeMode) p.setHeldItem(hand, new ItemStack(Items.BUCKET));
                w.playSound(null, pos, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 1f, 1f);
            } else {
                // refus explicite : fluide non accepté ici, ou réservoir plein
                p.addChatMessage(new net.minecraft.util.text.TextComponentTranslation("msg.newreactors.fluid_refused",
                        new net.minecraft.util.text.TextComponentTranslation(full.getUnlocalizedName())));
            }
            return true;
        }
        if (empty) {
            FluidStack sim = h.drain(BUCKET_MB, false);
            if (sim == null || sim.amount < BUCKET_MB) return true;
            ItemStack filled = bucketOf(sim.getFluid());
            if (filled == null) {
                // fluide d'un autre mod (lait, seau universel…) : Forge s'en charge
                FluidUtil.interactWithFluidHandler(held, h, p);
                return true;
            }
            FluidStack got = h.drain(BUCKET_MB, true);
            if (got != null && got.tag != null) filled.setTagCompound((NBTTagCompound) got.tag.copy());
            w.playSound(null, pos, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.BLOCKS, 1f, 1f);
            if (p.capabilities.isCreativeMode) {
                if (!p.inventory.addItemStackToInventory(filled)) p.dropItem(filled, false);
            } else if (held.stackSize == 1) {
                p.setHeldItem(hand, filled);
            } else {
                held.stackSize--;
                if (!p.inventory.addItemStackToInventory(filled)) p.dropItem(filled, false);
            }
            return true;
        }
        FluidUtil.interactWithFluidHandler(held, h, p);
        return true;
    }

    /** Fluide d'un seau plein (seaux du mod, eau, lave), null sinon. */
    private static Fluid fluidOf(Item item) {
        if (item == Items.WATER_BUCKET) return FluidRegistry.WATER;
        if (item == Items.LAVA_BUCKET) return FluidRegistry.LAVA;
        if (item.getRegistryName() == null || !NewReactors.MODID.equals(item.getRegistryName().getResourceDomain())) return null;
        String path = item.getRegistryName().getResourcePath();
        return path.endsWith(SUFFIX) ? FluidRegistry.getFluid(path.substring(0, path.length() - SUFFIX.length())) : null;
    }

    /** Seau plein correspondant à un fluide (eau, lave ou fluide du mod), null si aucun. */
    public static ItemStack bucketOf(Fluid f) {
        if (f == FluidRegistry.WATER) return new ItemStack(Items.WATER_BUCKET);
        if (f == FluidRegistry.LAVA) return new ItemStack(Items.LAVA_BUCKET);
        Item b = Item.getByNameOrId(NewReactors.MODID + ":" + f.getName() + SUFFIX);
        return b == null ? null : new ItemStack(b);
    }
}
