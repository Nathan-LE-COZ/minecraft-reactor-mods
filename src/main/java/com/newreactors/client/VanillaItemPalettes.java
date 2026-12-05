package com.newreactors.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.IPerspectiveAwareModel;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.vecmath.Matrix4f;

/** Reuses the active vanilla sprites and applies material palettes in the client atlas. */
public final class VanillaItemPalettes {
    private static final String IRON = "iron_ingot";
    private static final String REDSTONE = "redstone_dust";
    private final Map<String, PaletteSprite> sprites = new LinkedHashMap<>();
    /** Gaz : surface seule (pas de coulures sur le seau) + volutes qui montent. */
    private static final java.util.Set<String> GASES = new java.util.HashSet<>(java.util.Arrays.asList(
            "uf6_natural", "uf6_enriched", "uf6_depleted", "hydrofluoric_acid", "clean_steam", "contaminated_steam", "exhaust_steam"));
    /** Volutes au-dessus du seau (x, y, alpha) sur une grille 16×16 : deux filets ondulés. */
    static final int[][] WISPS = {{4, 2, 200}, {5, 1, 160}, {6, 0, 110}, {11, 2, 200}, {10, 1, 160}, {11, 0, 110}};

    public VanillaItemPalettes() {
        ingot("steel", 0x3D4245, 0x656D72, 0x8E979B, 0xAEB7B9, 0xD5DCDD);
        ingot("alloy_steel", 0x2C3542, 0x465365, 0x627389, 0x859CB2, 0xAECDDE);
        ingot("high_pressure_steel", 0x202429, 0x393E44, 0x545C60, 0x737C81, 0xA8B2B4);
        ingot("inconel", 0x4D4A3E, 0x7C765E, 0xA29B7F, 0xC5BEA1, 0xE2D9BF);
        ingot("tin", 0x5F5A53, 0x989185, 0xBEB8A8, 0xDCD6C8, 0xEDE8DC);
        ingot("silver", 0x525C65, 0x8F9EA7, 0xBFCCD1, 0xE4ECEE, 0xFFFFFF);
        ingot("titanium", 0x45394D, 0x64556F, 0x897694, 0xB2A1BC, 0xDBCDDF);
        ingot("zirconium", 0x514A48, 0x746A66, 0x978D87, 0xB3ABA5, 0xD2C9C4);
        ingot("zircaloy", 0x475649, 0x6C7D68, 0x9CAE93, 0xBACEB0, 0xD9E7CE);
        ingot("chromium", 0x364B61, 0x5F7C96, 0x91B7CE, 0xB6E0F0, 0xF4FEFF);
        ingot("lead", 0x282C38, 0x3D4A59, 0x565F70, 0x748192, 0x929DAC);
        ingot("nickel", 0x53543E, 0x808162, 0xA6AA82, 0xC3C6A3, 0xE2E4C5);
        ingot("copper", 0x623324, 0x935038, 0xBE7149, 0xDF9363, 0xFFD1A0);
        ingot("electrum", 0x68552D, 0xA78A4C, 0xCFAD68, 0xEBCF93, 0xFFEBBF);
        ingot("boron", 0x241C19, 0x3E2E27, 0x654E3F, 0x866C59, 0xB29272);
        ingot("depleted_uranium", 0x172319, 0x203420, 0x3C503C, 0x607460, 0x889A83);
        ingot("reprocessed_uranium", 0x142511, 0x2A522A, 0x466E46, 0x6A926A, 0x9BB08A);
        ingot("nebrium", 0x3A0A0E, 0x6E1218, 0xA51C22, 0xD8342E, 0xFF7A66);
        dust("graphite", 0x20272B, 0x353D43, 0x505A60, 0x68757A, 0xC4D2D7);
        dust("uo2_powder", 0x1A1310, 0x362721, 0x4B362B, 0x684938, 0xB37950);
        dust("boron_carbide_powder", 0x121619, 0x25282B, 0x35383B, 0x474B4D, 0x959D9E);
        dust("pu239_oxide_powder", 0x2B2C21, 0x49452C, 0x66613E, 0x837B4D, 0xD7D57A);
        dust("yellowcake", 0x70461D, 0xA26B28, 0xCE953A, 0xEEB947, 0xFFE6A1);
        dust("boron_dust", 0x3B2820, 0x684634, 0x8F654B, 0xAB7D59, 0xE5C4A0);
        dust("fluorite_dust", 0x534263, 0x806693, 0xAE91C2, 0xCCAFE0, 0xF9ECFF);
        dust("sulfur_dust", 0x67551C, 0x9E8125, 0xD4B52F, 0xEACB42, 0xFFF8A0);
        dust("baryte_dust", 0x5F5B52, 0x8C877A, 0xB7B1A3, 0xD8D1C1, 0xFFFFFF);
        dust("nebrium_dust", 0x2E0A0C, 0x5C1418, 0x8E2024, 0xC0302C, 0xF07060);
        for (String fluid : new String[] {"uf6_natural", "uf6_enriched", "uf6_depleted", "sulfuric_acid",
                "hydrofluoric_acid", "tbp_solvent", "boric_acid", "demineralized_water", "clean_steam",
                "contaminated_steam", "exhaust_steam", "molten_nebrium", "enriched_nebrium", "depleted_nebrium"}) {
            sprites.put(fluid + "_bucket", new BucketSprite(fluid, GASES.contains(fluid)));
        }
    }

