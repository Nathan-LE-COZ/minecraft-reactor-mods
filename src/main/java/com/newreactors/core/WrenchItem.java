package com.newreactors.core;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Clé d'ingénieur : accroupi + clic droit sur un bloc New Reactors = démontage immédiat.
 * Le bloc est lâché avec son contenu (inventaire de la machine ou du contrôleur).
 */
public class WrenchItem extends NRItem {

    public WrenchItem(String name) {
        super(name);
        setMaxStackSize(1);
    }

    @Override
    public EnumActionResult onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos,
                                      EnumHand hand, EnumFacing facing, float hx, float hy, float hz) {
        if (!player.isSneaking()) return EnumActionResult.PASS;
        Block block = world.getBlockState(pos).getBlock();
        if (block.getRegistryName() == null || !NewReactors.MODID.equals(block.getRegistryName().getResourceDomain())) {
            return EnumActionResult.PASS;
        }
        if (!world.isRemote) {
            world.destroyBlock(pos, true); // drops normaux + breakBlock (contenu)
        }
        return EnumActionResult.SUCCESS;
    }
}
