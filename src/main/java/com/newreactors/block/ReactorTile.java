package com.newreactors.block;

import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.sim.reactor.BoronPoison;
import com.newreactors.sim.reactor.NebriumBoost;
import com.newreactors.sim.reactor.ReactorThermal;
import com.newreactors.sim.reactor.ReactorTier;
import com.newreactors.sim.reactor.InteriorScan;
import com.newreactors.sim.reactor.SteamCycle;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import com.newreactors.init.ModReactors;
import com.newreactors.core.FuelItem;
import com.newreactors.material.MaterialNBT;
import com.newreactors.rad.ContaminationZones;
import com.newreactors.sim.material.MaterialData;
import com.newreactors.sim.rad.ContaminationModel;
import net.minecraft.inventory.InventoryHelper;
import com.newreactors.sim.reactor.ReactorPhysics;
import com.newreactors.sim.reactor.ReactorTelemetry;
import com.newreactors.rad.RadiationHandler;
import com.newreactors.sim.reactor.StructureRules;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur MK1 : valide le gabarit (casing autour d'un intérieur d'air), consomme les assemblages
 * de l'inventaire (slot 0 = assemblage actif) et fournit la sortie RF/t en direct.
 */
public class ReactorTile extends TileEntity implements ITickable, com.newreactors.gui.InfoTile {

    private static final int VALIDATE_EVERY_TICKS = 20;
    private static final int SLOTS = 8;
    private static final int ALERT_RADIUS = 32;

    private final ItemStackHandler fuel = new ItemStackHandler(SLOTS) {
        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack == null || !(stack.getItem() instanceof FuelItem)) {
                return stack; // seuls les assemblages sont acceptés
            }
            if (!inSpec(stack)) {
                return stack; // hors spécification pour ce palier : refusé à l'insertion
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        protected void onContentsChanged(int slot) {
            markDirty(); // sauvegarde aussi les échanges faits par pipes/hoppers
        }
    };
    /** Vapeur propre produite (poussée vers les voisins : turbine). */
    private final FluidTank steam = new FluidTank(10000);
    private final ReactorThermal thermal = new ReactorThermal();
    private final FluidTank coolant = new FluidTank(10000);
    /** Acide borique (poison neutronique) : MK3 uniquement, injecté par pipes/pompe. */
    private final FluidTank boron = new FluidTank(4000);
    private int boronTicks;
    /** Nébrium (MK3, port Nébrium) : enrichi injecté (boost), appauvri produit (à vidanger). */
    private final FluidTank nebriumIn = new FluidTank(NebriumBoost.CAPACITY_MB);
    private final FluidTank nebriumOut = new FluidTank(NebriumBoost.CAPACITY_MB);
    private int nebriumTicks;
    /** Boost appliqué au dernier tick de production (1 = aucun). */
    private double lastBoost = 1.0;
    private boolean valid;
    private boolean contained;
    private boolean thermalTiered;
    private int interiorVolume;
    private int cooldown;
    private int lastOutput;
    /** Vapeur produite pas encore comptée en eau consommée (mB, < CONDENSATE_RATIO). */
    private long coolantRemainder;
    private ReactorThermal.Alert lastAlert = ReactorThermal.Alert.NORMAL;

