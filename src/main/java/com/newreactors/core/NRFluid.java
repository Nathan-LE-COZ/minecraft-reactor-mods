package com.newreactors.core;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Fluide ou gaz du mod. Textures : newreactors:blocks/fluids/<name>_still / _flow. */
public class NRFluid extends Fluid {
    public NRFluid(String name, boolean gaseous, int density) {
        super(name,
              new ResourceLocation(NewReactors.MODID, "blocks/fluids/" + name + "_still"),
              new ResourceLocation(NewReactors.MODID, "blocks/fluids/" + name + "_flow"));
        setGaseous(gaseous);
        setDensity(density);
        setViscosity(gaseous ? 200 : 1000);
    }

    /** Enregistre le fluide dans le registre Forge (sans bloc ni seau pour l'instant). */
    public NRFluid register() {
        FluidRegistry.registerFluid(this);
        return this;
    }
}
