package com.newreactors.core;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

/** Manuel de l'ingénieur : clic droit = ouvre le livre (GUI client, aucun conteneur serveur). */
public class ManualItem extends NRItem {

    public ManualItem(String name) {
        super(name);
        setMaxStackSize(1);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(ItemStack stack, World world, EntityPlayer player, EnumHand hand) {
        if (world.isRemote) NewReactors.proxy.openManual();
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
