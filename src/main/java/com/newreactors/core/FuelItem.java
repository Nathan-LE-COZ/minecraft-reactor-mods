package com.newreactors.core;

import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.material.MaterialData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.client.resources.I18n;

import javax.annotation.Nullable;
import java.util.List;

/** Assemblage combustible : porte ses données matière en NBT (enrichissement, pureté, burnup). */
public class FuelItem extends NRItem {
    public FuelItem(String name) {
        super(name);
        setMaxStackSize(1);
    }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable EntityPlayer player, List<String> tooltip, boolean advanced) {
        MaterialData m = MaterialNBT.get(stack);
        tooltip.add(I18n.format("tooltip.newreactors.enrichment", String.format("%.2f", m.getEnrichment())));
        tooltip.add(I18n.format("tooltip.newreactors.purity", String.format("%.2f", m.getPurity() * 100.0)));
        tooltip.add(I18n.format("tooltip.newreactors.burnup", String.format("%.1f", m.getBurnup())));
    }
}