    @Override
    public void update() {
        World w = getWorld();
        if (w == null || w.isRemote) return;

        if (--cooldown <= 0) {
            cooldown = VALIDATE_EVERY_TICKS;
            valid = validateStructure(w);
            updateFormed(w);
        }
        syncVisual(w);
        // Arrêt d'urgence par redstone (signal reçu = SCRAM)
        if (w.isBlockPowered(getPos()) && !thermal.isScrammed()) {
            thermal.scram();
        }

        if (!thermalTiered) {
            thermal.setMaxRf(tier().maxRf);
            steam.setCapacity(getSteamCapacity());
            coolant.setCapacity(getCoolantCapacity());
            thermalTiered = true;
        }
        // Eau déminéralisée : proportionnelle à la sortie du tick précédent (= condensat rendu par le condenseur),
        // si la pompe primaire tourne. À l'arrêt, il faut de l'eau présente mais rien n'est consommé.
        long[] demand = ReactorThermal.coolantDemand(coolantRemainder, lastOutput);
        int need = (int) Math.min(Integer.MAX_VALUE, demand[0]);
        boolean water = primaryPump && coolant.getFluidAmount() >= Math.max(1, need)
                && coolant.getFluid().getFluid() == ModFluids.DEMINERALIZED_WATER;
        if (water) {
            if (need > 0) coolant.drainInternal(need, true);
            coolantRemainder = demand[1];
        }
        // MK3 : le pressuriseur ne régule que s'il est allumé ET alimenté (résistances chauffantes, réseau BT)
        pressurizerActive = tier() != ReactorTier.MK3 ? pressurizerOn : drawPressurizer(w);
        double cooled = water ? ReactorTelemetry.coolantFactor(tier(), primaryPump, pressurizerActive) : 0.0;

        // Assemblage actif = premier assemblage neuf (UO2/MOX) ; les usés restent dans leur slot (extraction par pipes)
        // Fusion contenue : le réacteur redevient utilisable une fois tout le corium retiré
        CoreCatcherTile catcherNow = coreCatcher();
        if (contained && !hasCorium() && (catcherNow == null || catcherNow.isEmpty())) { contained = false; markDirty(); }
        int slot = activeSlot();
        ItemStack active = slot < 0 ? null : fuel.getStackInSlot(slot);
        if (!valid || active == null || !running) {
            lastOutput = 0;
            lastBoost = 1.0;
            thermal.step(0, cooled); // le cœur continue de refroidir
            return;
        }

        MaterialData d = MaterialNBT.get(active);
        if (d.isDepleted()) {
            // assemblage épuisé : remplacé sur place par un assemblage usé chaud (vers la piscine)
            ItemStack spent = new ItemStack(ModItems.SPENT_FUEL_HOT);
            MaterialNBT.set(spent, d);
            fuel.setStackInSlot(slot, spent);
            lastOutput = 0;
            markDirty();
            return;
        }

        double quality = ReactorPhysics.quality(d);
        double wear = d.getBurnup() / MaterialData.MAX_BURNUP;
        int raw = ReactorPhysics.outputRf(tier(), interiorVolume, quality, wear);
        raw = (int) Math.round(raw * BoronPoison.factor(boron.getFluidAmount()));
        if (raw > 0 && ++boronTicks >= BoronPoison.CONSUMPTION_PERIOD_TICKS) {
            boronTicks = 0;
            boron.drainInternal(1, true);
        }
        lastBoost = tier() == ReactorTier.MK3 ? NebriumBoost.factor(nebriumIn.getFluidAmount(), nebriumOut.getFluidAmount()) : 1.0;
        if (lastBoost > 1.0) {
            raw = (int) Math.round(raw * lastBoost);
            if (raw > 0 && ++nebriumTicks >= NebriumBoost.CONSUMPTION_PERIOD_TICKS) {
                nebriumTicks = 0;
                int room = nebriumOut.getCapacity() - nebriumOut.getFluidAmount();
                FluidStack used = nebriumIn.drainInternal(Math.min(NebriumBoost.CONSUMPTION_MB, room), true);
                if (used != null && used.amount > 0) {
                    nebriumOut.fillInternal(new FluidStack(ModFluids.DEPLETED_NEBRIUM, used.amount), true);
                }
            }
        }
        if (contained) { lastOutput = 0; thermal.step(0, cooled); markDirty(); return; }
        lastOutput = thermal.step(raw, cooled);
        steam.fillInternal(new FluidStack(ModFluids.CLEAN_STEAM, SteamCycle.steamForRf(lastOutput)), true);
        if (secondaryPump) pushSteam(w);

        notifyAlert(w);
        soundAlarm(w);
        if (thermal.alert() == ReactorThermal.Alert.MELTDOWN) {
            CoreCatcherTile catcherMelt = coreCatcher();
            // core catcher déjà chargé de corium (réarmement forcé avant vidage) : saturé → explosion
            if (tier().hasCoreCatcher() && w.getBlockState(getPos().down()).getBlock() == ModReactors.CORE_CATCHER
                    && (catcherMelt == null || catcherMelt.isEmpty())) {
                thermal.contain(); // corium retenu par le Core Catcher
                contained = true;
                // le combustible fond en corium, qui tombe dans le core catcher (retrait sous 30 % de chaleur)
                for (int i = 0; i < fuel.getSlots(); i++) fuel.setStackInSlot(i, null);
                CoreCatcherTile catcher = coreCatcher();
                if (catcher != null) catcher.receiveCorium(ContaminationModel.CORIUM_PER_MELTDOWN);
                else fuel.setStackInSlot(0, new ItemStack(ModItems.CORIUM, ContaminationModel.CORIUM_PER_MELTDOWN));
                lastOutput = 0;
                markDirty();
                return;
            } else {
                meltdown(w);
                return;
            }
        }

        double burnPerTick = MaterialData.MAX_BURNUP / ReactorPhysics.durationTicks(tier(), d.getPurity())
                * NebriumBoost.wearFactor(lastBoost);
        MaterialNBT.set(active, d.irradiate(burnPerTick));
        markDirty();
    }

    /** Alarme sonore tant que la chaleur dépasse un seuil : toutes les 3 s à 50 %, chaque seconde à 80 %. */
    private void soundAlarm(World w) {
        ReactorThermal.Alert a = thermal.alert();
        if (a == ReactorThermal.Alert.NORMAL || a == ReactorThermal.Alert.MELTDOWN) return;
        boolean damage = a == ReactorThermal.Alert.DAMAGE;
        if (w.getTotalWorldTime() % (damage ? 20 : 60) != 0) return;
        w.playSound(null, getPos(), com.newreactors.init.ModSounds.REACTOR_ALARM,
                net.minecraft.util.SoundCategory.BLOCKS, damage ? 3.0f : 2.0f, damage ? 1.25f : 1.0f);
    }

    /** Prévient les joueurs proches (chat + son) quand la chaleur franchit un seuil d'alerte. */
    private void notifyAlert(World w) {
        ReactorThermal.Alert now = thermal.alert();
        ReactorThermal.Alert prev = lastAlert;
        lastAlert = now;
        if (!ReactorThermal.escalated(prev, now) || now == ReactorThermal.Alert.MELTDOWN) return;
        boolean damage = now == ReactorThermal.Alert.DAMAGE;
        BlockPos p = getPos();
        net.minecraft.util.math.AxisAlignedBB box = new net.minecraft.util.math.AxisAlignedBB(p).expandXyz(ALERT_RADIUS);
        for (net.minecraft.entity.player.EntityPlayer pl : w.getEntitiesWithinAABB(net.minecraft.entity.player.EntityPlayer.class, box)) {
            pl.addChatMessage(new net.minecraft.util.text.TextComponentTranslation(
                    damage ? "msg.newreactors.alert_damage" : "msg.newreactors.alert_warning",
                    p.getX(), p.getY(), p.getZ()));
        }
        w.playSound(null, p, damage ? net.minecraft.init.SoundEvents.BLOCK_NOTE_BASS : net.minecraft.init.SoundEvents.BLOCK_NOTE_PLING,
                net.minecraft.util.SoundCategory.BLOCKS, 4.0f, damage ? 0.5f : 1.0f);
    }

    /** Palier du contrôleur (MK1 par défaut). */
    public ReactorTier getTier() {
        return tier();
    }

    private ReactorTier tier() {
        if (getWorld() == null) return ReactorTier.MK1;
        net.minecraft.block.Block b = getWorld().getBlockState(getPos()).getBlock();
        return b instanceof ReactorControllerBlock ? ((ReactorControllerBlock) b).getTier() : ReactorTier.MK1;
    }

    /** Assemblage conforme au palier de ce contrôleur (pureté et enrichissement). */
    private boolean inSpec(ItemStack stack) {
        ReactorTier t = tier();
        return MaterialNBT.get(stack).meetsSpec(t.minPurity, t.maxEnrichment);
    }

