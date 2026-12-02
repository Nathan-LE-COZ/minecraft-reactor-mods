package com.newreactors.core;

import com.newreactors.init.ModItems;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/** Donne le Manuel de l'ingénieur à la première connexion du joueur (flag dans les données persistantes). */
public class ManualHandler {

    private static final String GIVEN_KEY = "nr_manual_given";

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer p = event.player;
        if (p.worldObj.isRemote || !NRConfig.giveManualOnFirstJoin) return;
        NBTTagCompound data = p.getEntityData();
        NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GIVEN_KEY)) return;
        persisted.setBoolean(GIVEN_KEY, true);
        data.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        ItemStack book = new ItemStack(ModItems.ENGINEER_MANUAL);
        if (!p.inventory.addItemStackToInventory(book)) p.dropItem(book, false);
        p.addChatMessage(new TextComponentTranslation("msg.newreactors.manual_given"));
    }
}