    private void ingot(String material, int... palette) {
        String item = material + "_ingot";
        sprites.put(item, new PaletteSprite(item, IRON, palette));
    }

    private void dust(String item, int... palette) {
        sprites.put(item, new PaletteSprite(item, REDSTONE, palette));
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre event) {
        if (event.getMap() != Minecraft.getMinecraft().getTextureMapBlocks()) return;
        for (PaletteSprite sprite : sprites.values()) event.getMap().setTextureEntry(sprite);
    }

    @SubscribeEvent
    public void bake(ModelBakeEvent event) {
        TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        for (Map.Entry<String, PaletteSprite> entry : sprites.entrySet()) {
            PaletteSprite sprite = entry.getValue();
            if (atlas.getAtlasSprite(sprite.getIconName()) != sprite) continue;
            ModelResourceLocation location = new ModelResourceLocation(NewReactors.MODID + ":" + entry.getKey(), "inventory");
            IBakedModel original = event.getModelRegistry().getObject(location);
            if (original == null) continue;
            ResourceLocation layer = new ResourceLocation(sprite.getIconName());
            ItemLayerModel model = new ItemLayerModel(ImmutableList.of(layer), original.getOverrides());
            IBakedModel baked = model.bake(model.getDefaultState(), DefaultVertexFormats.ITEM,
                    key -> atlas.getAtlasSprite(key.toString()));
            event.getModelRegistry().putObject(location, new IPerspectiveAwareModel.MapWrapper(baked, ImmutableMap.of()) {
                @Override
                public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
                    if (original instanceof IPerspectiveAwareModel) {
                        return Pair.of(this, ((IPerspectiveAwareModel) original).handlePerspective(type).getRight());
                    }
                    return IPerspectiveAwareModel.MapWrapper.handlePerspective(this,
                            IPerspectiveAwareModel.MapWrapper.getTransforms(original.getItemCameraTransforms()), type);
                }
            });
        }
    }

    private static class PaletteSprite extends TextureAtlasSprite {
        private final ResourceLocation vanilla;
        private final int[] palette;

        PaletteSprite(String name, String vanilla, int[] palette) {
            super(NewReactors.MODID + ":items/vanilla_palette/" + name);
            this.vanilla = new ResourceLocation("minecraft", "textures/items/" + vanilla + ".png");
            this.palette = palette;
        }

        @Override
        public boolean hasCustomLoader(IResourceManager resources, ResourceLocation location) {
            return true;
        }

        @Override
        public boolean load(IResourceManager resources, ResourceLocation location) {
            try (IResource image = resources.getResource(vanilla)) {
                BufferedImage source = TextureUtil.readBufferedImage(image.getInputStream());
                // Leave the original mod model in place for unsupported animated resource-pack sprites.
                if (source == null || source.getWidth() != source.getHeight()) return true;
                int size = source.getWidth();
                if (Integer.bitCount(size) != 1) return true;
                int[] pixels = source.getRGB(0, 0, size, size, null, 0, size);
                recolor(pixels, palette);
                setIconWidth(size);
                setIconHeight(size);
                // Sized on the mipmap setting, not the sprite: generateMipmapData reads every level up to it.
                int levels = Math.max(Integer.numberOfTrailingZeros(size), Minecraft.getMinecraft().gameSettings.mipmapLevels) + 1;
                int[][] mipmaps = new int[levels][];
                mipmaps[0] = pixels;
                setFramesTextureData(Collections.singletonList(mipmaps));
                return false;
            } catch (IOException ignored) {
                return true;
            }
        }
    }

    /**
     * Seau du mod = seau d'eau vanilla (pack de ressources actif) pixel pour pixel ; seuls les pixels d'eau
     * (ceux qui diffèrent du seau vide) prennent les teintes de la texture de repos du fluide.
     */
    private static final class BucketSprite extends PaletteSprite {
        private final ResourceLocation still;
        private final boolean gas;

        BucketSprite(String fluid, boolean gas) {
            super(fluid + "_bucket", "bucket_water", null);
            this.gas = gas;
            this.still = new ResourceLocation(NewReactors.MODID, "textures/blocks/fluids/" + fluid + "_still.png");
        }

        @Override
        public boolean load(IResourceManager resources, ResourceLocation location) {
            try (IResource water = resources.getResource(new ResourceLocation("minecraft", "textures/items/bucket_water.png"));
                 IResource empty = resources.getResource(new ResourceLocation("minecraft", "textures/items/bucket_empty.png"));
                 IResource fluid = resources.getResource(still)) {
                BufferedImage w = TextureUtil.readBufferedImage(water.getInputStream());
                BufferedImage e = TextureUtil.readBufferedImage(empty.getInputStream());
                BufferedImage f = TextureUtil.readBufferedImage(fluid.getInputStream());
                if (w == null || e == null || f == null) return true;
                int size = w.getWidth();
                if (w.getHeight() != size || e.getWidth() != size || e.getHeight() != size || Integer.bitCount(size) != 1) return true;
                int[] pixels = w.getRGB(0, 0, size, size, null, 0, size);
                int[] base = e.getRGB(0, 0, size, size, null, 0, size);
                boolean[] mask = new boolean[pixels.length];
                for (int i = 0; i < pixels.length; i++) mask[i] = pixels[i] != base[i] && (pixels[i] >>> 24) != 0;
                int fw = f.getWidth();
                int[] palette = quantiles(f.getRGB(0, 0, fw, fw, null, 0, fw), 5);
                if (gas) {
                    // coulures (sous la surface, y >= 7/16) remises en métal vanilla
                    int surface = size * 7 / 16;
                    for (int i = surface * size; i < pixels.length; i++) if (mask[i]) { pixels[i] = base[i]; mask[i] = false; }
                }
                recolor(pixels, palette, mask);
                if (gas) {
                    int k = size / 16;
                    for (int[] wp : WISPS) {
                        for (int dy = 0; dy < k; dy++) for (int dx = 0; dx < k; dx++) {
                            int i = (wp[1] * k + dy) * size + wp[0] * k + dx;
                            if ((pixels[i] >>> 24) == 0) pixels[i] = (wp[2] << 24) | palette[3];
                        }
                    }
                }
                setIconWidth(size);
                setIconHeight(size);
                int levels = Math.max(Integer.numberOfTrailingZeros(size), Minecraft.getMinecraft().gameSettings.mipmapLevels) + 1;
                int[][] mipmaps = new int[levels][];
                mipmaps[0] = pixels;
                setFramesTextureData(Collections.singletonList(mipmaps));
                return false;
            } catch (IOException | RuntimeException ignored) {
                return true;
            }
        }
    }

    /** n couleurs (RGB opaque) prises du plus sombre au plus clair dans une texture. */
    static int[] quantiles(int[] pixels, int n) {
        java.util.List<Integer> c = new java.util.ArrayList<>();
        for (int p : pixels) if ((p >>> 24) != 0) c.add(p & 0xFFFFFF);
        if (c.isEmpty()) c.add(0x808080);
        c.sort((a, b) -> Integer.compare(brightness(a), brightness(b)));
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = c.get((int) Math.round((0.05 + 0.9 * i / (n - 1)) * (c.size() - 1)));
        return out;
    }

    static void recolor(int[] pixels, int[] palette) {
        recolor(pixels, palette, null);
    }

    /** mask null = tous les pixels opaques. */
    static void recolor(int[] pixels, int[] palette, boolean[] mask) {
        int min = 255;
        int max = 0;
        for (int i0 = 0; i0 < pixels.length; i0++) {
            int pixel = pixels[i0];
            if ((pixel >>> 24) == 0 || (mask != null && !mask[i0])) continue;
            int value = brightness(pixel);
            min = Math.min(min, value);
            max = Math.max(max, value);
        }
        int range = Math.max(1, max - min);
        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int alpha = pixel & 0xFF000000;
            if (alpha == 0 || (mask != null && !mask[i])) continue;
            int level = (brightness(pixel) - min) * (palette.length - 1);
            int lower = level / range;
            int upper = Math.min(palette.length - 1, lower + 1);
            pixels[i] = alpha | blend(palette[lower], palette[upper], level % range, range);
        }
    }

    private static int brightness(int color) {
        return Math.max(color & 255, Math.max((color >>> 8) & 255, (color >>> 16) & 255));
    }

    private static int blend(int first, int second, int weight, int range) {
        int color = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = (first >>> shift) & 255;
            int b = (second >>> shift) & 255;
            color |= ((a * (range - weight) + b * weight + range / 2) / range) << shift;
        }
        return color;
    }
}
