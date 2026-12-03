package com.newreactors.client.manual;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.newreactors.core.NewReactors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manuel de l'ingénieur. Contenu : assets/newreactors/manual/<langue>.json (fallback en_US).
 * Entrées JSON d'un chapitre : h, text, table, items, reactorModel, process, recipe, link, pagebreak, allRecipes.
 * Les recettes sont lues dans le CraftingManager / FurnaceRecipes (toujours à jour).
 */
public class GuiManual extends GuiScreen {

    private static final int W = 206;
    private static final int H = 222;
    private static final int CX = 10;
    private static final int CY = 26;
    private static final int CW = W - 2 * CX;
    private static final int CH = H - CY - 32;

    private static final ResourceLocation PANEL = new ResourceLocation(NewReactors.MODID, "textures/gui/engineer_manual.png");

    private static final ResourceLocation REACTOR_MODELS = new ResourceLocation(NewReactors.MODID, "textures/gui/manual_reactors.png");
    private static final int MODEL_WIDTH = 156;
    private static final int MODEL_HEIGHT = 92;
    private static final int MODEL_COUNT = 3;

    private static final int COL_TEXT = 0x282D25;
    private static final int COL_HEAD = 0x304834;
    private static final int COL_MUTED = 0x615B49;
    private static final int COL_LINK = 0x426038;

    /** Position mémorisée entre deux ouvertures. */
    private static int savedChapter;
    private static int savedPage;

    private final List<Chapter> chapters = new ArrayList<>();
    private final Map<String, int[]> itemPages = new HashMap<>();
    private final Deque<int[]> history = new ArrayDeque<>();
    private final List<Hot> hots = new ArrayList<>();
    private String bookTitle = "";
    private int chapter;
    private int page;
    private int left;
    private int top;
    private GuiButton prev;
    private GuiButton next;

    // ---- Modèle ------------------------------------------------------------

    private static final class Chapter {
        final String id;
        final String title;
        final ItemStack icon;
        final List<List<Elem>> pages = new ArrayList<>();

        Chapter(String id, String title, ItemStack icon) {
            this.id = id;
            this.title = title;
            this.icon = icon;
        }
    }

    /** Case affichée : alternatives (cycle 1 s) + étiquette optionnelle sous la case. */
    private static final class Slot {
        final List<ItemStack> options;
        final String label;

        Slot(List<ItemStack> options, String label) {
            this.options = options;
            this.label = label;
        }

        ItemStack current() {
            if (options.isEmpty()) return null;
            return options.get((int) ((Minecraft.getSystemTime() / 1000L) % options.size()));
        }
    }

    /** Zone survolable/cliquable enregistrée pendant le rendu. */
    private static final class Hot {
        final int x, y, w, h;
        final ItemStack stack;
        final String text;
        final int[] target;

        Hot(int x, int y, int w, int h, ItemStack stack, String text, int[] target) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.stack = stack; this.text = text; this.target = target;
        }

