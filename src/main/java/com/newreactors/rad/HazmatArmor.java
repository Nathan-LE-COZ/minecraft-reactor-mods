package com.newreactors.rad;

import com.newreactors.core.NewReactors;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Pièce NRBC : protection physique (fer) + blindage radiation quand les 4 pièces sont portées. */
public class HazmatArmor extends ItemArmor {

    public HazmatArmor(String name, EntityEquipmentSlot slot) {
        super(ArmorMaterial.IRON, 0, slot);
        setUnlocalizedName("newreactors." + name);
        setCreativeTab(NewReactors.TAB);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return NewReactors.MODID + ":textures/models/armor/hazmat_layer_" + (slot == EntityEquipmentSlot.LEGS ? 2 : 1) + ".png";
    }
}
