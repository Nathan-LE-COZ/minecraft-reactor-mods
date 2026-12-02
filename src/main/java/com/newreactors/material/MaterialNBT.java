package com.newreactors.material;

import com.newreactors.sim.material.MaterialData;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Sérialisation de MaterialData en NBT (1.10.2 : pas de DataComponents).
 * Données stockées dans stack.getTagCompound().getCompoundTag("NRMaterial").
 */
public final class MaterialNBT {

    public static final String KEY = "NRMaterial";

    private MaterialNBT() {}

    public static MaterialData read(NBTTagCompound root) {
        if (root == null || !root.hasKey(KEY)) {
            return MaterialData.natural();
        }
        NBTTagCompound t = root.getCompoundTag(KEY);
        return new MaterialData(
                t.getDouble("purity"),
                t.getDouble("enrichment"),
                t.getDouble("burnup"),
                t.getDouble("radioactivity"),
                t.getDouble("temperature"),
                t.getDouble("pressure"));
    }

    public static void write(NBTTagCompound root, MaterialData m) {
        NBTTagCompound t = new NBTTagCompound();
        t.setDouble("purity", m.getPurity());
        t.setDouble("enrichment", m.getEnrichment());
        t.setDouble("burnup", m.getBurnup());
        t.setDouble("radioactivity", m.getRadioactivity());
        t.setDouble("temperature", m.getTemperature());
        t.setDouble("pressure", m.getPressure());
        root.setTag(KEY, t);
    }

    public static MaterialData get(ItemStack stack) {
        return read(stack.getTagCompound());
    }

    public static void set(ItemStack stack, MaterialData m) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        write(stack.getTagCompound(), m);
    }
}
