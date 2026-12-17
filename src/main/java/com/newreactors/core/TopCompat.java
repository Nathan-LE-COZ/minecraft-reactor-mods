package com.newreactors.core;

import com.newreactors.block.FluidTankTile;
import com.newreactors.block.ReactorPortTile;
import com.newreactors.block.ReactorTile;
import com.newreactors.block.TurbineTile;
import com.newreactors.gui.Fmt;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.event.FMLInterModComms;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * The One Probe sans dépendance de compilation : IMC {@code getTheOneProbe}, puis fournisseur créé par
 * {@link Proxy} sur {@code mcjty.theoneprobe.api.IProbeInfoProvider}, texte ajouté par réflexion
 * ({@code IProbeInfo.text}). Toute erreur est journalisée et ignorée (pas de plantage si l'API change).
 */
public final class TopCompat implements com.google.common.base.Function<Object, Void> {

    public static void register() {
        if (Loader.isModLoaded("theoneprobe")) {
            FMLInterModComms.sendFunctionMessage("theoneprobe", "getTheOneProbe", TopCompat.class.getName());
        }
    }

    @Override
    public Void apply(Object probe) {
        try {
            Class<?> providerItf = Class.forName("mcjty.theoneprobe.api.IProbeInfoProvider");
            Object provider = Proxy.newProxyInstance(providerItf.getClassLoader(), new Class<?>[] {providerItf},
                    (self, m, args) -> {
                        switch (m.getName()) {
                            case "getID": return NewReactors.MODID + ":info";
                            case "addProbeInfo": addInfo(args[1], (World) args[3], args[5]); return null;
                            case "hashCode": return System.identityHashCode(self);
                            case "equals": return self == args[0];
                            case "toString": return "NewReactorsTopProvider";
                            default: return null;
                        }
                    });
            probe.getClass().getMethod("registerProvider", providerItf).invoke(probe, provider);
            NewReactors.logger.info("Compat : The One Probe branché");
        } catch (Throwable t) {
            NewReactors.logger.warn("Compat : The One Probe non branché ({})", t.toString());
        }
        return null;
    }

    private static void addInfo(Object info, World w, Object hit) {
        try {
            BlockPos pos = (BlockPos) hit.getClass().getMethod("getPos").invoke(hit);
            TileEntity te = w.getTileEntity(pos);
            List<String> lines = lines(te);
            if (lines.isEmpty()) return;
            Method text = info.getClass().getMethod("text", String.class);
            for (String l : lines) text.invoke(info, l);
        } catch (Throwable ignored) {
            // API différente : pas d'info, pas de plantage
        }
    }

    static List<String> lines(TileEntity te) {
        List<String> out = new ArrayList<>();
        if (te instanceof ReactorPortTile) te = ((ReactorPortTile) te).reactor();
        if (te instanceof ReactorTile) {
            ReactorTile r = (ReactorTile) te;
            if (!r.isValid()) { out.add("§cStructure invalide"); return out; }
            double h = r.getHeat();
            String col = h >= 80 ? "§c" : h >= 50 ? "§6" : "§a";
            out.add(col + Fmt.f("Chaleur %.0f %% (%.0f °C)", h, r.getCoreTemperature()));
            out.add(Fmt.f("Sortie %,d RF/t", r.getLastOutput()));
            if (r.isContained()) out.add("§eCorium retenu");
        } else if (te instanceof TurbineTile) {
            TurbineTile t = (TurbineTile) te;
            out.add(Fmt.f("Turbine %,d RF/t", t.getLastRf()));
            out.add(Fmt.f("Vapeur %,d / %,d mB", t.getSteamTank().getFluidAmount(), t.getSteamTank().getCapacity()));
        } else if (te instanceof FluidTankTile && te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null)) {
            IFluidHandler h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
            for (IFluidTankProperties p : h.getTankProperties()) {
                FluidStack s = p.getContents();
                out.add(s == null ? Fmt.f("Vide / %,d mB", p.getCapacity())
                        : Fmt.f("%s %,d / %,d mB", s.getLocalizedName(), s.amount, p.getCapacity()));
            }
        }
        return out;
    }
}
