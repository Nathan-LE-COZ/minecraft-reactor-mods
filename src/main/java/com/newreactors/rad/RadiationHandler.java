package com.newreactors.rad;

import com.newreactors.init.ModItems;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.material.MaterialData;
import com.newreactors.sim.rad.RadiationModel;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Dose du joueur : calcul toutes les secondes à partir de l'inventaire et de l'équipement. */
public class RadiationHandler {

    public static final String DOSE_KEY = "nr_dose";
    public static final String IODINE_KEY = "nr_iodine";
    /** Niveau de mal des rayons à la seconde précédente (pour prévenir le joueur une fois). */
    public static final String SICK_KEY = "nr_sick";
    /** Durée de la protection iodure : 20 minutes. */
    public static final int IODINE_TICKS = 24000;
    private static final int PERIOD = 20;
    /** Débit (mSv/h) de la dernière seconde, par joueur : sert au crépitement du Geiger à chaque tick. */
    private final java.util.Map<EntityPlayer, Double> lastRate = new java.util.WeakHashMap<>();
    /** Bruit de fond du Geiger (clics par tick) et clics par tick ajoutés par mSv/h. */
    static final double GEIGER_BACKGROUND = 0.02;
    static final double GEIGER_PER_MSV_H = 0.015;

    /** Probabilité d'au moins un clic pendant un tick (processus de Poisson), plafonnée à 1. */
    static double geigerClickChance(double rateMsvH) {
        return 1.0 - Math.exp(-(GEIGER_BACKGROUND + GEIGER_PER_MSV_H * Math.max(0, rateMsvH)));
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.player.worldObj.isRemote) return;
        EntityPlayer p = e.player;
        if (holdsGeiger(p) && p.worldObj.rand.nextDouble() < geigerClickChance(lastRate.getOrDefault(p, 0.0))) {
            p.worldObj.playSound(null, p.posX, p.posY, p.posZ, com.newreactors.init.ModSounds.GEIGER_CLICK,
                    net.minecraft.util.SoundCategory.PLAYERS, 0.5f, 0.9f + 0.2f * p.worldObj.rand.nextFloat());
        }
        if (p.ticksExisted % PERIOD != 0) return;

        NBTTagCompound data = data(p);
        int iodineLeft = data.getInteger(IODINE_KEY);
        boolean iodine = iodineLeft > 0;
        data.setInteger(IODINE_KEY, Math.max(0, iodineLeft - PERIOD));

        double rate = totalRate(p);
        lastRate.put(p, rate);
        int pieces = hazmatPieces(p);
        boolean hazmat = pieces == 4;
        ItemStack hepaF = hazmat && rate > 0 ? findFilter(p, FilterItem.Kind.HEPA) : null;
        ItemStack iodF = !iodine && rate > 0 ? findFilter(p, FilterItem.Kind.IODINE) : null;
        if (hepaF != null) wear(p, hepaF);
        if (iodF != null) { wear(p, iodF); iodine = true; }
        double dose = RadiationModel.clampDose(data.getDouble(DOSE_KEY));
        dose = RadiationModel.clampDose(dose - RadiationModel.recovery(dose, PERIOD / 20.0)
                + RadiationModel.exposure(rate, pieces, hepaF != null, iodine, PERIOD / 20.0));
        data.setDouble(DOSE_KEY, dose);

