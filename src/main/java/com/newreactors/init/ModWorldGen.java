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
        // Dimension overworld uniquement
        if (world.provider.getDimension() != 0) return;
        for (int i = 0; i < 4; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 5 + random.nextInt(35);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.URANIUM_ORE.getDefaultState(), 6).generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 6; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 0 + random.nextInt(64);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.ZIRCON_ORE.getDefaultState(), 8).generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 6; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 5 + random.nextInt(55);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.FLUORITE_ORE.getDefaultState(), 9).generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 5; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 0 + random.nextInt(50);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.SULFUR_ORE.getDefaultState(), 8).generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 4; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 10 + random.nextInt(50);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.BORON_ORE.getDefaultState(), 7).generate(world, random, new BlockPos(x, y, z));
        }
        for (int i = 0; i < 8; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = 0 + random.nextInt(60);
            int z = chunkZ * 16 + random.nextInt(16);
            new WorldGenMinable(ModBlocks.LEAD_ORE.getDefaultState(), 8).generate(world, random, new BlockPos(x, y, z));
        }
    }
}