        boolean contains(int mx, int my) {
            return mx >= x && my >= y && mx < x + w && my < y + h;
        }
    }

    private abstract static class Elem {
        final int h;

        Elem(int h) { this.h = h; }

        abstract void draw(GuiManual g, int x, int y, int mx, int my);
    }

    // ---- Construction ------------------------------------------------------

    public GuiManual() {
        load();
        chapter = Math.min(savedChapter, chapters.size() - 1);
        page = Math.min(savedPage, chapters.get(chapter).pages.size() - 1);
    }

    private void load() {
        JsonObject root = ManualLoader.load();
        net.minecraft.client.gui.FontRenderer font = Minecraft.getMinecraft().fontRendererObj;
        Chapter index = new Chapter("contents", I18n.format("gui.newreactors.manual.contents"), null);
        chapters.add(index);
        if (root == null) {
            index.pages.add(new ArrayList<Elem>(Collections.singletonList(
                    textLine(I18n.format("gui.newreactors.manual.missing"), COL_TEXT))));
            return;
        }
        bookTitle = str(root, "title", "");
        JsonArray arr = root.has("chapters") ? root.getAsJsonArray("chapters") : new JsonArray();
        Map<String, Integer> ids = new HashMap<>();
        for (int i = 0; i < arr.size(); i++) {
            JsonObject c = arr.get(i).getAsJsonObject();
            String id = str(c, "id", "c" + i);
            ids.put(id, i + 1);
            chapters.add(new Chapter(id, str(c, "title", id), spec(str(c, "icon", "")).current()));
        }

        // Sommaire : intro du livre + un lien par chapitre
        Pager idx = new Pager(index);
        if (root.has("intro")) idx.text(font, root.get("intro").getAsString(), COL_TEXT);
        idx.space(4);
        for (int i = 1; i < chapters.size(); i++) idx.add(link(chapters.get(i).title, chapters.get(i).icon, new int[] {i, 0}));
        idx.add(textLine("", COL_TEXT));
        idx.text(font, "§o" + I18n.format("gui.newreactors.manual.hint"), COL_MUTED);
        idx.finish();

        // Les liens item -> recette sont résolus au rendu (itemPages), une seule passe suffit
        for (int i = 0; i < arr.size(); i++) {
            buildChapter(font, chapters.get(i + 1), i + 1, arr.get(i).getAsJsonObject(), ids);
        }
    }

    private void buildChapter(net.minecraft.client.gui.FontRenderer font, Chapter ch, int chIndex,
                              JsonObject c, Map<String, Integer> ids) {
        Pager p = new Pager(ch);
        JsonArray entries = c.has("entries") ? c.getAsJsonArray("entries") : new JsonArray();
        for (JsonElement el : entries) {
            JsonObject e = el.getAsJsonObject();
            if (e.has("h")) {
                p.header(textLine("§l" + e.get("h").getAsString(), COL_HEAD));
            } else if (e.has("link")) {
                Integer t = ids.get(e.get("link").getAsString());
                if (t != null) {
                    String label = str(e, "text", chapters.get(t).title);
                    p.add(link(label, null, new int[] {t, 0}));
                }
            } else if (e.has("text")) {
                p.text(font, e.get("text").getAsString(), COL_TEXT);
                p.space(4);
            } else if (e.has("table")) {
                JsonArray rows = e.getAsJsonArray("table");
                int[] widths = tableWidths(font, rows);
                for (int r = 0; r < rows.size(); r++) p.add(tableRow(font, rows.get(r).getAsJsonArray(), r == 0, widths));
                p.space(4);
            } else if (e.has("items")) {
                List<Slot> row = new ArrayList<>();
                for (JsonElement s : e.getAsJsonArray("items")) {
                    row.add(spec(s.getAsString()));
                    if (row.size() == 9) { p.add(slotRow(row)); row = new ArrayList<>(); }
                }
                if (!row.isEmpty()) p.add(slotRow(row));
                p.space(2);
            } else if (e.has("reactorModel")) {
                int tier = e.get("reactorModel").getAsInt();
                if (tier >= 1 && tier <= MODEL_COUNT) p.add(reactorModel(tier));
            } else if (e.has("process")) {
                JsonObject pr = e.getAsJsonObject("process");
                p.add(process(slots(pr, "in"), spec(str(pr, "machine", "")), slots(pr, "out")));
                if (pr.has("note")) p.text(font, "§o" + pr.get("note").getAsString(), COL_MUTED);
                p.space(4);
            } else if (e.has("recipe")) {
                Slot s = spec(e.get("recipe").getAsString());
                recipeBlock(p, s.current(), chIndex, false);
            } else if (e.has("pagebreak")) {
                p.pageBreak();
            } else if (e.has("allRecipes")) {
                allRecipes(font, p, chIndex);
            }
        }
        p.finish();
    }

    /** Toutes les recettes des items du mod, puis la liste des items sans recette d'établi/four. */
    private void allRecipes(net.minecraft.client.gui.FontRenderer font, Pager p, int chIndex) {
        // Index : toutes les icônes du mod, cliquables (renvoient vers la recette)
        List<Slot> all = new ArrayList<>();
        for (Item item : Item.REGISTRY) {
            if (item.getRegistryName() != null && NewReactors.MODID.equals(item.getRegistryName().getResourceDomain())) {
                all.add(new Slot(Collections.singletonList(new ItemStack(item)), null));
            }
        }
        List<Slot> line = new ArrayList<>();
        for (Slot s : all) {
            line.add(s);
            if (line.size() == 9) { p.add(slotRow(line)); line = new ArrayList<>(); }
        }
        if (!line.isEmpty()) p.add(slotRow(line));
        p.pageBreak();

        List<Slot> noRecipe = new ArrayList<>();
        for (Item item : Item.REGISTRY) {
            if (item.getRegistryName() == null || !NewReactors.MODID.equals(item.getRegistryName().getResourceDomain())) continue;
            ItemStack s = new ItemStack(item);
            if (ManualRecipes.forOutput(s).isEmpty()) {
                noRecipe.add(new Slot(Collections.singletonList(s), null));
            } else {
                recipeBlock(p, s, chIndex, true);
            }
        }
        if (!noRecipe.isEmpty()) {
            p.header(textLine("§l" + I18n.format("gui.newreactors.manual.norecipe"), COL_HEAD));
            List<Slot> row = new ArrayList<>();
            for (Slot s : noRecipe) {
                row.add(s);
                if (row.size() == 9) { p.add(slotRow(row)); row = new ArrayList<>(); }
            }
            if (!row.isEmpty()) p.add(slotRow(row));
        }
    }

    /** En-tête d'item + toutes ses recettes, gardés ensemble. register = référence pour les liens. */
    private void recipeBlock(Pager p, ItemStack s, int chIndex, boolean register) {
        if (s == null) return;
        List<ManualRecipes.Grid> grids = ManualRecipes.forOutput(s);
        List<Elem> block = new ArrayList<>();
        block.add(itemHeader(s));
        for (ManualRecipes.Grid g : grids) block.add(grid(g));
        if (grids.isEmpty()) block.add(textLine("§o" + I18n.format("gui.newreactors.manual.norecipe"), COL_MUTED));
        int pageIdx = p.block(block);
        if (register) itemPages.put(String.valueOf(s.getItem().getRegistryName()), new int[] {chIndex, pageIdx});
        p.space(4);
    }

    // ---- Pagination ----------------------------------------------------------

    /** Remplit les pages d'un chapitre ; un bloc n'est jamais coupé, un en-tête reste avec la suite. */
    private static final class Pager {
        final Chapter ch;
        List<Elem> cur = new ArrayList<>();
        int used;
        Elem pendingHeader;

        Pager(Chapter ch) { this.ch = ch; }

        void add(Elem e) {
            block(new ArrayList<>(Collections.singletonList(e)));
        }

        /** Ajoute un bloc insécable ; renvoie l'index de la page où il commence. */
        int block(List<Elem> b) {
            if (pendingHeader != null) {
                b.add(0, pendingHeader);
                pendingHeader = null;
            }
            int h = 0;
            for (Elem e : b) h += e.h;
            if (used > 0 && used + h > CH) newPage();
            cur.addAll(b);
            used += h;
            return ch.pages.size();
        }

        void header(Elem e) {
            flushHeader();
            pendingHeader = e;
        }

        /** Pose un en-tête resté seul (aucun contenu derrière). */
        void flushHeader() {
            Elem h = pendingHeader;
            pendingHeader = null;
            if (h != null) add(h);
        }

        void space(int h) {
            if (used > 0 && used + h <= CH) {
                cur.add(spacer(h));
                used += h;
            }
        }

        void text(net.minecraft.client.gui.FontRenderer font, String s, int color) {
            for (String line : font.listFormattedStringToWidth(s, CW)) add(textLine(line, color));
        }

        void pageBreak() {
            flushHeader();
            if (used > 0) newPage();
        }

        void newPage() {
            ch.pages.add(cur);
            cur = new ArrayList<>();
            used = 0;
        }

        void finish() {
            flushHeader();
            if (!cur.isEmpty() || ch.pages.isEmpty()) ch.pages.add(cur);
        }
    }

    // ---- Éléments ------------------------------------------------------------

    private static Elem spacer(int h) {
        return new Elem(h) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {}
        };
    }

    private static Elem textLine(final String s, final int color) {
        return new Elem(10) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                g.fontRendererObj.drawString(s, x, y, color);
            }
        };
    }

    /** Colonnes 2..n à la largeur de leur plus long texte ; la 1re prend le reste. */
    private static int[] tableWidths(net.minecraft.client.gui.FontRenderer font, JsonArray rows) {
        int n = 0;
        for (JsonElement r : rows) n = Math.max(n, r.getAsJsonArray().size());
        int[] w = new int[n];
        for (int r = 0; r < rows.size(); r++) {
            JsonArray cells = rows.get(r).getAsJsonArray();
            for (int i = 0; i < cells.size(); i++) {
                w[i] = Math.max(w[i], font.getStringWidth((r == 0 ? "§l" : "") + cells.get(i).getAsString()) + 5);
            }
        }
        int rest = 0;
        for (int i = 1; i < n; i++) rest += w[i];
        w[0] = Math.max(40, CW - rest);
        // trop large : on rabote les colonnes de droite à parts égales
        int over = w[0] + rest - CW;
        for (int i = 1; i < n && over > 0; i++) {
            int cut = Math.min(over, Math.max(0, w[i] - 24));
            w[i] -= cut;
            over -= cut;
        }
        return w;
    }

    private static Elem tableRow(final net.minecraft.client.gui.FontRenderer font, JsonArray cells, final boolean head,
                                 final int[] widths) {
        final String[] c = new String[cells.size()];
        for (int i = 0; i < c.length; i++) c[i] = cells.get(i).getAsString();
        return new Elem(head ? 12 : 10) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                if (head) drawRect(x, y, x + CW, y + 10, 0xFFE0E4CF);
                int cx = x;
                for (int i = 0; i < c.length && i < widths.length; i++) {
                    int w = widths[i];
                    String t = font.trimStringToWidth((head ? "§l" : "") + c[i], w - 3);
                    font.drawString(t, cx, y, head ? COL_HEAD : COL_TEXT);
                    cx += w;
                }
                if (head) drawRect(x, y + 10, x + CW, y + 11, 0xFF6D8559);
            }
        };
    }

    private Elem link(final String label, final ItemStack icon, final int[] target) {
        return new Elem(icon == null ? 11 : 18) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                boolean hover = mx >= x && mx < x + CW && my >= y && my < y + h;
                if (hover) drawRect(x, y, x + CW, y + h, 0xFFE2E8CE);
                int tx = x;
                if (icon != null) {
                    g.item(icon, x, y);
                    tx = x + 20;
                }
                int ty = icon == null ? y : y + 5;
                String caption = (hover ? "§n" : "") + "› " + label;
                g.fontRendererObj.drawString(g.fontRendererObj.trimStringToWidth(caption, x + CW - tx),
                        tx, ty, COL_LINK);
                g.hots.add(new Hot(x, y, CW, h, null, null, target));
            }
        };
    }

    private Elem itemHeader(final ItemStack s) {
        return new Elem(18) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                drawRect(x, y + 17, x + CW, y + 18, 0xFFB7AD95);
                g.item(s, x, y);
                g.fontRendererObj.drawString(g.fontRendererObj.trimStringToWidth("§l" + s.getDisplayName(), CW - 20),
                        x + 20, y + 4, COL_HEAD);
                g.hots.add(new Hot(x, y, 16, 16, s, null, null));
            }
        };
    }

    private Elem reactorModel(final int tier) {
        return new Elem(MODEL_HEIGHT) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                GlStateManager.color(1f, 1f, 1f, 1f);
                GlStateManager.enableBlend();
                g.mc.getTextureManager().bindTexture(REACTOR_MODELS);
                drawModalRectWithCustomSizedTexture(x + (CW - MODEL_WIDTH) / 2, y, 0,
                        (tier - 1) * MODEL_HEIGHT, MODEL_WIDTH, MODEL_HEIGHT,
                        MODEL_WIDTH, MODEL_HEIGHT * MODEL_COUNT);
                GlStateManager.disableBlend();
            }
        };
    }

    private Elem grid(final ManualRecipes.Grid gr) {
        return new Elem(gr.smelting ? 20 : 56) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                int ox = x + 4;
                if (gr.smelting) {
                    g.slot(new Slot(gr.cells.get(4), null), ox + 18, y + 1);
                    g.arrow(ox + 42, y + 5);
                    g.slot(new Slot(Collections.singletonList(gr.output), null), ox + 64, y + 1);
                    g.fontRendererObj.drawString(I18n.format("gui.newreactors.manual.smelting"), ox + 88, y + 6, COL_MUTED);
                    return;
                }
                for (int i = 0; i < 9; i++) g.slot(new Slot(gr.cells.get(i), null), ox + (i % 3) * 18, y + 1 + (i / 3) * 18);
                g.arrow(ox + 58, y + 23);
                g.slot(new Slot(Collections.singletonList(gr.output), null), ox + 80, y + 19);
                g.fontRendererObj.drawString(I18n.format("gui.newreactors.manual.crafting"), ox + 104, y + 24, COL_MUTED);
            }
        };
    }

    private Elem slotRow(final List<Slot> row) {
        boolean labels = false;
        for (Slot s : row) labels |= s.label != null;
        return new Elem(labels ? 30 : 20) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                for (int i = 0; i < row.size(); i++) g.slot(row.get(i), x + i * 20, y + 1);
            }
        };
    }

    private Elem process(final List<Slot> in, final Slot machine, final List<Slot> out) {
        boolean labels = machine.label != null;
        for (Slot s : in) labels |= s.label != null;
        for (Slot s : out) labels |= s.label != null;
        return new Elem(labels ? 30 : 20) {
            @Override void draw(GuiManual g, int x, int y, int mx, int my) {
                int cx = x;
                for (Slot s : in) { g.slot(s, cx, y + 1); cx += 20; }
                g.arrow(cx, y + 5);
                cx += 16;
                drawRect(cx - 1, y, cx + 19, y + 20, 0xFF6D8559);
                g.slot(machine, cx, y + 1);
                cx += 20;
                g.arrow(cx, y + 5);
                cx += 16;
                for (Slot s : out) { g.slot(s, cx, y + 1); cx += 20; }
            }
        };
    }

    // ---- Primitives de rendu -------------------------------------------------

    private void slot(Slot s, int x, int y) {
        drawRect(x, y, x + 18, y + 18, 0xFF505A4A);
        drawRect(x + 1, y + 1, x + 18, y + 18, 0xFFE4DECD);
        drawRect(x + 1, y + 1, x + 17, y + 17, 0xFFADB39D);
        ItemStack st = s.current();
        if (st != null) {
            item(st, x + 1, y + 1);
            hots.add(new Hot(x, y, 18, 18, st, null, targetFor(st)));
        }
        if (s.label != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 9, y + 20, 0);
            GlStateManager.scale(0.5f, 0.5f, 1f);
            fontRendererObj.drawString(s.label, -fontRendererObj.getStringWidth(s.label) / 2, 0, COL_MUTED);
            GlStateManager.popMatrix();
        }
    }

    private void item(ItemStack s, int x, int y) {
        GlStateManager.pushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableDepth();
        itemRender.renderItemAndEffectIntoGUI(s, x, y);
        itemRender.renderItemOverlayIntoGUI(fontRendererObj, s, x, y, null);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        GlStateManager.popMatrix();
    }

    private void arrow(int x, int y) {
        int c = 0xFF655A43;
        drawRect(x, y + 3, x + 8, y + 5, c);
        drawRect(x + 8, y, x + 9, y + 8, c);
        drawRect(x + 9, y + 1, x + 10, y + 7, c);
        drawRect(x + 10, y + 2, x + 11, y + 6, c);
        drawRect(x + 11, y + 3, x + 12, y + 5, c);
    }

    private int[] targetFor(ItemStack s) {
        if (s.getItem() == null || s.getItem().getRegistryName() == null) return null;
        return itemPages.get(String.valueOf(s.getItem().getRegistryName()));
    }

    // ---- Écran ---------------------------------------------------------------

    @Override
    public void initGui() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        buttonList.clear();
        prev = new ManualButton(0, left + 10, top + H - 25, 24, 16, "<");
        next = new ManualButton(2, left + W - 34, top + H - 25, 24, 16, ">");
        buttonList.add(prev);
        buttonList.add(new ManualButton(1, left + W / 2 - 40, top + H - 25, 80, 16, I18n.format("gui.newreactors.manual.contents")));
        buttonList.add(next);
        Keyboard.enableRepeatEvents(true);
    }

    private static final class ManualButton extends GuiButton {
        ManualButton(int id, int x, int y, int width, int height, String label) {
            super(id, x, y, width, height, label);
        }

        @Override
        public void drawButton(Minecraft mc, int mx, int my) {
            if (!visible) return;
            int x = xPosition;
            int y = yPosition;
            hovered = mx >= x && mx < x + width && my >= y && my < y + height;
            boolean highlight = enabled && hovered;
            drawRect(x, y, x + width, y + height, 0xFF121A15);
            drawRect(x + 1, y + 1, x + width - 1, y + height - 2,
                    highlight ? 0xFF566C4C : 0xFF363F37);
            drawRect(x + 1, y + 1, x + width - 1, y + 2,
                    highlight ? 0xFF9BAF7C : 0xFF626D5F);
            drawCenteredString(mc.fontRendererObj, displayString, x + width / 2, y + 4,
                    enabled ? 0xF6EDD8 : 0xA3AA9E);
        }
    }

    @Override
    public void onGuiClosed() {
        savedChapter = chapter;
        savedPage = page;
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        hots.clear();
        Chapter ch = chapters.get(chapter);
        prev.enabled = chapter > 0 || page > 0;
        next.enabled = chapter < chapters.size() - 1 || page < ch.pages.size() - 1;

        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.enableBlend();
        mc.getTextureManager().bindTexture(PANEL);
        drawModalRectWithCustomSizedTexture(left, top, 0, 0, W, H, W, H);
        GlStateManager.disableBlend();

        int tx = left + 11;
        if (ch.icon != null) {
            item(ch.icon, left + 9, top + 5);
            tx = left + 25;
        }
        String title = chapter == 0 && !bookTitle.isEmpty() ? bookTitle : ch.title;
        String num = (page + 1) + "/" + ch.pages.size();
        int numW = fontRendererObj.getStringWidth(num);
        fontRendererObj.drawString(fontRendererObj.trimStringToWidth(title, left + W - 12 - numW - tx), tx, top + 10, 0xF5ECD7);
        fontRendererObj.drawString(num, left + W - 11 - numW, top + 10, 0xBCD49F);

        int y = top + CY;
        for (Elem e : ch.pages.get(page)) {
            e.draw(this, left + CX, y, mx, my);
            y += e.h;
        }

        super.drawScreen(mx, my, partial);

        for (Hot h : hots) {
            if (!h.contains(mx, my)) continue;
            if (h.stack != null) renderToolTip(h.stack, mx, my);
            else if (h.text != null) drawHoveringText(Collections.singletonList(h.text), mx, my);
            break;
        }
    }

    @Override
    protected void actionPerformed(GuiButton b) {
        if (b.id == 0) flip(-1);
        else if (b.id == 2) flip(1);
        else if (b.id == 1) go(new int[] {0, 0});
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button == 1) { back(); return; }
        super.mouseClicked(mx, my, button);
        if (button != 0) return;
        for (Hot h : hots) {
            if (h.target != null && h.contains(mx, my)
                    && (h.target[0] != chapter || h.target[1] != page)) {
                go(h.target);
                return;
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int d = Mouse.getEventDWheel();
        if (d < 0) flip(1);
        else if (d > 0) flip(-1);
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_RIGHT) flip(1);
        else if (key == Keyboard.KEY_LEFT) flip(-1);
        else if (key == Keyboard.KEY_BACK) back();
        else if (key == mc.gameSettings.keyBindInventory.getKeyCode()) mc.displayGuiScreen(null);
        else super.keyTyped(c, key);
    }

    private void flip(int dir) {
        int p = page + dir;
        int c = chapter;
        if (p < 0) {
            if (c == 0) return;
            c--;
            p = chapters.get(c).pages.size() - 1;
        } else if (p >= chapters.get(c).pages.size()) {
            if (c >= chapters.size() - 1) return;
            c++;
            p = 0;
        }
        chapter = c;
        page = p;
    }

    private void go(int[] target) {
        history.push(new int[] {chapter, page});
        chapter = Math.max(0, Math.min(target[0], chapters.size() - 1));
        page = Math.max(0, Math.min(target[1], chapters.get(chapter).pages.size() - 1));
    }

    private void back() {
        if (history.isEmpty()) return;
        int[] t = history.pop();
        chapter = t[0];
        page = t[1];
    }

    // ---- JSON ----------------------------------------------------------------

    private static String str(JsonObject o, String k, String def) {
        return o.has(k) ? o.get(k).getAsString() : def;
    }

    private static List<Slot> slots(JsonObject o, String k) {
        List<Slot> l = new ArrayList<>();
        if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) l.add(spec(e.getAsString()));
        return l;
    }

    /** Spécification d'item : "modid:nom[@meta][*quantité][|étiquette]". */
    private static Slot spec(String s) {
        String label = null;
        int bar = s.indexOf('|');
        if (bar >= 0) {
            label = s.substring(bar + 1);
            s = s.substring(0, bar);
        }
        int count = 1;
        int star = s.indexOf('*');
        if (star >= 0) {
            count = parse(s.substring(star + 1), 1);
            s = s.substring(0, star);
        }
        int meta = 0;
        int at = s.indexOf('@');
        if (at >= 0) {
            meta = parse(s.substring(at + 1), 0);
            s = s.substring(0, at);
        }
        Item item = s.isEmpty() ? null : Item.getByNameOrId(s);
        if (item == null) return new Slot(Collections.<ItemStack>emptyList(), label);
        return new Slot(Collections.singletonList(new ItemStack(item, count, meta)), label);
    }

    private static int parse(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
