package com.newreactors.rad;

import com.newreactors.sim.rad.ContaminationModel;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Zones de contamination créées par une fusion. Compte à rebours par tick serveur.
 * Non persistant : une zone disparaît au redémarrage du serveur.
 */
public final class ContaminationZones {

    private static final List<Zone> ZONES = new ArrayList<>();

    private static final class Zone {
        final int dim;
        final BlockPos centre;
        long remainingTicks;

        Zone(int dim, BlockPos centre, long remainingTicks) {
            this.dim = dim;
            this.centre = centre;
            this.remainingTicks = remainingTicks;
        }
    }

    /** Vide les zones (arrêt du serveur) : évite qu'une zone suive le joueur d'un monde à l'autre en solo. */
    public static void clear() {
        ZONES.clear();
    }

    /** Crée une zone de contamination à la position de la fusion. */
    public static void add(int dim, BlockPos centre) {
        ZONES.add(new Zone(dim, centre, ContaminationModel.DURATION_TICKS));
    }

    /** Débit total reçu à une position (mSv/h), toutes zones actives de la dimension. */
    public static double rateAt(int dim, double x, double y, double z) {
        double sum = 0;
        for (Zone zone : ZONES) {
            if (zone.dim != dim) continue;
            double dx = x - (zone.centre.getX() + 0.5);
            double dy = y - (zone.centre.getY() + 0.5);
            double dz = z - (zone.centre.getZ() + 0.5);
            sum += ContaminationModel.rateAt(Math.sqrt(dx * dx + dy * dy + dz * dz));
        }
        return sum;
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
