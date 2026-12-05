// GÉNÉRÉ par tools/gen_content.py — ne pas éditer à la main.

package com.newreactors.init;

import com.newreactors.init.ModBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkGenerator;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;
import java.util.Random;

public final class ModWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        int dim = world.provider.getDimension();
        // Surface : minerais dans la pierre ; End : minerais dans la pierre de l'End
        if (dim != 0 && dim != 1) return;
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("uranium_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.URANIUM_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("zircon_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.ZIRCON_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("fluorite_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.FLUORITE_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("sulfur_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.SULFUR_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("boron_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.BORON_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("copper_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.COPPER_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("nickel_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.NICKEL_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("tin_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.TIN_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("chromium_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.CHROMIUM_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("silver_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.SILVER_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("titanium_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.TITANIUM_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("baryte_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.BARYTE_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 0) { int[] p = com.newreactors.core.NRConfig.oreParams("lead_ore");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.LEAD_ORE.getDefaultState(), p[1]).generate(world, random, new BlockPos(x, y, z));
        } }
        if (dim == 1) { int[] p = com.newreactors.core.NRConfig.oreParams("nebrium_ore_end");
        for (int i = 0; i < p[0]; i++) {
            int x = chunkX * 16 + 8 + random.nextInt(16); // +8 : évite de charger les chunks voisins
            int y = p[2] + random.nextInt(Math.max(1, p[3] - p[2]));
            int z = chunkZ * 16 + 8 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.NEBRIUM_ORE.getDefaultState(), p[1], net.minecraft.block.state.pattern.BlockMatcher.forBlock(net.minecraft.init.Blocks.END_STONE)).generate(world, random, new BlockPos(x, y, z));
        } }
    }
}
