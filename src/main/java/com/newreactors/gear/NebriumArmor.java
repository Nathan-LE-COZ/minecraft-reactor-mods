package com.newreactors.gear;

import com.newreactors.core.NewReactors;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/** Pièce d'armure booster en Nébrium : effet propre à la pièce, bonus de set à 4/4 (NebriumBonus). */
public class NebriumArmor extends ItemArmor {

    /** Ordre NebriumBonus : casque, plastron, jambières, bottes. */
    private static final EntityEquipmentSlot[] SLOTS = {
            EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET};

    public NebriumArmor(String name, EntityEquipmentSlot slot) {
        super(NebriumGear.ARMOR, 0, slot);
        setUnlocalizedName(NewReactors.MODID + "." + name);
        setCreativeTab(NewReactors.TAB);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
        return NewReactors.MODID + ":textures/models/armor/nebrium_layer_" + (slot == EntityEquipmentSlot.LEGS ? 2 : 1) + ".png";
    }

    private static boolean[] worn(EntityPlayer p) {
        boolean[] w = new boolean[4];
        for (int i = 0; i < 4; i++) {
            ItemStack s = p.getItemStackFromSlot(SLOTS[i]);
            w[i] = s != null && s.getItem() instanceof NebriumArmor;
        }
        return w;
    }

    /** Appelé pour chaque pièce portée : seul le casque (ou la 1re pièce portée) applique les effets, une fois par tick. */
    @Override
    public void onArmorTick(World world, EntityPlayer player, ItemStack stack) {
        if (world.isRemote) return;
        boolean[] w = worn(player);
        int first = 0;
        while (first < 4 && !w[first]) first++;
        if (first >= 4 || armorType != SLOTS[first]) return;
        for (NebriumBonus.Effect e : NebriumBonus.effects(w)) {
            Potion potion = Potion.getPotionFromResourceLocation(e.potion);
            if (potion == null) continue;
            PotionEffect cur = player.getActivePotionEffect(potion);
            if (cur != null && cur.getAmplifier() > e.amplifier) continue;       // ne pas écraser un effet plus fort
            if (cur != null && cur.getAmplifier() == e.amplifier && cur.getDuration() > NebriumBonus.REFRESH_BELOW) continue;
            player.addPotionEffect(new PotionEffect(potion, NebriumBonus.DURATION, e.amplifier, true, false));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        int i = 0;
        while (i < 4 && SLOTS[i] != armorType) i++;
        tooltip.add(I18n.format("tooltip.newreactors.nebrium_armor", I18n.format("effect.newreactors." + NebriumBonus.PIECE_KEY[i])));
        int n = 0;
        if (player != null) for (boolean b : worn(player)) if (b) n++;
        tooltip.add(I18n.format("tooltip.newreactors.nebrium_set", n));
    }
}
