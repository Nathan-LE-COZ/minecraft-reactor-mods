package com.newreactors.client;

import com.newreactors.client.manual.GuiManual;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.util.ScreenShotHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.io.File;

/**
 * Outil de dev (inactif sans -Dnewreactors.shots=&lt;dossier&gt;) : au menu principal, ouvre le manuel,
 * capture quelques doubles pages (chapitre:page) puis ferme le jeu. Sert à vérifier le rendu sans joueur.
 * Pages : -Dnewreactors.shots.pages=0:0,1:0,1:2 (défaut : sommaire et début du premier chapitre).
 */
public final class DevShots {

    private final File dir;
    private final String[] pages;
    private GuiManual gui;
    private int step;
    private int wait;

    private DevShots(File dir, String[] pages) {
        this.dir = dir;
        this.pages = pages;
    }

    public static void registerIfRequested() {
        String d = System.getProperty("newreactors.shots");
        if (d == null || d.isEmpty()) return;
        String p = System.getProperty("newreactors.shots.pages", "0:0,1:0,1:2");
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DevShots(new File(d), p.split(",")));
    }

    @SubscribeEvent
    public void tick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (gui == null) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            gui = new GuiManual();
            mc.displayGuiScreen(gui);
            show();
            return;
        }
        if (++wait < 20) return;
        wait = 0;
        dir.mkdirs();
        ScreenShotHelper.saveScreenshot(dir, "manual_" + step + ".png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        step++;
        if (step >= pages.length) {
            mc.shutdown();
            return;
        }
        show();
    }

    private void show() {
        String[] cp = pages[step].split(":");
        gui.devShow(Integer.parseInt(cp[0].trim()), Integer.parseInt(cp[1].trim()));
    }
}
