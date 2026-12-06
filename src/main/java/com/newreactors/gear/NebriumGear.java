package com.newreactors.gear;

import com.newreactors.core.NewReactors;
import com.newreactors.init.ModItems;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/**
 * Matériaux Nébrium : outils niveau 4 (au-dessus du diamant), armure plus solide que le diamant.
 * Valeurs à équilibrer en jeu.
 */
public final class NebriumGear {

    /** Niveau 4, 3000 utilisations, vitesse 16 (diamant 8), +6 dégâts (diamant 3), enchantabilité 18. */
    public static final Item.ToolMaterial TOOL = EnumHelper.addToolMaterial("NEWREACTORS_NEBRIUM", 4, 3000, 16.0f, 6.0f, 18);
    /** Durabilité ×50, protections bottes/jambières/plastron/casque 4/7/9/4 (diamant 3/6/8/3), robustesse 4. */
    public static final ItemArmor.ArmorMaterial ARMOR = EnumHelper.addArmorMaterial("NEWREACTORS_NEBRIUM",
            NewReactors.MODID + ":nebrium", 50, new int[] {4, 7, 9, 4}, 18, SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND, 4.0f);

    private NebriumGear() {}

    private static void repairWithIngot() {
        if (ModItems.NEBRIUM_INGOT == null) return;
        if (TOOL.getRepairItemStack() == null) TOOL.setRepairItem(new ItemStack(ModItems.NEBRIUM_INGOT));
        ARMOR.customCraftingMaterial = ModItems.NEBRIUM_INGOT;
    }

    /** Outil selon le suffixe du nom : pickaxe, axe, shovel, sword, hoe. */
    public static Item tool(String name) {
        repairWithIngot();
        Item item;
        if (name.endsWith("_pickaxe")) item = new Pickaxe();
        else if (name.endsWith("_axe")) item = new Axe();
        else if (name.endsWith("_shovel")) item = new Shovel();
        else if (name.endsWith("_sword")) item = new Sword();
        else item = new Hoe();
        item.setUnlocalizedName(NewReactors.MODID + "." + name);
        item.setCreativeTab(NewReactors.TAB);
        return item;
    }

    @SideOnly(Side.CLIENT)
    static void toolTip(List<String> tooltip) {
        tooltip.add(I18n.format("tooltip.newreactors.nebrium_tool"));
    }

    static final class Pickaxe extends ItemPickaxe {
        Pickaxe() { super(TOOL); }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, EntityPlayer p, List<String> t, boolean a) { toolTip(t); }
    }

    static final class Axe extends ItemAxe {
        Axe() { super(TOOL, 12.0f, -3.0f); }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, EntityPlayer p, List<String> t, boolean a) { toolTip(t); }
    }

    static final class Shovel extends ItemSpade {
        Shovel() { super(TOOL); }
        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, EntityPlayer p, List<String> t, boolean a) { toolTip(t); }
    }

    static final class Hoe extends ItemHoe {
        Hoe() { super(TOOL); }
    }

    /** Épée : enflamme la cible 4 s (Nébrium à haute capacité thermique). */
    static final class Sword extends ItemSword {
        Sword() { super(TOOL); }

        @Override
        public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
            target.setFire(4);
            return super.hitEntity(stack, target, attacker);
        }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack s, EntityPlayer p, List<String> t, boolean a) {
            t.add(I18n.format("tooltip.newreactors.nebrium_sword"));
        }
    }
}
