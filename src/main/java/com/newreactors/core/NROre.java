package com.newreactors.core;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

import java.util.Random;

/**
 * Minerai qui lâche un produit brut (uraninite brute, poudre de fluorite...) au lieu du bloc.
 * L'item est résolu par son nom au moment du drop : les items sont enregistrés après les blocs.
 * Fortune : +0..fortune exemplaires, comme les minerais vanilla.
 */
public class NROre extends NRBlock {

    private final String dropName;
    private final int min;
    private final int max;

    public NROre(String name, float hardness, int harvestLevel, String dropName, int min, int max) {
        super(Material.ROCK, name, hardness, harvestLevel);
        this.dropName = dropName;
        this.min = min;
        this.max = max;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        Item drop = Item.getByNameOrId(dropName);
        return drop != null ? drop : super.getItemDropped(state, rand, fortune);
    }

    @Override
    public int quantityDropped(Random random) {
        return min + (max > min ? random.nextInt(max - min + 1) : 0);
    }

    @Override
    public int quantityDroppedWithBonus(int fortune, Random random) {
        int bonus = fortune > 0 ? random.nextInt(fortune + 1) : 0;
        return quantityDropped(random) + bonus;
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        Random rand = world instanceof net.minecraft.world.World ? ((net.minecraft.world.World) world).rand : new Random();
        return MathHelper.getRandomIntegerInRange(rand, 1, 3);
    }
}
