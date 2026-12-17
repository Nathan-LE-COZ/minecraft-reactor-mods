package com.newreactors.core;

import com.newreactors.init.ModReactors;
import com.newreactors.sim.rad.FalloutModel;
import com.newreactors.sim.reactor.CraterShape;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Explosion de fusion : cratère sphérique de rayon garanti (ignore la résistance aux explosions, sauf blocs
 * incassables comme la bedrock), creusé par coquilles depuis le centre sur plusieurs ticks (onde visible, pas de gel
 * du serveur). Dégâts aux entités vivantes dans le rayon : mort sous R/2, décroissant jusqu'à R.
 * Raison : la coque (résistance élevée) arrêtait les rayons de l'explosion vanilla, cratère quasi nul.
 */
public final class ReactorBlast {

    /** Budget par tick : positions examinées / blocs retirés (on termine la coquille en cours). */
    static final int CHECKS_PER_TICK = 400_000;
    static final int SETS_PER_TICK = 30_000;

    private static final List<Job> JOBS = new ArrayList<>();

    private static final class Job {
        final World world;
        final BlockPos centre;
        final int radius;
        int shell;

        Job(World world, BlockPos centre, int radius) {
            this.world = world;
            this.centre = centre;
            this.radius = radius;
        }
    }

    /** Déclenche l'explosion : son + dégâts immédiats, cratère creusé ensuite tick par tick. */
    public static void detonate(World w, BlockPos centre, int radius) {
        double x = centre.getX() + 0.5, y = centre.getY() + 0.5, z = centre.getZ() + 0.5;
        // explosion vanilla sans dégâts au terrain : son, particules, source de dégâts « explosion »
        Explosion ex = w.createExplosion(null, x, y, z, 4.0f, false);
        DamageSource src = DamageSource.causeExplosionDamage(ex);
        AxisAlignedBB box = new AxisAlignedBB(centre).expandXyz(radius);
        for (EntityLivingBase e : w.getEntitiesWithinAABB(EntityLivingBase.class, box)) {
            double d = Math.sqrt(e.getDistanceSq(x, y, z));
            if (d > radius) continue;
            float dmg = d <= radius / 2.0 ? 1000f : (float) (4 + 60 * (1 - (d - radius / 2.0) / (radius / 2.0)));
            e.attackEntityFrom(src, dmg);
        }
        JOBS.add(new Job(w, centre, radius));
    }

    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.world.isRemote) return;
        for (Iterator<Job> it = JOBS.iterator(); it.hasNext(); ) {
            Job j = it.next();
            if (j.world != e.world) continue;
            if (step(j)) it.remove();
        }
    }

    @SubscribeEvent
    public void onUnload(WorldEvent.Unload e) {
        JOBS.removeIf(j -> j.world == e.getWorld());
    }

    /** Creuse des coquilles jusqu'au budget. Vrai quand le cratère est terminé. */
    private static boolean step(Job j) {
        World w = j.world;
        int[] checks = {0}, sets = {0};
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        int cx = j.centre.getX(), cy = j.centre.getY(), cz = j.centre.getZ();
        while (j.shell <= j.radius && checks[0] < CHECKS_PER_TICK && sets[0] < SETS_PER_TICK) {
            checks[0] += CraterShape.shell(j.shell, (dx, dy, dz) -> {
                int y = cy + dy;
                if (y < 0 || y > 255) return;
                int x = cx + dx, z = cz + dz;
                if (!CraterShape.inside(dx, dy, dz, j.radius, x, y, z)) return;
                mp.setPos(x, y, z);
                if (!w.isBlockLoaded(mp)) return;
                IBlockState s = w.getBlockState(mp);
                if (s.getMaterial() == Material.AIR || s.getBlockHardness(w, mp) < 0) return;
                w.setBlockState(mp, Blocks.AIR.getDefaultState(), 2);
                sets[0]++;
            });
            if (j.shell % 4 == 0) effects(w, j);
            j.shell++;
        }
        if (j.shell > j.radius) {
            scorch(j);
            return true;
        }
        return false;
    }

    /**
     * Fin du cratère : fond vitrifié (trinitite / magma / obsidienne), feux sur le bord, terre contaminée
     * de R à 2 R (50 % au bord → 0). Colonnes des chunks chargés seulement.
     */
    private static void scorch(Job j) {
        World w = j.world;
        java.util.Random rnd = w.rand;
        int r = j.radius, cx = j.centre.getX(), cy = j.centre.getY(), cz = j.centre.getZ();
        int outer = 2 * r;
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        for (int dx = -outer; dx <= outer; dx++) {
            for (int dz = -outer; dz <= outer; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > outer) continue;
                int x = cx + dx, z = cz + dz;
                mp.setPos(x, 0, z);
                if (!w.isBlockLoaded(mp)) continue;
                if (d <= r) {
                    // fond : premier bloc solide sous le cratère
                    int top = Math.min(255, cy + r + 1), bottom = Math.max(0, cy - r - 2);
                    for (int y = top; y >= bottom; y--) {
                        mp.setPos(x, y, z);
                        IBlockState s = w.getBlockState(mp);
                        if (s.getMaterial() == Material.AIR) continue;
                        if (s.getBlockHardness(w, mp) < 0 || s.getMaterial().isLiquid()) break;
                        double roll = rnd.nextDouble();
                        if (roll < FalloutModel.FLOOR_TRINITITE) w.setBlockState(mp, ModReactors.TRINITITE.getDefaultState(), 2);
                        else if (roll < FalloutModel.FLOOR_TRINITITE + FalloutModel.FLOOR_MAGMA) w.setBlockState(mp, Blocks.MAGMA.getDefaultState(), 2);
                        else if (roll < FalloutModel.FLOOR_TRINITITE + FalloutModel.FLOOR_MAGMA + FalloutModel.FLOOR_OBSIDIAN) w.setBlockState(mp, Blocks.OBSIDIAN.getDefaultState(), 2);
                        break;
                    }
                }
                boolean fire = d >= 0.95 * r && d <= 1.2 * r && rnd.nextDouble() < FalloutModel.RIM_FIRE_CHANCE;
                boolean soil = rnd.nextDouble() < FalloutModel.soilChance(d, r);
                if (!fire && !soil) continue;
                BlockPos ground = w.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).down();
                IBlockState g = w.getBlockState(ground);
                if (soil && (g.getMaterial() == Material.GRASS || g.getMaterial() == Material.GROUND
                        || g.getMaterial() == Material.SAND)) {
                    w.setBlockState(ground, ModReactors.FALLOUT_SOIL.getDefaultState(), 2);
                }
                if (fire && w.isAirBlock(ground.up()) && g.getMaterial().isSolid()) {
                    w.setBlockState(ground.up(), Blocks.FIRE.getDefaultState(), 3);
                }
            }
        }
    }

    /** Onde : boules de feu sur la coquille courante + grondement. */
    private static void effects(World w, Job j) {
        if (!(w instanceof WorldServer)) return;
        WorldServer ws = (WorldServer) w;
        double k = j.shell;
        for (int i = 0; i < 8; i++) {
            double a = w.rand.nextDouble() * Math.PI * 2, b = (w.rand.nextDouble() - 0.5) * Math.PI;
            ws.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE,
                    j.centre.getX() + 0.5 + k * Math.cos(a) * Math.cos(b),
                    j.centre.getY() + 0.5 + k * Math.sin(b) * 0.5,
                    j.centre.getZ() + 0.5 + k * Math.sin(a) * Math.cos(b), 1, 0, 0, 0, 0.0);
        }
        w.playSound(null, j.centre, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 8.0f,
                0.5f + 0.2f * w.rand.nextFloat());
    }
}