        int level = RadiationModel.sicknessLevel(dose);
        int prev = data.getInteger(SICK_KEY);
        data.setInteger(SICK_KEY, level);
        if (level > prev) {
            // prévient le joueur de la cause : dose, débit, source principale, tenue, HEPA
            p.addChatMessage(new TextComponentTranslation("msg.newreactors.irradiated",
                    String.format("%.0f", dose), String.format("%.1f", rate), mainSource(p), pieces,
                    new TextComponentTranslation(hepaF != null ? "msg.newreactors.hepa_on" : "msg.newreactors.hepa_off")));
        }
        if (level >= 1 && p instanceof EntityPlayerMP) {
            // barre d'action : dose, débit, source, temps de récupération (sans exposition)
            ((EntityPlayerMP) p).connection.sendPacket(new SPacketChat(new TextComponentTranslation(
                    "msg.newreactors.sick_status", String.format("%.0f", dose), String.format("%.1f", rate), mainSource(p),
                    String.format("%.0f", Math.ceil(RadiationModel.minutesToRecover(dose)))), (byte) 2));
        }
        if (level >= 1) p.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation("nausea"), 200, 0));
        if (level >= 2) p.addPotionEffect(new PotionEffect(Potion.getPotionFromResourceLocation("wither"), 100, 0));
    }

    /** Mort : la dose repart de zéro (les données « persisted » sont sinon copiées dans le nouveau joueur). */
    @SubscribeEvent
    public void onClone(PlayerEvent.Clone e) {
        if (!e.isWasDeath()) return;
        NBTTagCompound data = data(e.getEntityPlayer());
        data.setDouble(DOSE_KEY, 0);
        data.setInteger(SICK_KEY, 0);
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
        return inventoryRate(p) + ContaminationZones.rateAt(p.worldObj, p.worldObj.provider.getDimension(), p.posX, p.posY, p.posZ)
                + blockRate(p);
    }

    /** Débit des blocs radioactifs (terre contaminée, trinitite) dans un cube de ±4 blocs autour du joueur. */
    public static double blockRate(EntityPlayer p) {
        int r = com.newreactors.sim.rad.FalloutModel.SCAN_RADIUS;
        double x = p.posX, y = p.posY + 0.5, z = p.posZ;
        net.minecraft.util.math.BlockPos.MutableBlockPos mp = new net.minecraft.util.math.BlockPos.MutableBlockPos();
        int bx = (int) Math.floor(x), by = (int) Math.floor(y), bz = (int) Math.floor(z);
        double sum = 0;
        for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) {
            mp.setPos(bx + dx, by + dy, bz + dz);
            net.minecraft.block.Block b = p.worldObj.getBlockState(mp).getBlock();
            if (!(b instanceof com.newreactors.block.RadioactiveBlock)) continue;
            double ex = mp.getX() + 0.5 - x, ey = mp.getY() + 0.5 - y, ez = mp.getZ() + 0.5 - z;
            sum += com.newreactors.sim.rad.FalloutModel.blockRate(
                    ((com.newreactors.block.RadioactiveBlock) b).getContactRate(), ex * ex + ey * ey + ez * ez);
        }
        return sum;
    }

    /** Nom de la source qui irradie le plus le joueur : stack de l'inventaire ou zone de contamination. */
    public static ITextComponent mainSource(EntityPlayer p) {
        ItemStack best = null;
        double bestRate = 0;
        for (ItemStack s : p.inventory.mainInventory) {
            double r = itemRate(s);
            if (r > bestRate) { bestRate = r; best = s; }
        }
        double zone = ContaminationZones.rateAt(p.worldObj, p.worldObj.provider.getDimension(), p.posX, p.posY, p.posZ);
        double ground = blockRate(p);
        if (ground > bestRate && ground >= zone) return new TextComponentTranslation("msg.newreactors.source_fallout");
        if (zone > bestRate) return new TextComponentTranslation("msg.newreactors.source_zone");
        if (best == null) return new TextComponentTranslation("msg.newreactors.source_none");
        return new TextComponentTranslation(best.getUnlocalizedName() + ".name");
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

    /** Première cartouche utilisable du type demandé dans l'inventaire (null si aucune). */
    public static ItemStack findFilter(EntityPlayer p, FilterItem.Kind kind) {
        for (ItemStack s : p.inventory.mainInventory) {
            if (s != null && s.getItem() instanceof FilterItem && ((FilterItem) s.getItem()).getKind() == kind) return s;
        }
        return null;
    }

    /** Use la cartouche d'une seconde de service ; elle disparaît à l'usure complète. */
    private static void wear(EntityPlayer p, ItemStack s) {
        s.setItemDamage(s.getItemDamage() + 1);
        if (s.getItemDamage() >= s.getMaxDamage()) {
            for (int i = 0; i < p.inventory.mainInventory.length; i++) {
                if (p.inventory.mainInventory[i] == s) p.inventory.mainInventory[i] = null;
            }
        }
    }

    public static boolean wearingHazmat(EntityPlayer p) {
        return hazmatPieces(p) == 4;
    }

    /** Nombre de pièces NRBC portées (0..4) : chaque pièce protège un peu, la tenue complète beaucoup plus. */
    public static int hazmatPieces(EntityPlayer p) {
        int n = 0;
        for (ItemStack s : p.inventory.armorInventory) {
            if (s != null && s.getItem() instanceof HazmatArmor) n++;
        }
        return n;
    }

    private static boolean holdsGeiger(EntityPlayer p) {
        for (net.minecraft.util.EnumHand h : net.minecraft.util.EnumHand.values()) {
            ItemStack s = p.getHeldItem(h);
            if (s != null && s.getItem() == com.newreactors.init.ModItems.GEIGER_COUNTER) return true;
        }
        return false;
    }
}
