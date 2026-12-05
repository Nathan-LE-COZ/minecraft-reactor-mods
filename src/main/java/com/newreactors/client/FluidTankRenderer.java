package com.newreactors.client;

import com.newreactors.block.FluidTankTile;
import com.newreactors.sim.fluid.FluidTransport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.VertexBuffer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.lwjgl.opengl.GL11;

/**
 * Fluide visible dans le réservoir : volume texturé (texture « repos » animée du fluide, teinte du fluide) dont la
 * hauteur suit le remplissage. Liquide posé au fond, gaz plaqué en haut ; translucide selon {@code FluidLook}.
 */
public class FluidTankRenderer extends TileEntitySpecialRenderer<FluidTankTile> {

    private static final double IN = 1.02 / 16.0, H = 1.0 - 2 * IN;

    @Override
    public void renderTileEntityAt(FluidTankTile te, double x, double y, double z, float partialTicks, int destroyStage) {
        FluidStack fs = te.getFluid();
        if (fs == null || fs.getFluid() == null) return;
        Fluid f = fs.getFluid();
        double lvl = FluidTransport.level(fs.amount, te.capacity());
        if (lvl <= 0) return;
        TextureAtlasSprite s = Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(f.getStill(fs).toString());
        int c = f.getColor(fs);
        boolean gas = f.isGaseous(fs);
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        boolean translucent = com.newreactors.sim.fluid.FluidLook.isTranslucent(f.getName());
        float a = 1f; // alpha porté par la texture du fluide
        double ya = gas ? 1 - IN - lvl * H : IN, yb = gas ? 1 - IN : IN + lvl * H;
        double xa = IN, xb = 1 - IN, za = IN, zb = 1 - IN;

        int light = te.getWorld().getCombinedLight(te.getPos(), f.getLuminosity(fs));
        int sky = (light >> 16) & 0xFFFF, block = light & 0xFFFF;

        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableCull();
        if (translucent) GlStateManager.depthMask(false);
        Tessellator t = Tessellator.getInstance();
        VertexBuffer v = t.getBuffer();
        v.begin(GL11.GL_QUADS, DefaultVertexFormats.BLOCK);
        double u0 = s.getInterpolatedU(xa * 16), u1 = s.getInterpolatedU(xb * 16);
        double w0 = s.getInterpolatedU(za * 16), w1 = s.getInterpolatedU(zb * 16);
        double v0 = s.getInterpolatedV((1 - yb) * 16), v1 = s.getInterpolatedV((1 - ya) * 16);
        // côtés (nord, sud, ouest, est)
        q(v, xb, ya, za, xa, ya, za, xa, yb, za, xb, yb, za, u0, u1, v0, v1, r, g, b, a, sky, block);
        q(v, xa, ya, zb, xb, ya, zb, xb, yb, zb, xa, yb, zb, u0, u1, v0, v1, r, g, b, a, sky, block);
        q(v, xa, ya, za, xa, ya, zb, xa, yb, zb, xa, yb, za, w0, w1, v0, v1, r, g, b, a, sky, block);
        q(v, xb, ya, zb, xb, ya, za, xb, yb, za, xb, yb, zb, w0, w1, v0, v1, r, g, b, a, sky, block);
        // dessus et dessous
        double tu0 = s.getInterpolatedU(xa * 16), tu1 = s.getInterpolatedU(xb * 16);
        double tv0 = s.getInterpolatedV(za * 16), tv1 = s.getInterpolatedV(zb * 16);
        flat(v, xa, xb, yb, za, zb, tu0, tu1, tv0, tv1, r, g, b, a, sky, block, true);
        flat(v, xa, xb, ya, za, zb, tu0, tu1, tv0, tv1, r, g, b, a, sky, block, false);
        t.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
        GlStateManager.popMatrix();
    }

    /** Face verticale : bas-gauche, bas-droit, haut-droit, haut-gauche vus de l'extérieur. */
    private static void q(VertexBuffer v, double x1, double y1, double z1, double x2, double y2, double z2,
                          double x3, double y3, double z3, double x4, double y4, double z4,
                          double ua, double ub, double va, double vb, float r, float g, float b, float a, int sky, int bl) {
        v.pos(x1, y1, z1).color(r, g, b, a).tex(ua, vb).lightmap(sky, bl).endVertex();
        v.pos(x2, y2, z2).color(r, g, b, a).tex(ub, vb).lightmap(sky, bl).endVertex();
        v.pos(x3, y3, z3).color(r, g, b, a).tex(ub, va).lightmap(sky, bl).endVertex();
        v.pos(x4, y4, z4).color(r, g, b, a).tex(ua, va).lightmap(sky, bl).endVertex();
    }

    private static void flat(VertexBuffer v, double xa, double xb, double y, double za, double zb,
                             double ua, double ub, double va, double vb, float r, float g, float b, float a,
                             int sky, int bl, boolean up) {
        if (up) {
            v.pos(xa, y, za).color(r, g, b, a).tex(ua, va).lightmap(sky, bl).endVertex();
            v.pos(xa, y, zb).color(r, g, b, a).tex(ua, vb).lightmap(sky, bl).endVertex();
            v.pos(xb, y, zb).color(r, g, b, a).tex(ub, vb).lightmap(sky, bl).endVertex();
            v.pos(xb, y, za).color(r, g, b, a).tex(ub, va).lightmap(sky, bl).endVertex();
        } else {
            v.pos(xa, y, za).color(r, g, b, a).tex(ua, va).lightmap(sky, bl).endVertex();
            v.pos(xb, y, za).color(r, g, b, a).tex(ub, va).lightmap(sky, bl).endVertex();
            v.pos(xb, y, zb).color(r, g, b, a).tex(ub, vb).lightmap(sky, bl).endVertex();
            v.pos(xa, y, zb).color(r, g, b, a).tex(ua, vb).lightmap(sky, bl).endVertex();
        }
    }
}
