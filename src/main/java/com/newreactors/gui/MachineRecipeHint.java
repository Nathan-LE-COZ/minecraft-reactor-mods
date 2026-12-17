package com.newreactors.gui;

import com.newreactors.core.NewReactors;
import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.sim.chem.ChemEngine;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.MixRecipe;
import com.newreactors.sim.chem.NebriumChain;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Aide recettes du GUI machine (client) : lignes « entrées → sorties » et objets d'entrée
 * affichés en fantôme dans le slot vide. Reflète MachineTile.canRun / MixRecipe.
 */
public final class MachineRecipeHint {

    private MachineRecipeHint() {}

    /** Objets acceptés dans le slot d'entrée (fantôme), vide si la machine n'a que des fluides. */
    public static List<ItemStack> ghostInputs(MachineType type) {
        List<ItemStack> l = new ArrayList<>();
        switch (type) {
            case CRUSHER: add(l, ModItems.RAW_URANINITE, ModItems.RAW_NEBRIUM); break;
            case LEACHER: add(l, ModItems.CRUSHED_URANINITE); break;
            case CONVERTER: add(l, ModItems.YELLOWCAKE, ModItems.REPROCESSED_URANIUM_INGOT); break;
            case SINTER: add(l, ModItems.UO2_POWDER, ModItems.PU239_OXIDE_POWDER); break;
            case COOLING_POOL: add(l, ModItems.SPENT_FUEL_HOT); break;
            case PUREX: add(l, ModItems.SPENT_FUEL_COOLED); break;
            case FOUNDRY: add(l, ModItems.NEBRIUM_DUST); break;
            case DISTILLER:
            case MIXER:
                for (MixRecipe r : MixRecipe.forMachine(type)) {
                    ItemStack s = stack(r.itemIn);
                    if (s != null) l.add(s);
                }
                break;
            default: break;
        }
        return l;
    }

    /** Lignes de recettes, noms localisés. */
    public static List<String> lines(MachineType type) {
        List<String> l = new ArrayList<>();
        switch (type) {
            case CRUSHER:
                l.add(line(i(ModItems.RAW_URANINITE), i(ModItems.CRUSHED_URANINITE)));
                l.add(line(i(ModItems.RAW_NEBRIUM), i(ModItems.NEBRIUM_DUST)));
                break;
            case LEACHER:
                l.add(line(i(ModItems.CRUSHED_URANINITE) + " + " + f(ModFluids.SULFURIC_ACID, ChemEngine.ACID_PER_CRUSHED_MB),
                        i(ModItems.YELLOWCAKE)));
                break;
            case CONVERTER: {
                String hf = " + " + f(ModFluids.HYDROFLUORIC_ACID, ChemEngine.HF_PER_YELLOWCAKE_MB);
                String uf6 = f(ModFluids.UF6_NATURAL, ChemEngine.UF6_PER_YELLOWCAKE_MB);
                l.add(line(i(ModItems.YELLOWCAKE) + hf, uf6));
                l.add(line(i(ModItems.REPROCESSED_URANIUM_INGOT) + hf, uf6));
                l.add(line(f(ModFluids.UF6_ENRICHED, ChemEngine.UF6_PER_RECONVERSION_MB), i(ModItems.UO2_POWDER)));
                l.add(line(f(ModFluids.UF6_DEPLETED, ChemEngine.UF6_PER_RECONVERSION_MB), i(ModItems.DEPLETED_URANIUM_INGOT)));
                break;
            }
            case CENTRIFUGE:
                l.add(line(f(ModFluids.UF6_NATURAL, ChemEngine.CENTRIFUGE_BATCH_MB),
                        n(ModFluids.UF6_ENRICHED) + " + " + n(ModFluids.UF6_DEPLETED)));
                l.add(line(f(ModFluids.MOLTEN_NEBRIUM, NebriumChain.CENTRIFUGE_BATCH_MB),
                        n(ModFluids.ENRICHED_NEBRIUM) + " + " + n(ModFluids.DEPLETED_NEBRIUM) + " (MK3)"));
                break;
            case SINTER:
                l.add(line(i(ModItems.UO2_POWDER), i(ModItems.UO2_PELLET)));
                l.add(line(i(ModItems.PU239_OXIDE_POWDER) + " + " + f(ModFluids.UF6_DEPLETED, ChemEngine.UF6_PER_SINTER_BATCH_MB),
                        i(ModItems.MOX_PELLET)));
                break;
            case COOLING_POOL:
                l.add(line(i(ModItems.SPENT_FUEL_HOT), i(ModItems.SPENT_FUEL_COOLED)));
                break;
            case PUREX:
                l.add(line(i(ModItems.SPENT_FUEL_COOLED) + " + " + f(ModFluids.TBP_SOLVENT, ChemEngine.TBP_PER_PUREX_MB),
                        i(ModItems.REPROCESSED_URANIUM_INGOT) + " + " + i(ModItems.PU239_OXIDE_POWDER) + " + " + i(ModItems.VITRIFIED_WASTE)));
                break;
            case FOUNDRY:
                l.add(line(i(ModItems.NEBRIUM_DUST), n(ModFluids.MOLTEN_NEBRIUM)));
                break;
            case DISTILLER:
            case MIXER:
                for (MixRecipe r : MixRecipe.forMachine(type)) {
                    StringBuilder in = new StringBuilder();
                    ItemStack s = stack(r.itemIn);
                    if (s != null) in.append(s.getDisplayName()).append(" + ");
                    in.append(f(FluidRegistry.getFluid(r.fluidA), r.mbA));
                    if (r.fluidB != null) in.append(" + ").append(f(FluidRegistry.getFluid(r.fluidB), r.mbB));
                    l.add(line(in.toString(), f(FluidRegistry.getFluid(r.fluidOut), r.mbOut)));
                }
                break;
            default: break;
        }
        return l;
    }

    private static void add(List<ItemStack> l, Item... items) {
        for (Item it : items) if (it != null) l.add(new ItemStack(it));
    }

    private static ItemStack stack(String name) {
        if (name == null) return null;
        Item it = Item.REGISTRY.getObject(new ResourceLocation(NewReactors.MODID, name));
        if (it == null) it = Item.REGISTRY.getObject(new ResourceLocation("minecraft", name));
        return it == null ? null : new ItemStack(it);
    }

    private static String line(String in, String out) {
        return "\u00a77" + in + " \u00a78\u2192 \u00a7f" + out;
    }

    private static String i(Item it) {
        return it == null ? "?" : new ItemStack(it).getDisplayName();
    }

    private static String n(Fluid fl) {
        return fl == null ? "?" : fl.getLocalizedName(new FluidStack(fl, 1));
    }

    private static String f(Fluid fl, int mb) {
        return mb + " mB " + n(fl);
    }
}
