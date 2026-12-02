package com.newreactors.rad;

import com.newreactors.init.ModItems;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.material.MaterialData;
import com.newreactors.sim.rad.RadiationModel;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Dose du joueur : calcul toutes les secondes à partir de l'inventaire et de l'équipement. */
public class RadiationHandler {

    public static final String DOSE_KEY = "nr_dose";
    public static final String IODINE_KEY = "nr_iodine";
    /** Durée de la protection iodure : 20 minutes. */
    public static final int IODINE_TICKS = 24000;
    private static final int PERIOD = 20;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.worldObj.isRemote) return;
        EntityPlayer p = e.player;
        if (p.ticksExisted % PERIOD != 0) return;

        NBTTagCompound data = data(p);
        int iodineLeft = data.getInteger(IODINE_KEY);
        boolean iodine = iodineLeft > 0;
        data.setInteger(IODINE_KEY, Math.max(0, iodineLeft - PERIOD));

        double rate = totalRate(p);
        double dose = data.getDouble(DOSE_KEY)
                + RadiationModel.exposure(rate, wearingHazmat(p), iodine, PERIOD / 20.0)
                - RadiationModel.RECOVERY_PER_MINUTE * PERIOD / 1200.0;
        dose = Math.max(0, dose);
        data.setDouble(DOSE_KEY, dose);

        int level = RadiationModel.sicknessLevel(dose);
        if (level >= 1) p.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation("nausea"), 200, 0));
        if (level >= 2) p.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation("wither"), 100, 0));
    }

    // ---- Helpers statiques (utilisés aussi par les outils) ------------------

    public static NBTTagCompound data(EntityPlayer p) {
        NBTTagCompound root = p.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (!p.getEntityData().hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            p.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, root);
        }
        return root;
    }

    public static double dose(EntityPlayer p) {
        return data(p).getDouble(DOSE_KEY);
    }

    /** Débit total reçu : inventaire + zones de contamination (mSv/h). Utilisé aussi par le compteur Geiger. */
    public static double totalRate(EntityPlayer p) {
        return inventoryRate(p) + ContaminationZones.rateAt(p.worldObj, p.worldObj.provider.getDimension(), p.posX, p.posY, p.posZ);
    }

    /** Somme des débits des stacks distincts de l'inventaire (mSv/h). */
    public static double inventoryRate(EntityPlayer p) {
        double sum = 0;
        for (ItemStack s : p.inventory.mainInventory) {
            sum += itemRate(s);
        }
        return sum;
    }

    /** Débit d'un stack (mSv/h). 0 si le stack n'est pas radioactif. */
    public static double itemRate(ItemStack s) {
        if (s == null) return 0;
        Item i = s.getItem();
        MaterialData m = MaterialNBT.get(s);
        if (i == ModItems.VITRIFIED_WASTE) return 200.0;
        if (i == ModItems.CORIUM) return 150.0;
        if (i == ModItems.PU239_OXIDE_POWDER) return 50.0;
        if (i == ModItems.SPENT_FUEL_HOT) return 5.0 * RadiationModel.fuelRate(m.getBurnup(), m.getEnrichment());
        if (i == ModItems.SPENT_FUEL_COOLED) return RadiationModel.fuelRate(m.getBurnup(), m.getEnrichment());
        if (i == ModItems.UO2_FUEL_ASSEMBLY || i == ModItems.MOX_FUEL_ASSEMBLY) {
            return 0.2 * RadiationModel.fuelRate(m.getBurnup(), m.getEnrichment());
        }
        if (i == ModItems.REPROCESSED_URANIUM_INGOT || i == ModItems.DEPLETED_URANIUM_INGOT) return 2.0;
        if (i == ModItems.UO2_PELLET || i == ModItems.MOX_PELLET || i == ModItems.UO2_POWDER) return 0.5;
        return 0;
    }

    public static boolean wearingHazmat(EntityPlayer p) {
        for (ItemStack s : p.inventory.armorInventory) {
            if (s == null || !(s.getItem() instanceof HazmatArmor)) return false;
        }
        return true;
    }
}
