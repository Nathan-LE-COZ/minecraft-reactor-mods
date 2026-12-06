package com.newreactors.block;

import com.newreactors.core.NRBlock;
import com.newreactors.sim.rad.FalloutModel;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Bloc radioactif laissé par une fusion : terre contaminée (retombées, redevient de la terre en ~30 min)
 * ou trinitite (fond du cratère vitrifié, permanente). Débit lu par {@code RadiationHandler.blockRate}.
 */
public class RadioactiveBlock extends NRBlock {

    private final double contactRate;
    private final boolean decays;

    public RadioactiveBlock(Material material, String name, float hardness, double contactRate, boolean decays,
                            SoundType sound, String tool) {
        super(material, name, hardness, 0);
        this.contactRate = contactRate;
        this.decays = decays;
        setSoundType(sound);
        setHarvestLevel(tool, 0);
        setTickRandomly(decays);
    }

    public static RadioactiveBlock soil() {
        return new RadioactiveBlock(Material.GROUND, "fallout_soil", 0.6f, FalloutModel.SOIL_MSV_PER_H, true,
                SoundType.GROUND, "shovel");
    }

    public static RadioactiveBlock trinitite() {
        return new RadioactiveBlock(Material.ROCK, "trinitite", 2.0f, FalloutModel.TRINITITE_MSV_PER_H, false,
                SoundType.GLASS, "pickaxe");
    }

    /** Débit au contact (mSv/h). */
    public double getContactRate() {
        return contactRate;
    }

    @Override
    public void updateTick(World w, BlockPos pos, IBlockState state, Random rand) {
        if (decays && !w.isRemote && rand.nextInt(FalloutModel.SOIL_DECAY_ONE_IN) == 0) {
            w.setBlockState(pos, Blocks.DIRT.getDefaultState());
        }
    }
}
