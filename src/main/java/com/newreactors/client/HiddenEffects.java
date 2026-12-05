package com.newreactors.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Effets de l'armure Nébrium invisibles : ni particules (posés sans particules côté serveur), ni icône HUD
 * (vanilla masque déjà les effets sans particules), ni liste à gauche de l'inventaire (ici).
 * Effet discret = ambiant + sans particules (balise de l'armure). Le temps de construire puis de dessiner l'écran
 * d'inventaire, ces effets sont retirés de la table client du joueur, puis remis : l'effet réel (serveur) ne change pas.
 */
public final class HiddenEffects {

    private final Map<Potion, PotionEffect> stash = new HashMap<>();

    public static boolean hidden(PotionEffect e) {
        return e.getIsAmbient() && !e.doesShowParticles();
    }

    @SuppressWarnings("unchecked")
    private static Map<Potion, PotionEffect> map(EntityLivingBase p) {
        return (Map<Potion, PotionEffect>) ReflectionHelper.getPrivateValue(EntityLivingBase.class, p,
                "activePotionsMap", "field_70713_bf");
    }

    private void hide(Object gui) {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (!(gui instanceof InventoryEffectRenderer) || p == null || !stash.isEmpty()) return;
        for (Iterator<Map.Entry<Potion, PotionEffect>> it = map(p).entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Potion, PotionEffect> e = it.next();
            if (hidden(e.getValue())) {
                stash.put(e.getKey(), e.getValue());
                it.remove();
            }
        }
    }

    private void restore() {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (stash.isEmpty()) return;
        if (p != null) {
            Map<Potion, PotionEffect> m = map(p);
            for (Map.Entry<Potion, PotionEffect> e : stash.entrySet()) m.putIfAbsent(e.getKey(), e.getValue());
        }
        stash.clear();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void initPre(GuiScreenEvent.InitGuiEvent.Pre e) { hide(e.getGui()); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void initPost(GuiScreenEvent.InitGuiEvent.Post e) { restore(); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void drawPre(GuiScreenEvent.DrawScreenEvent.Pre e) { hide(e.getGui()); }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void drawPost(GuiScreenEvent.DrawScreenEvent.Post e) { restore(); }
}