    /** Premier slot contenant un assemblage neuf (UO2 ou MOX) conforme au palier, -1 si aucun. */
    private boolean hasCorium() {
        for (int i = 0; i < fuel.getSlots(); i++) {
            ItemStack s = fuel.getStackInSlot(i);
            if (s != null && s.getItem() == ModItems.CORIUM) return true;
        }
        return false;
    }

    private int activeSlot() {
        for (int i = 0; i < fuel.getSlots(); i++) {
            ItemStack s = fuel.getStackInSlot(i);
            if (s != null && (s.getItem() == ModItems.UO2_FUEL_ASSEMBLY || s.getItem() == ModItems.MOX_FUEL_ASSEMBLY)
                    && inSpec(s)) {
                return i;
            }
        }
        return -1;
    }

    /** Contenu à lâcher quand le contrôleur est cassé. */
    public void dropContents(World w, BlockPos p) {
        for (int i = 0; i < fuel.getSlots(); i++) {
            ItemStack s = fuel.getStackInSlot(i);
            if (s != null) {
                InventoryHelper.spawnItemStack(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, s);
                fuel.setStackInSlot(i, null);
            }
        }
    }

    private void meltdown(World w) {
        BlockPos p = getPos();
        // centre du cratère : milieu de l'intérieur (sinon le contrôleur)
        BlockPos centre = interiorMin == null ? p : new BlockPos((interiorMin.getX() + interiorMax.getX()) / 2,
                (interiorMin.getY() + interiorMax.getY()) / 2, (interiorMin.getZ() + interiorMax.getZ()) / 2);
        int radius = ReactorPhysics.explosionRadius(tier(), interiorVolume);
        lastOutput = 0;
        valid = false;
        // le combustible fond : il devient corium, rien n'est lâché à la casse du contrôleur
        for (int i = 0; i < fuel.getSlots(); i++) fuel.setStackInSlot(i, null);
        updateFormed(w);
        w.setBlockToAir(p);
        com.newreactors.core.ReactorBlast.detonate(w, centre, radius);
        // corium libéré au sol + zone de contamination autour du point de fusion
        for (int i = 0; i < ContaminationModel.CORIUM_PER_MELTDOWN; i++) {
            InventoryHelper.spawnItemStack(w, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5,
                    new ItemStack(ModItems.CORIUM));
        }
        ContaminationZones.add(w.provider.getDimension(), centre,
                com.newreactors.sim.rad.FalloutModel.zoneRadius(radius));
    }

    // ---- Validation du gabarit -------------------------------------------

    /**
     * Parcourt l'air connecté au contrôleur : tout bord doit être du casing, et l'intérieur doit rester
     * dans les limites. Le contrôleur doit lui-même être sur la coque.
     */
    private boolean validateStructure(World w) {
        BlockPos c = getPos();
        ReactorTier t = tier();
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos n = c.offset(f);
            if (!w.isAirBlock(n) && !isShell(w, n, t) && !(w.getTileEntity(n) instanceof TurbineTile)
                    && !(w.getBlockState(n).getBlock() instanceof ConduitBlock)) {
                return false;
            }
        }
        // MK2 : séparateur de vapeur ; MK3 : pressuriseur, posé au-dessus de la cuve
        if (!t.topAuxiliaryId().isEmpty() && !isAuxiliary(w, c.up(), t)) {
            return false;
        }

        // Le contrôleur est sur la coque : un voisin d'air est l'intérieur, un autre peut être l'extérieur.
        // Chaque côté est essayé séparément (avant : tous ensemble, l'air extérieur faisait échouer la validation).
        InteriorScan.Result r = InteriorScan.find((x, y, z) -> {
            BlockPos q = new BlockPos(x, y, z);
            if (w.isAirBlock(q)) return InteriorScan.Cell.AIR;
            return isShell(w, q, t) ? InteriorScan.Cell.SHELL : InteriorScan.Cell.OTHER;
        }, t, c.getX(), c.getY(), c.getZ());
        if (r == null) return false;

