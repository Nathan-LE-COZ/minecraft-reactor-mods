package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import com.newreactors.material.MaterialNBT;
import com.newreactors.sim.chem.ChemEngine;
import com.newreactors.sim.chem.MachineType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * GUI machine, charte commune (docs/GUI_STYLE.md) : en-tête + LED, zone process (slots, flèche, %),
 * télémétrie, rack de jauges, boutons E/S et inventaire (PUREX compris).
 * Aide : recettes au survol de la flèche / du slot d'entrée vide (objets en fantôme), Maj+clic sur une jauge = vidange.
 * Fond par machine : textures/gui/machine_&lt;id&gt;.png ; positions : GuiLayouts (généré).
 */
public class GuiMachine extends GuiContainer {

    private static final int TEX_SIZE = 256;
    private static final int CHIP_IN = 0x3399FF, CHIP_OUT = 0xE6962E;
    private final ContainerMachine container;
    private final MachineType type;
    private final GuiLayouts.Machine layout;
    private final List<ItemStack> ghosts;
    private final ResourceLocation tex;
    private FlatButton btnIn, btnOut;

    public GuiMachine(ContainerMachine container, MachineType type) {
        super(container);
        this.container = container;
        this.type = type;
        this.layout = container.getLayout();
        this.tex = new ResourceLocation(NewReactors.MODID, "textures/gui/machine_" + type.id + ".png");
        this.ghosts = MachineRecipeHint.ghostInputs(type);
        this.xSize = GuiLayouts.MACHINE_W;
        this.ySize = GuiLayouts.MACHINE_H;
    }

    @Override
    public void initGui() {
        super.initGui();
        int y = guiTop + GuiLayouts.CONTROL_Y;
        btnIn = new FlatButton(ContainerMachine.BTN_FACE_IN, guiLeft + 5, y, 49, "", CHIP_IN);
        btnOut = new FlatButton(ContainerMachine.BTN_FACE_OUT, guiLeft + 56, y, 49, "", CHIP_OUT);
        buttonList.add(btnIn);
        buttonList.add(btnOut);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        String in = GuiReactor.faceName(container.getFaceIn()), out = GuiReactor.faceName(container.getFaceOut());
        btnIn.displayString = I18n.format("gui.newreactors.face_in_short", in);
        btnOut.displayString = I18n.format("gui.newreactors.face_out_short", out);
        btnIn.tooltip = I18n.format("gui.newreactors.face_in.tip", in);
        btnOut.tooltip = I18n.format("gui.newreactors.face_out.tip", out);
    }

    @Override
    protected void actionPerformed(net.minecraft.client.gui.GuiButton button) throws IOException {
        super.actionPerformed(button);
        Minecraft.getMinecraft().playerController.sendEnchantPacket(container.windowId, button.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1f, 1f, 1f, 1f);
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        drawModalRectWithCustomSizedTexture(guiLeft, guiTop, 0, 0, xSize, ySize, TEX_SIZE, TEX_SIZE);

        double progress = container.getProgressFraction();
        Minecraft.getMinecraft().getTextureManager().bindTexture(FlatButton.SPRITES);
        int w = (int) (24 * progress);
        if (w > 0) drawTexturedModalRect(guiLeft + layout.arrowX, guiTop + layout.arrowY,
                GuiLayouts.SPR_ARROW_U, GuiLayouts.SPR_ARROW_V, w, 16);

        for (int i = 0; i < layout.gauges.length; i++) {
            int src = layout.gauges[i], fx = guiLeft + layout.gaugeX[i];
            boolean energy = src == GuiLayouts.SRC_ENERGY;
            int fill = energy ? GuiLayouts.SPR_FILL_ENERGY_U : GuiLayouts.SPR_FILL_FLUID_U;
            int tint = energy ? -1 : GuiDraw.fluidColor(container.getFluidId(src));
            GuiDraw.gauge(fx, guiTop + GuiLayouts.FILL_Y0, GuiLayouts.FILL_H, fill, gaugeFraction(src), tint);
        }
        GuiDraw.led(this, guiLeft + 160, guiTop + 7, container.getStatusOrdinal());
        drawGhostInput();
    }

    /** Slot d'entrée vide : objet accepté en fantôme (cycle 1 s), voilé par un calque du fond de slot. */
    private void drawGhostInput() {
        int[] s0 = layout.slots[0];
        if (ghosts.isEmpty() || s0[0] == GuiLayouts.HIDDEN || container.getSlot(0).getHasStack()) return;
        ItemStack ghost = ghosts.get((int) (Minecraft.getSystemTime() / 1000L % ghosts.size()));
        int x = guiLeft + s0[0], y = guiTop + s0[1];
        net.minecraft.client.renderer.RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(ghost, x, y);
        net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
        GlStateManager.disableDepth();
        drawRect(x, y, x + 16, y + 16, 0xB0564B43);
        GlStateManager.enableDepth();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private double gaugeFraction(int src) {
        return src == GuiLayouts.SRC_ENERGY
                ? container.getEnergy() / (double) Math.max(1, container.getEnergyMax())
                : container.getTankAmount(src) / (double) Math.max(1, container.getTile().getTankCapacity());
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format("gui.newreactors.machine." + type.id), 18, 6, 0xFFFFFF);
        String pct = String.format("%.0f %%", container.getProgressFraction() * 100);
        int st = Math.max(0, Math.min(3, container.getStatusOrdinal()));
        centered(pct, layout.arrowX + 12, 60, GuiDraw.VALUE);

        screenLine(0, I18n.format("gui.newreactors.scr.state"), I18n.format("gui.newreactors.state." + st), GuiDraw.STATE_COLORS[st]);
        String[] l2 = line2();
        screenLine(1, l2[0], l2[1], GuiDraw.VALUE);
        screenLine(2, I18n.format("gui.newreactors.scr.cycle"), GuiDraw.duration(container.getRemainingTicks()), GuiDraw.VALUE);
    }

