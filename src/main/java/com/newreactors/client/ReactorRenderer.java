package com.newreactors.client;

import com.newreactors.block.ReactorTile;
import com.newreactors.core.NewReactors;
import com.newreactors.sim.reactor.RodLayout;
import java.util.List;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.VertexBuffer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.opengl.GL11;

/**
 * Barres visibles dans le réacteur formé (à travers le verre) : barres de combustible jaunes, lumineuses en
 * production, et barres de contrôle grises qui descendent du haut selon leur insertion.
 */
public class ReactorRenderer extends TileEntitySpecialRenderer<ReactorTile> {

    private static final ResourceLocation FUEL = new ResourceLocation(NewReactors.MODID, "textures/models/fuel_rod.png");
    private static final ResourceLocation CONTROL = new ResourceLocation(NewReactors.MODID, "textures/models/control_rod.png");
    private static final double FUEL_R = 0.30;
    private static final double CONTROL_R = 0.32;

    @Override
    public void renderTileEntityAt(ReactorTile te, double x, double y, double z, float partialTicks, int destroyStage) {
        if (!te.isValid() || te.getInteriorMin() == null || te.getWorld() == null) return;
        BlockPos min = te.getInteriorMin(), max = te.getInteriorMax();
        int w = max.getX() - min.getX() + 1, d = max.getZ() - min.getZ() + 1;
        List<int[]> cols = RodLayout.columns(w, d);
        int loaded = RodLayout.loadedColumns(cols.size(), te.getVisualAssemblies(), te.getFuelSlots());
        double ins = Math.max(0, Math.min(1, te.getVisualInsertion()));
        if (loaded == 0 && ins <= 0) return;

        BlockPos p = te.getPos();
        double y0 = min.getY(), y1 = max.getY() + 1, ctrl = (y1 - y0) * ins;

        GlStateManager.pushMatrix();
        GlStateManager.translate(x - p.getX(), y - p.getY(), z - p.getZ());
        GlStateManager.disableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1f, 1f, 1f, 1f);
        if (te.isVisualActive()) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240f, 240f);
        } else {
            int l = te.getWorld().getCombinedLight(min, 0);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, l % 65536, l / 65536);
        }
        float bright = te.isVisualActive() ? 1.0f : 0.6f;

        if (loaded > 0 && ctrl < y1 - y0) {
            bindTexture(FUEL);
            for (int i = 0; i < loaded; i++) {
                int[] c = cols.get(i);
                double cx = min.getX() + c[0] + 0.5, cz = min.getZ() + c[1] + 0.5;
                box(cx, y0, cz, FUEL_R, y1 - ctrl, bright);
            }
        }
        if (ctrl > 0) {
            bindTexture(CONTROL);
            for (int[] c : cols) {
                double cx = min.getX() + c[0] + 0.5, cz = min.getZ() + c[1] + 0.5;
                box(cx, y1 - ctrl, cz, CONTROL_R, y1, 0.85f);
            }
        }

        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    /** Colonne carrée de demi-largeur r, de ya à yb ; texture répétée tous les blocs en hauteur. */
    private static void box(double cx, double ya, double cz, double r, double yb, float b) {
        double xa = cx - r, xb = cx + r, za = cz - r, zb = cz + r;
        double h = yb - ya;
        Tessellator t = Tessellator.getInstance();
        VertexBuffer v = t.getBuffer();
        v.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        // nord (z min)
        quad(v, xb, ya, za, xa, ya, za, xa, yb, za, xb, yb, za, h, b);
        // sud (z max)
        quad(v, xa, ya, zb, xb, ya, zb, xb, yb, zb, xa, yb, zb, h, b);
        // ouest (x min)
        quad(v, xa, ya, za, xa, ya, zb, xa, yb, zb, xa, yb, za, h, b);
        // est (x max)
        quad(v, xb, ya, zb, xb, ya, za, xb, yb, za, xb, yb, zb, h, b);
        // dessus et dessous
        float bt = b * 0.9f;
        v.pos(xa, yb, za).tex(0, 0).color(bt, bt, bt, 1f).endVertex();
        v.pos(xa, yb, zb).tex(0, 1).color(bt, bt, bt, 1f).endVertex();
        v.pos(xb, yb, zb).tex(1, 1).color(bt, bt, bt, 1f).endVertex();
        v.pos(xb, yb, za).tex(1, 0).color(bt, bt, bt, 1f).endVertex();
        v.pos(xa, ya, za).tex(0, 0).color(bt, bt, bt, 1f).endVertex();
        v.pos(xb, ya, za).tex(1, 0).color(bt, bt, bt, 1f).endVertex();
        v.pos(xb, ya, zb).tex(1, 1).color(bt, bt, bt, 1f).endVertex();
        v.pos(xa, ya, zb).tex(0, 1).color(bt, bt, bt, 1f).endVertex();
        t.draw();
    }

    /** Face verticale : coins bas-gauche, bas-droit, haut-droit, haut-gauche vus de l'extérieur. */
    private static void quad(VertexBuffer v, double x1, double y1, double z1, double x2, double y2, double z2,
                             double x3, double y3, double z3, double x4, double y4, double z4, double h, float b) {
        v.pos(x1, y1, z1).tex(0, h).color(b, b, b, 1f).endVertex();
        v.pos(x2, y2, z2).tex(1, h).color(b, b, b, 1f).endVertex();
        v.pos(x3, y3, z3).tex(1, 0).color(b, b, b, 1f).endVertex();
        v.pos(x4, y4, z4).tex(0, 0).color(b, b, b, 1f).endVertex();
    }

    @Override
    public boolean isGlobalRenderer(ReactorTile te) {
        return true;
    }
}