        interiorVolume = r.volume;
        interiorMin = new BlockPos(r.minX, r.minY, r.minZ);
        interiorMax = new BlockPos(r.maxX, r.maxY, r.maxZ);
        return StructureRules.isValidVolume(t, interiorVolume) && framesComplete(w, t);
    }

    /**
     * Cadre (arêtes et coins de la boîte intérieur + 1) : casing obligatoire, comme Big Reactors.
     * Tolérés : équipement au-dessus de la cuve (MK2/MK3) et core catcher (MK3). Pas de verre ni de port.
     */
    private boolean framesComplete(World w, ReactorTier t) {
        int x0 = interiorMin.getX() - 1, y0 = interiorMin.getY() - 1, z0 = interiorMin.getZ() - 1;
        int x1 = interiorMax.getX() + 1, y1 = interiorMax.getY() + 1, z1 = interiorMax.getZ() + 1;
        for (int x = x0; x <= x1; x++) {
            boolean bx = x == x0 || x == x1;
            for (int y = y0; y <= y1; y++) {
                boolean by = y == y0 || y == y1;
                if (!bx && !by) { // ni X ni Y en bord : seuls z0 et z1 peuvent être des arêtes, et ils ne le sont pas
                    continue;
                }
                for (int z = z0; z <= z1; z++) {
                    boolean bz = z == z0 || z == z1;
                    if ((bx ? 1 : 0) + (by ? 1 : 0) + (bz ? 1 : 0) < 2) continue;
                    BlockPos p = new BlockPos(x, y, z);
                    if (isCasing(w, p) || isAuxiliary(w, p, t)
                            || (t.hasCoreCatcher() && w.getBlockState(p).getBlock() == ModReactors.CORE_CATCHER)) {
                        continue;
                    }
                    return false;
                }
            }
        }
        return true;
    }

    // ---- Coque formée et ports ---------------------------------------------

    /** Boîte de l'intérieur à la dernière validation réussie du parcours. */
    private BlockPos interiorMin, interiorMax;
    /** Blocs de coque passés en texture « formée », et ports reliés (mémoire seulement, recalculés à la validation). */
    private Map<BlockPos, ReactorCasingBlock.Part> formed = new HashMap<>();
    private Set<BlockPos> ports = new HashSet<>();

    public boolean hasPort(BlockPos p) { return ports.contains(p); }

    /**
     * Structure valide : la coque (surface de la boîte intérieur + 1) passe en texture formée et les ports
     * sont reliés au contrôleur. Structure invalide : tout revient à l'état normal.
     */
    private void updateFormed(World w) {
        Map<BlockPos, ReactorCasingBlock.Part> now = new HashMap<>();
        Set<BlockPos> nowPorts = new HashSet<>();
        if (valid && interiorMin != null) {
            int x0 = interiorMin.getX() - 1, y0 = interiorMin.getY() - 1, z0 = interiorMin.getZ() - 1;
            int x1 = interiorMax.getX() + 1, y1 = interiorMax.getY() + 1, z1 = interiorMax.getZ() + 1;
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    boolean edgeXY = x == x0 || x == x1 || y == y0 || y == y1;
                    for (int z = z0; z <= z1; z++) {
                        if (!edgeXY && z != z0 && z != z1) { z = z1 - 1; continue; } // saute l'intérieur
                        BlockPos p = new BlockPos(x, y, z);
                        net.minecraft.block.Block b = w.getBlockState(p).getBlock();
                        if (!(b instanceof FormedBlock)) continue;
                        now.put(p, ReactorCasingBlock.partAt(x, y, z, x0, y0, z0, x1, y1, z1));
                        if (b instanceof ReactorPortBlock) nowPorts.add(p);
                    }
                }
            }
        }
        FormedBlock.Form form = FormedBlock.Form.of(tier());
        for (BlockPos p : formed.keySet()) {
            if (!now.containsKey(p)) setFormed(w, p, FormedBlock.Form.NONE, ReactorCasingBlock.Part.FACE, false);
        }
        for (Map.Entry<BlockPos, ReactorCasingBlock.Part> e : now.entrySet()) {
            setFormed(w, e.getKey(), form, e.getValue(), nowPorts.contains(e.getKey()));
        }
        formed = now;
        ports = nowPorts;
    }

    private void setFormed(World w, BlockPos p, FormedBlock.Form form, ReactorCasingBlock.Part part, boolean port) {
        if (!w.isBlockLoaded(p)) return;
        IBlockState s = w.getBlockState(p);
        if (!(s.getBlock() instanceof FormedBlock)) return;
        IBlockState n = s.withProperty(FormedBlock.FORMED, form);
        if (s.getBlock() instanceof ReactorCasingBlock) {
            n = n.withProperty(ReactorCasingBlock.PART, form == FormedBlock.Form.NONE ? ReactorCasingBlock.Part.FACE : part);
        }
        if (n != s) w.setBlockState(p, n, 2);
        TileEntity te = w.getTileEntity(p);
        if (te instanceof ReactorPortTile) {
            ((ReactorPortTile) te).setController(form != FormedBlock.Form.NONE && port ? getPos() : null);
        }
    }

    // ---- Affichage : barres de combustible et de contrôle visibles à travers le verre ----------

    /** Côté client : nombre d'assemblages, réacteur en production, insertion des barres de contrôle. */
    private int visAssemblies;
    private boolean visActive;
    private float visInsertion;
    private int visHash;

    private int assemblyCount() {
        int n = 0;
        for (int i = 0; i < fuel.getSlots(); i++) {
            if (fuel.getStackInSlot(i) != null) n++;
        }
        return n;
    }

    /** Envoie l'état visuel au client quand il change (bloc mis à jour, flag 2). */
    private void syncVisual(World w) {
        int h = java.util.Objects.hash(valid, interiorMin, interiorMax, assemblyCount(), lastOutput > 0,
                (int) Math.round(thermal.getRodInsertion() * 32), level(coolant), level(steam), (int) (thermal.getHeat() / 5));
        if (h == visHash) return;
        visHash = h;
        IBlockState st = w.getBlockState(getPos());
        w.notifyBlockUpdate(getPos(), st, st, 2);
    }

    private NBTTagCompound writeVisual(NBTTagCompound tag) {
        tag.setBoolean("vValid", valid && interiorMin != null);
        if (interiorMin != null) {
            tag.setLong("vMin", interiorMin.toLong());
            tag.setLong("vMax", interiorMax.toLong());
        }
        tag.setInteger("vFuel", assemblyCount());
        tag.setBoolean("vActive", lastOutput > 0);
        tag.setFloat("vIns", (float) thermal.getRodInsertion());
        tag.setByte("vWater", (byte) level(coolant));
        tag.setByte("vSteam", (byte) level(steam));
        tag.setByte("vHeat", (byte) Math.round(thermal.getHeat()));
        return tag;
    }

    private void readVisual(NBTTagCompound tag) {
        valid = tag.getBoolean("vValid");
        if (tag.hasKey("vMin")) {
            interiorMin = BlockPos.fromLong(tag.getLong("vMin"));
            interiorMax = BlockPos.fromLong(tag.getLong("vMax"));
        }
        visAssemblies = tag.getInteger("vFuel");
        visActive = tag.getBoolean("vActive");
        visInsertion = tag.getFloat("vIns");
        visWater = tag.getByte("vWater") / (float) VIS_LEVELS;
        visSteam = tag.getByte("vSteam") / (float) VIS_LEVELS;
        visHeat = tag.getByte("vHeat");
    }

    /** Niveaux d'eau / vapeur envoyés au client (rendu de la cuve), en 1/32. */
    private static final int VIS_LEVELS = 32;
    private float visWater, visSteam;
    private int visHeat;

    private static int level(FluidTank t) {
        return t.getCapacity() <= 0 ? 0 : (int) Math.ceil(VIS_LEVELS * t.getFluidAmount() / (double) t.getCapacity());
    }

    /** Côté client : remplissage d'eau du primaire (0..1), vapeur (0..1), chaleur du cœur (%). */
    public float getVisualWater() { return visWater; }
    public float getVisualSteam() { return visSteam; }
    public int getVisualHeat() { return visHeat; }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeVisual(super.writeToNBT(new NBTTagCompound()));
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        super.readFromNBT(tag);
        readVisual(tag);
    }

    @Override
    public net.minecraft.network.play.server.SPacketUpdateTileEntity getUpdatePacket() {
        return new net.minecraft.network.play.server.SPacketUpdateTileEntity(getPos(), 0, writeVisual(new NBTTagCompound()));
    }

    @Override
    public void onDataPacket(net.minecraft.network.NetworkManager net, net.minecraft.network.play.server.SPacketUpdateTileEntity pkt) {
        readVisual(pkt.getNbtCompound());
    }

    public BlockPos getInteriorMin() { return interiorMin; }
    public BlockPos getInteriorMax() { return interiorMax; }
    public int getVisualAssemblies() { return visAssemblies; }
    public int getFuelSlots() { return SLOTS; }
    public boolean isVisualActive() { return visActive; }
    public float getVisualInsertion() { return visInsertion; }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.math.AxisAlignedBB getRenderBoundingBox() {
        if (!valid || interiorMin == null) return super.getRenderBoundingBox();
        return new net.minecraft.util.math.AxisAlignedBB(interiorMin.add(-1, -1, -1), interiorMax.add(2, 2, 2))
                .union(new net.minecraft.util.math.AxisAlignedBB(getPos(), getPos().add(1, 1, 1)));
    }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128.0 * 128.0;
    }

    /** Contrôleur cassé ou détruit : la coque redevient normale. */
    public void unformAll(World w) {
        valid = false;
        updateFormed(w);
    }

    /** Port de vapeur : pousse la vapeur du contrôleur vers les voisins du port (tuyau, turbine). */
    public void pushSteamFromPort(World w, BlockPos port) {
        if (!secondaryPump) return;
        TurbineTile.sendingReactor = getPos();
        try {
            pushSteamFromPortInner(w, port);
        } finally {
            TurbineTile.sendingReactor = null;
        }
    }

    private void pushSteamFromPortInner(World w, BlockPos port) {
        for (EnumFacing f : EnumFacing.values()) {
            FluidStack s = steam.getFluid();
            if (s == null || s.amount <= 0) return;
            BlockPos n = port.offset(f);
            if (!w.isBlockLoaded(n)) continue;
            TileEntity te = w.getTileEntity(n);
            if (te == null || te instanceof ReactorTile || te instanceof ReactorPortTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h == null) continue;
            int filled = com.newreactors.core.ModCompat.fillSteam(h, new FluidStack(s.getFluid(), s.amount), true);
            if (filled > 0) steam.drainInternal(filled, true);
        }
    }

    /** Entrée des ports d'eau : eau déminéralisée, et acide borique en MK3 (sans restriction de face). */
    public IFluidHandler getPortWaterHandler() { return anySideHandler; }

    public IFluidTankProperties[] getSteamTankProperties() { return steam.getTankProperties(); }

    public FluidStack drainSteam(int max, boolean doDrain) { return steam.drainInternal(max, doDrain); }

    // ---- Nébrium (port Nébrium, MK3) ------------------------------------------

    public int getNebriumEnrichedMb() { return nebriumIn.getFluidAmount(); }
    public int getNebriumDepletedMb() { return nebriumOut.getFluidAmount(); }
    public double getLastBoost() { return lastBoost; }

    /** Au moins un port Nébrium relié dans la coque (structure valide). */
    public boolean hasNebriumPort() {
        if (getWorld() == null) return false;
        for (BlockPos p : ports) {
            net.minecraft.block.Block b = getWorld().getBlockState(p).getBlock();
            if (b instanceof ReactorPortBlock && ((ReactorPortBlock) b).getKind() == ReactorPortBlock.Kind.NEBRIUM) return true;
        }
        return false;
    }

    /** Les deux réservoirs Nébrium (enrichi : remplissage MK3 ; appauvri : vidange). Seau, GUI. */
    public IFluidHandler getNebriumHandler() { return nebriumHandler; }

    /** Port d'entrée Nébrium : remplissage en enrichi seulement, rien ne sort. */
    public IFluidHandler getNebriumInHandler() { return nebriumInHandler; }

    /** Port de sortie Nébrium : vidange de l'appauvri seulement, rien n'entre. */
    public IFluidHandler getNebriumOutHandler() { return nebriumOutHandler; }

    private final IFluidHandler nebriumInHandler = new IFluidHandler() {
        @Override public IFluidTankProperties[] getTankProperties() { return nebriumIn.getTankProperties(); }
        @Override public int fill(FluidStack resource, boolean doFill) { return nebriumHandler.fill(resource, doFill); }
        @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }
        @Override public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    };

    private final IFluidHandler nebriumOutHandler = new IFluidHandler() {
        @Override public IFluidTankProperties[] getTankProperties() { return nebriumOut.getTankProperties(); }
        @Override public int fill(FluidStack resource, boolean doFill) { return 0; }
        @Override public FluidStack drain(FluidStack resource, boolean doDrain) { return nebriumHandler.drain(resource, doDrain); }
        @Override public FluidStack drain(int maxDrain, boolean doDrain) { return nebriumHandler.drain(maxDrain, doDrain); }
    };

    private final IFluidHandler nebriumHandler = new IFluidHandler() {
        @Override
        public IFluidTankProperties[] getTankProperties() {
            return new IFluidTankProperties[] {nebriumIn.getTankProperties()[0], nebriumOut.getTankProperties()[0]};
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null || resource.getFluid() != ModFluids.ENRICHED_NEBRIUM || tier() != ReactorTier.MK3) return 0;
            int n = nebriumIn.fill(resource, doFill);
            if (n > 0 && doFill) markDirty();
            return n;
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) {
            if (resource == null || resource.getFluid() != ModFluids.DEPLETED_NEBRIUM) return null;
            return drain(resource.amount, doDrain);
        }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) {
            FluidStack d = nebriumOut.drainInternal(maxDrain, doDrain);
            if (d != null && doDrain) markDirty();
            return d;
        }
    };

    /** Port de sortie Nébrium : pousse l'appauvri vers les voisins du port (tuyau, réservoir, mélangeur), hors réacteur. */
    public void pushDepletedFromPort(World w, BlockPos port) {
        for (EnumFacing f : EnumFacing.values()) {
            FluidStack s = nebriumOut.getFluid();
            if (s == null || s.amount <= 0) return;
            BlockPos n = port.offset(f);
            if (!w.isBlockLoaded(n)) continue;
            TileEntity te = w.getTileEntity(n);
            if (te == null || te instanceof ReactorTile || te instanceof ReactorPortTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h == null) continue;
            int filled = h.fill(new FluidStack(s.getFluid(), Math.min(s.amount, 200)), true);
            if (filled > 0) { nebriumOut.drainInternal(filled, true); markDirty(); }
        }
    }

    private static boolean isCasing(World w, BlockPos p) {
        IBlockState s = w.getBlockState(p);
        return s.getBlock() == ModReactors.CASING;
    }

    /** Bloc de coque : casing, port, verre, équipement au-dessus de la cuve (MK2/MK3) ou core catcher (MK3). Une turbine peut en plus toucher le contrôleur (sortie vapeur). */
    private static boolean isShell(World w, BlockPos p, ReactorTier t) {
        return isCasing(w, p) || isAuxiliary(w, p, t)
                || w.getBlockState(p).getBlock() instanceof ReactorPortBlock
                || w.getBlockState(p).getBlock() instanceof ReactorGlassBlock
                || (t.hasCoreCatcher() && w.getBlockState(p).getBlock() == ModReactors.CORE_CATCHER);
    }

    private static boolean isAuxiliary(World w, BlockPos p, ReactorTier t) {
        if (t.topAuxiliaryId().isEmpty()) return false;
        net.minecraft.block.Block b = w.getBlockState(p).getBlock();
        return t == ReactorTier.MK2 ? b == ModReactors.STEAM_SEPARATOR : b == ModReactors.PRESSURIZER;
    }

    public boolean isValid() { return valid; }
    public int getLastOutput() { return lastOutput; }

    /** Pousse la vapeur vers les voisins qui acceptent du fluide (turbine). */
    private void pushSteam(World w) {
        TurbineTile.sendingReactor = getPos();
        try {
            pushSteamInner(w);
        } finally {
            TurbineTile.sendingReactor = null;
        }
    }

    // ---- Port électrique : sortie du RF des turbines alimentées par ce réacteur ---------------------

    private int portRfAcc, lastPortRf;
    private long portRfTick;

    /** RF/t sortis par les ports électriques au dernier tick complet. */
    public int getLastPortRf() {
        World w = getWorld();
        if (w == null) return 0;
        long now = w.getTotalWorldTime();
        if (portRfTick == now) return lastPortRf;      // tick en cours : total du tick précédent
        if (portRfTick == now - 1) return portRfAcc;   // dernier tick complet
        return 0;
    }

    /**
     * RF d'une turbine (ou d'un arbre) vers les ports électriques : rendement d'alternateur du palier, puis poussée
     * vers les voisins des ports qui acceptent un alternateur (ligne HT, sous-station). Renvoie le RF d'entrée consommé.
     */
    public int deliverPower(int rfIn, boolean simulate) {
        World w = getWorld();
        if (w == null || !valid || rfIn <= 0) return 0;
        double eff = com.newreactors.sim.power.PowerChain.portCoil(tier()).efficiency;
        int budget = com.newreactors.sim.power.PowerChain.alternatorOutput(rfIn, com.newreactors.sim.power.PowerChain.portCoil(tier()));
        int sent = 0;
        for (BlockPos port : ports) {
            if (sent >= budget) break;
            if (!w.isBlockLoaded(port)) continue;
            TileEntity pt = w.getTileEntity(port);
            if (!(pt instanceof ReactorPortTile) || ((ReactorPortTile) pt).getKind() != ReactorPortBlock.Kind.POWER) continue;
            for (EnumFacing f : EnumFacing.values()) {
                if (sent >= budget) break;
                BlockPos n = port.offset(f);
                if (!w.isBlockLoaded(n)) continue;
                TileEntity te = w.getTileEntity(n);
                if (te == null || te instanceof ReactorTile || te instanceof ReactorPortTile) continue;
                if (!com.newreactors.sim.power.EnergyRoute.canFeed(com.newreactors.sim.power.EnergyRoute.Node.ALTERNATOR,
                        EnergyNodes.classify(te))) continue;
                if (!te.hasCapability(CapabilityEnergy.ENERGY, f.getOpposite())) continue;
                net.minecraftforge.energy.IEnergyStorage target = te.getCapability(CapabilityEnergy.ENERGY, f.getOpposite());
                if (target != null) sent += target.receiveEnergy(budget - sent, simulate);
            }
        }
        if (!simulate && sent > 0) {
            long now = w.getTotalWorldTime();
            if (now != portRfTick) {
                lastPortRf = portRfTick == now - 1 ? portRfAcc : 0;
                portRfAcc = 0;
                portRfTick = now;
            }
            portRfAcc += sent;
        }
        return sent >= budget ? rfIn : (int) Math.min(rfIn, Math.ceil(sent / eff));
    }

    private void pushSteamInner(World w) {
        FluidStack s = steam.getFluid();
        if (s == null || s.amount <= 0) return;
        for (EnumFacing f : EnumFacing.values()) {
            if (!faceOk(faceSteam, f)) continue;
            TileEntity te = w.getTileEntity(getPos().offset(f));
            if (te == null || te instanceof ReactorTile) continue;
            if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite())) continue;
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, f.getOpposite());
            if (h == null) continue;
            int filled = com.newreactors.core.ModCompat.fillSteam(h, new FluidStack(s.getFluid(), steam.getFluidAmount()), true);
            if (filled > 0) steam.drainInternal(filled, true);
            s = steam.getFluid();
            if (s == null || s.amount <= 0) return;
        }
    }
    public ItemStackHandler getFuelHandler() { return fuel; }

    /**
     * Actions de la GUI : 0 SCRAM, 1 réarmer, 2 barres −10 %, 3 barres +10 %, 4–6 faces,
     * 7 marche/arrêt, 8 pompe primaire, 9 pompe secondaire, 10 pressuriseur (MK3).
     */
    public void handleButton(int id) {
        switch (id) {
            case 0: thermal.scram(); break;
            case 1:
                thermal.resetScram();
                // réarmement forcé : lève aussi le verrou de fusion contenue (le corium reste dans le core catcher)
                contained = false;
                break;
            case 2: if (!thermal.isScrammed()) thermal.setRodInsertion(thermal.getRodInsertion() - 0.1); break;
            case 3: if (!thermal.isScrammed()) thermal.setRodInsertion(thermal.getRodInsertion() + 0.1); break;
            case 4: case 5: case 6: cycleFace(id - 4); return;
            case 7: running = !running; break;
            case 8: primaryPump = !primaryPump; break;
            case 9: secondaryPump = !secondaryPump; break;
            case 10: if (tier() == ReactorTier.MK3) pressurizerOn = !pressurizerOn; break;
            default: return;
        }
        markDirty();
    }

    // ---- Commandes : marche, pompes, pressuriseur --------------------------
    private boolean running = true;
    private boolean primaryPump = true;
    private boolean secondaryPump = true;
    private boolean pressurizerOn = true;

    public static final int FLAG_RUNNING = 1, FLAG_PRIMARY = 2, FLAG_SECONDARY = 4, FLAG_PRESSURIZER = 8, FLAG_CONTAINED = 16;

    /** Bits FLAG_* pour la synchro GUI. */
    public int getControlFlags() {
        return (running ? FLAG_RUNNING : 0) | (primaryPump ? FLAG_PRIMARY : 0)
                | (secondaryPump ? FLAG_SECONDARY : 0) | (pressurizerOn ? FLAG_PRESSURIZER : 0) | (contained ? FLAG_CONTAINED : 0);
    }

    // ---- Télémétrie (côté serveur, envoyée par ContainerReactor) -----------

    /** Données de l'assemblage actif, null si aucun. */
    public MaterialData getActiveFuelData() {
        int slot = activeSlot();
        return slot < 0 ? null : MaterialNBT.get(fuel.getStackInSlot(slot));
    }

    public double getKEff() {
        MaterialData d = getActiveFuelData();
        if (!valid || d == null) return 0.0;
        return ReactorTelemetry.kEff(true, ReactorPhysics.quality(d), d.getBurnup() / MaterialData.MAX_BURNUP,
                thermal.getRodInsertion(), BoronPoison.factor(boron.getFluidAmount()), running && !thermal.isScrammed());
    }

    public double getThermalMw() { return ReactorTelemetry.thermalMw(lastOutput); }
    public boolean isContained() { return contained; }

    /** Chaleur du cœur (%). */
    public double getHeat() { return thermal.getHeat(); }

    public double getCoreTemperature() { return ReactorTelemetry.coreTemperature(thermal.getHeat()); }
    public double getPressure() { return ReactorTelemetry.pressure(tier(), thermal.getHeat(), pressurizerActive); }

    /** Pressuriseur régulant au dernier tick (allumé et alimenté). */
    private boolean pressurizerActive = true;

    private PressurizerTile pressurizer() {
        TileEntity te = getWorld() == null ? null : getWorld().getTileEntity(getPos().up());
        return te instanceof PressurizerTile ? (PressurizerTile) te : null;
    }

    private boolean drawPressurizer(World w) {
        PressurizerTile pz = pressurizer();
        return pz != null && pz.draw(pressurizerOn);
    }

    private CoreCatcherTile coreCatcher() {
        TileEntity te = getWorld() == null ? null : getWorld().getTileEntity(getPos().down());
        return te instanceof CoreCatcherTile ? (CoreCatcherTile) te : null;
    }

    /** Débit de dose de l'inventaire du contrôleur (mSv/h, sans blindage). */
    public double getDoseRate() {
        double sum = 0;
        for (int i = 0; i < fuel.getSlots(); i++) sum += RadiationHandler.itemRate(fuel.getStackInSlot(i));
        return sum;
    }
    public ReactorThermal getThermal() { return thermal; }

    // ---- GUI d'équipement (pressuriseur, séparateur, core catcher), ordre fixé par GuiInfo ----

    @Override
    public int[] guiValues() { return new int[0]; }

    @Override
    public int[] guiValues(com.newreactors.gui.GuiInfo.Kind kind) {
        double heat = thermal.getHeat();
        int heat10 = (int) Math.round(heat * 10);
        int temp = (int) Math.round(ReactorTelemetry.coreTemperature(heat));
        int t = tier().ordinal(), v = valid ? 1 : 0;
        switch (kind) {
            case PRESSURIZER:
            {
                PressurizerTile pz = pressurizer();
                return new int[] {(int) Math.round(getPressure() * 10), (int) Math.round(ReactorTelemetry.nominalPressure(tier()) * 10),
                        pressurizerOn ? 1 : 0, heat10, temp, t, v, pz == null ? 0 : pz.getEnergy(),
                        com.newreactors.sim.reactor.ReactorAuxRules.PRESSURIZER_BUFFER, pressurizerActive ? 1 : 0};
            }
            case NEBRIUM:
                return new int[] {nebriumIn.getFluidAmount(), nebriumIn.getCapacity(), nebriumOut.getFluidAmount(),
                        nebriumOut.getCapacity(), (int) Math.round(lastBoost * 100), t, v, heat10,
                        running && lastOutput > 0 ? 1 : 0};
            case SEPARATOR:
                return new int[] {steam.getFluidAmount(), steam.getCapacity(), SteamCycle.steamForRf(lastOutput), lastOutput, heat10, t, v};
            default:
                return new int[0];
        }
    }

    // ---- Config de faces : -1 = toutes, sinon EnumFacing.ordinal() ----------
    private int faceCoolant = -1;
    private int faceBoron = EnumFacing.UP.ordinal();
    private int faceSteam = -1;

    public int getFaceCoolant() { return faceCoolant; }
    public int getFaceBoron() { return faceBoron; }
    public int getFaceSteam() { return faceSteam; }
    public int getBoronMb() { return boron.getFluidAmount(); }
    public int getBoronCapacity() { return boron.getCapacity(); }
    public int getCoolantMb() { return coolant.getFluidAmount(); }
    /** Capacité selon le palier (même valeur côté client et serveur). */
    public int getCoolantCapacity() { return ReactorThermal.coolantCapacity(tier().maxRf); }
    public int getSteamMb() { return steam.getFluidAmount(); }
    public int getSteamCapacity() { return tier().maxRf / 2 + 1; }

    /** 0 eau, 1 bore, 2 vapeur. Cycle : toutes → bas → haut → N → S → O → E → toutes. */
    public void cycleFace(int which) {
        switch (which) {
            case 0: faceCoolant = nextFace(faceCoolant); break;
            case 1: faceBoron = nextFace(faceBoron); break;
            case 2: faceSteam = nextFace(faceSteam); break;
            default: return;
        }
        markDirty();
    }

    private static int nextFace(int f) { return (f + 2) % 7 - 1; }

    private static boolean faceOk(int cfg, EnumFacing f) {
        return cfg < 0 || f == null || f.ordinal() == cfg;
    }

    private boolean acceptsCoolant(EnumFacing side) { return faceOk(faceCoolant, side); }
    private boolean acceptsBoron(EnumFacing side) { return tier() == ReactorTier.MK3 && faceOk(faceBoron, side); }
    public int getInteriorVolume() { return interiorVolume; }

    // ---- Capabilities -----------------------------------------------------

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
                || capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY
                || super.hasCapability(capability, facing);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) fuel;
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            if (facing == null) return (T) anySideHandler;
            return (T) sideHandlers[facing.ordinal()];
        }
        return super.getCapability(capability, facing);
    }

    /**
     * Entrée par face : eau déminéralisée (faceCoolant) et acide borique MK3 (faceBoron).
     * Pas d'extraction. Accepte seulement les tanks autorisés sur la face.
     */
    private final class SideFluidHandler implements IFluidHandler {
        private final EnumFacing side; // null = pas de restriction

        SideFluidHandler(EnumFacing side) { this.side = side; }

        @Override
        public IFluidTankProperties[] getTankProperties() {
            java.util.List<IFluidTankProperties> list = new java.util.ArrayList<>();
            if (acceptsCoolant(side)) list.addAll(java.util.Arrays.asList(coolant.getTankProperties()));
            if (acceptsBoron(side)) list.addAll(java.util.Arrays.asList(boron.getTankProperties()));
            return list.toArray(new IFluidTankProperties[0]);
        }

        @Override
        public int fill(FluidStack resource, boolean doFill) {
            if (resource == null) return 0;
            if (resource.getFluid() == ModFluids.DEMINERALIZED_WATER && acceptsCoolant(side)) return coolant.fill(resource, doFill);
            if (resource.getFluid() == ModFluids.BORIC_ACID && acceptsBoron(side)) return boron.fill(resource, doFill);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, boolean doDrain) { return null; }

        @Override
        public FluidStack drain(int maxDrain, boolean doDrain) { return null; }
    }

    private final SideFluidHandler anySideHandler = new SideFluidHandler(null);
    private final SideFluidHandler[] sideHandlers = new SideFluidHandler[] {
            new SideFluidHandler(EnumFacing.DOWN), new SideFluidHandler(EnumFacing.UP),
            new SideFluidHandler(EnumFacing.NORTH), new SideFluidHandler(EnumFacing.SOUTH),
            new SideFluidHandler(EnumFacing.WEST), new SideFluidHandler(EnumFacing.EAST)
    };

    // ---- Persistance (les assemblages sont dans l'inventaire) --------------

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("fuel", fuel.serializeNBT());
        tag.setTag("coolant", coolant.writeToNBT(new NBTTagCompound()));
        tag.setLong("coolantRest", coolantRemainder);
        tag.setTag("steam", steam.writeToNBT(new NBTTagCompound()));
        tag.setTag("boron", boron.writeToNBT(new NBTTagCompound()));
        tag.setTag("nebriumIn", nebriumIn.writeToNBT(new NBTTagCompound()));
        tag.setTag("nebriumOut", nebriumOut.writeToNBT(new NBTTagCompound()));
        tag.setBoolean("contained", contained);
        tag.setInteger("faceCoolant", faceCoolant);
        tag.setInteger("faceBoron", faceBoron);
        tag.setInteger("faceSteam", faceSteam);
        tag.setBoolean("running", running);
        tag.setBoolean("primaryPump", primaryPump);
        tag.setBoolean("secondaryPump", secondaryPump);
        tag.setBoolean("pressurizer", pressurizerOn);
        tag.setDouble("heat", thermal.getHeat());
        tag.setDouble("rods", thermal.getRodInsertion());
        tag.setBoolean("scram", thermal.isScrammed());
        return tag;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        fuel.deserializeNBT(tag.getCompoundTag("fuel"));
        coolant.readFromNBT(tag.getCompoundTag("coolant"));
        coolantRemainder = tag.getLong("coolantRest");
        steam.readFromNBT(tag.getCompoundTag("steam"));
        boron.readFromNBT(tag.getCompoundTag("boron"));
        nebriumIn.readFromNBT(tag.getCompoundTag("nebriumIn"));
        nebriumOut.readFromNBT(tag.getCompoundTag("nebriumOut"));
        contained = tag.getBoolean("contained");
        if (tag.hasKey("faceCoolant")) faceCoolant = tag.getInteger("faceCoolant");
        if (tag.hasKey("faceBoron")) faceBoron = tag.getInteger("faceBoron");
        if (tag.hasKey("faceSteam")) faceSteam = tag.getInteger("faceSteam");
        // anciens mondes : clés absentes → tout en marche
        running = !tag.hasKey("running") || tag.getBoolean("running");
        primaryPump = !tag.hasKey("primaryPump") || tag.getBoolean("primaryPump");
        secondaryPump = !tag.hasKey("secondaryPump") || tag.getBoolean("secondaryPump");
        pressurizerOn = !tag.hasKey("pressurizer") || tag.getBoolean("pressurizer");
        thermal.setHeat(tag.getDouble("heat"));
        thermal.setRodInsertion(tag.getDouble("rods"));
        if (tag.getBoolean("scram")) thermal.scram();
    }
}