    private void centered(String text, int x, int y, int color) {
        fontRendererObj.drawString(text, x - fontRendererObj.getStringWidth(text) / 2, y, color);
    }

    private void screenLine(int i, String label, String value, int color) {
        int y = GuiLayouts.SCREEN_LINES_Y[i];
        fontRendererObj.drawString(label, 9, y, GuiDraw.LABEL);
        fontRendererObj.drawString(value, 100 - fontRendererObj.getStringWidth(value), y, color);
    }

    /** 2e ligne de l'écran, propre à la machine. */
    private String[] line2() {
        switch (layout.line2) {
            case GuiLayouts.LINE_TBP:
                return new String[] {I18n.format("gui.newreactors.scr.tbp"), ChemEngine.TBP_PER_PUREX_MB + " mB"};
            case GuiLayouts.LINE_ACID:
                return new String[] {I18n.format("gui.newreactors.scr.acid"), ChemEngine.ACID_PER_CRUSHED_MB + " mB"};
            case GuiLayouts.LINE_HF:
                return new String[] {I18n.format("gui.newreactors.scr.hf"), ChemEngine.HF_PER_YELLOWCAKE_MB + " mB"};
            case GuiLayouts.LINE_ENRICH:
                return new String[] {I18n.format("gui.newreactors.scr.enrich"),
                        String.format("%.1f %%", container.getTile().getTier().maxEnrichment)};
            case GuiLayouts.LINE_BURNUP: {
                ItemStack s = container.getSlot(0).getStack();
                return new String[] {I18n.format("gui.newreactors.scr.burnup"),
                        s == null ? "-" : String.format("%.1f", MaterialNBT.get(s).getBurnup())};
            }
            default: {
                int pct = (int) Math.round(100.0 * container.getEnergy() / Math.max(1, container.getEnergyMax()));
                return new String[] {I18n.format("gui.newreactors.scr.energy"), pct + " %"};
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        List<String> tip = null;
        int src0 = gaugeAt(mouseX, mouseY);
        if (src0 >= 0) {
            int src = src0;
            if (src == GuiLayouts.SRC_ENERGY) {
                tip = Collections.singletonList(I18n.format("gui.newreactors.energy", container.getEnergy(), container.getEnergyMax()));
            } else {
                String name = GuiDraw.fluidName(container.getFluidId(src));
                String key = src == GuiLayouts.SRC_IN ? "gui.newreactors.tank_in" : src == GuiLayouts.SRC_OUT ? "gui.newreactors.tank_out" : "gui.newreactors.tank_tails";
                tip = java.util.Arrays.asList(I18n.format(key) + " : " + (name == null ? I18n.format("gui.newreactors.empty") : name),
                        container.getTankAmount(src) + " / " + container.getTile().getTankCapacity() + " mB",
                        "\u00a78" + I18n.format("gui.newreactors.tank_dump.tip"));
            }
        }
        if (tip == null && overRecipeZone(mouseX, mouseY)) {
            tip = new java.util.ArrayList<>();
            tip.add(I18n.format("gui.newreactors.recipes"));
            tip.addAll(MachineRecipeHint.lines(type));
        }
        if (tip == null && GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, 160, 7, 6, 6)) {
            tip = Collections.singletonList(I18n.format("gui.newreactors.state." + Math.max(0, Math.min(3, container.getStatusOrdinal()))));
        }
        if (tip == null) {
            for (FlatButton b : new FlatButton[] {btnIn, btnOut}) {
                if (b.isMouseOver() && b.tooltip != null) tip = Collections.singletonList(b.tooltip);
            }
        }
        if (tip != null) drawHoveringText(tip, mouseX, mouseY);
    }

    /** Source GuiLayouts.SRC_* de la jauge sous la souris, -1 sinon. */
    private int gaugeAt(int mouseX, int mouseY) {
        for (int i = 0; i < layout.gauges.length; i++) {
            if (GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, layout.gaugeX[i], GuiLayouts.ICON_Y, 12,
                    GuiLayouts.GAUGE_Y1 - GuiLayouts.ICON_Y + 1)) return layout.gauges[i];
        }
        return -1;
    }

    /** Flèche de process, ou slot d'entrée vide. */
    private boolean overRecipeZone(int mouseX, int mouseY) {
        if (GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, layout.arrowX, layout.arrowY, 24, 16)) return true;
        int[] s0 = layout.slots[0];
        return s0[0] != GuiLayouts.HIDDEN && !container.getSlot(0).getHasStack()
                && GuiDraw.in(mouseX, mouseY, guiLeft, guiTop, s0[0], s0[1], 16, 16);
    }

    /** Maj+clic sur une jauge de fluide : vidange du réservoir (côté serveur). */
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        int src = gaugeAt(mouseX, mouseY);
        if (button == 0 && isShiftKeyDown() && src > GuiLayouts.SRC_ENERGY) {
            Minecraft.getMinecraft().playerController.sendEnchantPacket(container.windowId, ContainerMachine.BTN_DUMP + src);
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }
}
