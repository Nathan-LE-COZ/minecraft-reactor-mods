package com.newreactors.rad;

import com.newreactors.init.ModBlocks;
import com.newreactors.sim.rad.ContaminationModel;
import com.newreactors.sim.rad.ShieldingModel;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Zones de contamination créées par une fusion. Compte à rebours par tick serveur.
 * Non persistant : une zone disparaît au redémarrage du serveur.
 */
public final class ContaminationZones {

    private static final List<Zone> ZONES = new ArrayList<>();

    private static final class Zone {
        final int dim;
        final BlockPos centre;
        final double radius;
        long remainingTicks;

        Zone(int dim, BlockPos centre, double radius, long remainingTicks) {
            this.dim = dim;
            this.centre = centre;
            this.radius = radius;
            this.remainingTicks = remainingTicks;
        }
    }

    /** Vide les zones (arrêt du serveur) : évite qu'une zone suive le joueur d'un monde à l'autre en solo. */
    public static void clear() {
        ZONES.clear();
    }

    /** Crée une zone de contamination à la position de la fusion (rayon par défaut). */
    public static void add(int dim, BlockPos centre) {
        add(dim, centre, ContaminationModel.RADIUS_BLOCKS);
    }

    /** Crée une zone de contamination de rayon donné (blocs). */
    public static void add(int dim, BlockPos centre, double radius) {
        ZONES.add(new Zone(dim, centre, radius, ContaminationModel.DURATION_TICKS));
    }

    /**
     * Débit total reçu à une position (mSv/h), toutes zones actives de la dimension.
     * Chaque zone est atténuée par le plomb et le béton baryté placés entre son centre et la position.
     */
    public static double rateAt(World w, int dim, double x, double y, double z) {
        double sum = 0;
        for (Zone zone : ZONES) {
            if (zone.dim != dim) continue;
            double cx = zone.centre.getX() + 0.5;
            double cy = zone.centre.getY() + 0.5;
            double cz = zone.centre.getZ() + 0.5;
            double dx = x - cx, dy = y - cy, dz = z - cz;
            double base = ContaminationModel.rateAt(Math.sqrt(dx * dx + dy * dy + dz * dz), zone.radius);
            if (base <= 0) continue;
            int[] shield = shieldBetween(w, cx, cy, cz, x, y, z);
            sum += base * ShieldingModel.transmission(shield[0], shield[1]);
        }
        return sum;
    }

    /**
     * Blocs de blindage traversés du centre (cx,cy,cz) à (x,y,z), échantillonnés tous les 0.25 bloc.
     * Retourne {plomb, béton}. Le bloc de la position d'arrivée n'est pas compté.
     */
    private static int[] shieldBetween(World w, double cx, double cy, double cz, double x, double y, double z) {
        BlockPos end = new BlockPos(Math.floor(x), Math.floor(y), Math.floor(z));
        double dx = x - cx, dy = y - cy, dz = z - cz;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int steps = Math.max(1, (int) Math.ceil(len / 0.25));
        Set<BlockPos> seen = new HashSet<>();
        int lead = 0, concrete = 0;
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            BlockPos p = new BlockPos(Math.floor(cx + dx * t), Math.floor(cy + dy * t), Math.floor(cz + dz * t));
            if (p.equals(end) || !seen.add(p)) continue;
            Block b = w.getBlockState(p).getBlock();
            if (b == ModBlocks.LEAD_BLOCK || b == ModBlocks.SHIELDING_BLOCK) lead++;
            else if (b == ModBlocks.BARYTE_CONCRETE) concrete++;
        }
        return new int[] {lead, concrete};
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Iterator<Zone> it = ZONES.iterator();
        while (it.hasNext()) {
            Zone zone = it.next();
            if (--zone.remainingTicks <= 0) it.remove();
        }
    }
}
