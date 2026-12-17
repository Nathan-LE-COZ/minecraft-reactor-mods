package com.newreactors.init;

import com.newreactors.block.ReactorControllerBlock;
import com.newreactors.block.ReactorTile;
import com.newreactors.core.NRBlock;
import com.newreactors.core.NRItemBlock;
import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Blocs du réacteur MK1 : casing et contrôleur. */
public final class ModReactors {

    public static Block CASING;
    /** Verre de réacteur (hublot dans la coque). */
    public static Block GLASS;
    public static ReactorControllerBlock CONTROLLER_MK1;
    public static com.newreactors.block.TurbineBlock TURBINE_MK1, TURBINE_MK2, TURBINE_MK3;
    public static ReactorControllerBlock CONTROLLER_MK2, CONTROLLER_MK3;
    public static Block CORE_CATCHER;
    /** Ports de coque : entrée d'eau (+ bore MK3), sortie de vapeur, accès aux assemblages. */
    public static com.newreactors.block.ReactorPortBlock WATER_PORT, STEAM_PORT, ACCESS_PORT, POWER_PORT, FUEL_IN_PORT, FUEL_OUT_PORT, NEBRIUM_PORT, NEBRIUM_OUT_PORT;
    /** Séparateur de vapeur : au-dessus de la cuve, obligatoire pour un réacteur MK2. */
    public static Block STEAM_SEPARATOR;
    /** Pressuriseur : au-dessus de la cuve, obligatoire pour un réacteur MK3. */
    public static Block PRESSURIZER;
    /** Condenseur (sortie turbine) et tour aéroréfrigérante (son refroidissement). */
    public static Block CONDENSER, COOLING_TOWER;
    /** Chaudière de démarrage : combustible + eau → vapeur propre (avant le premier réacteur). */
    public static Block FUEL_BOILER;
    public static com.newreactors.block.PowerBlock ALTERNATOR_COPPER, ALTERNATOR_ELECTRUM, ALTERNATOR_SUPERCONDUCTOR, SUBSTATION;

    /** Retombées de fusion : terre contaminée, trinitite (fond de cratère). */
    public static com.newreactors.block.RadioactiveBlock FALLOUT_SOIL, TRINITITE;

    private ModReactors() {}

    public static void register() {
        GameRegistry.registerTileEntity(ReactorTile.class, NewReactors.MODID + ":reactor");

        CASING = new com.newreactors.block.ReactorCasingBlock(Material.IRON, "reactor_casing", 5.0f, 2);
        CASING.setRegistryName(NewReactors.MODID, "reactor_casing");
        GameRegistry.register(CASING);
        GameRegistry.register(new NRItemBlock(CASING).setRegistryName(NewReactors.MODID, "reactor_casing"));

        FALLOUT_SOIL = simple(com.newreactors.block.RadioactiveBlock.soil(), "fallout_soil");
        TRINITITE = simple(com.newreactors.block.RadioactiveBlock.trinitite(), "trinitite");

        GLASS = new com.newreactors.block.ReactorGlassBlock("reactor_glass");
        GLASS.setRegistryName(NewReactors.MODID, "reactor_glass");
        GameRegistry.register(GLASS);
        GameRegistry.register(new NRItemBlock(GLASS).setRegistryName(NewReactors.MODID, "reactor_glass"));

        GameRegistry.registerTileEntity(com.newreactors.block.ReactorPortTile.class, NewReactors.MODID + ":reactor_port");
        WATER_PORT = port("reactor_water_port", com.newreactors.block.ReactorPortBlock.Kind.WATER);
        STEAM_PORT = port("reactor_steam_port", com.newreactors.block.ReactorPortBlock.Kind.STEAM);
        ACCESS_PORT = port("reactor_access_port", com.newreactors.block.ReactorPortBlock.Kind.ACCESS);
        POWER_PORT = port("reactor_power_port", com.newreactors.block.ReactorPortBlock.Kind.POWER);
        FUEL_IN_PORT = port("reactor_fuel_input_port", com.newreactors.block.ReactorPortBlock.Kind.FUEL_IN);
        FUEL_OUT_PORT = port("reactor_fuel_output_port", com.newreactors.block.ReactorPortBlock.Kind.FUEL_OUT);
        NEBRIUM_PORT = port("reactor_nebrium_port", com.newreactors.block.ReactorPortBlock.Kind.NEBRIUM);
        NEBRIUM_OUT_PORT = port("reactor_nebrium_output_port", com.newreactors.block.ReactorPortBlock.Kind.NEBRIUM_OUT);

        CONTROLLER_MK1 = controller("reactor_controller_mk1", com.newreactors.sim.reactor.ReactorTier.MK1);
        CONTROLLER_MK2 = controller("reactor_controller_mk2", com.newreactors.sim.reactor.ReactorTier.MK2);
        CONTROLLER_MK3 = controller("reactor_controller_mk3", com.newreactors.sim.reactor.ReactorTier.MK3);

        CORE_CATCHER = new com.newreactors.block.ReactorAuxBlock("core_catcher", 8.0f, com.newreactors.gui.GuiHandler.CORE_CATCHER, com.newreactors.block.CoreCatcherTile::new, true);
        CORE_CATCHER.setRegistryName(NewReactors.MODID, "core_catcher");
        GameRegistry.register(CORE_CATCHER);
        GameRegistry.register(new NRItemBlock(CORE_CATCHER).setRegistryName(NewReactors.MODID, "core_catcher"));

        STEAM_SEPARATOR = new com.newreactors.block.ReactorAuxBlock("steam_separator", 5.0f, com.newreactors.gui.GuiHandler.SEPARATOR, null, false);
        STEAM_SEPARATOR.setRegistryName(NewReactors.MODID, "steam_separator");
        GameRegistry.register(STEAM_SEPARATOR);
        GameRegistry.register(new NRItemBlock(STEAM_SEPARATOR).setRegistryName(NewReactors.MODID, "steam_separator"));

        PRESSURIZER = new com.newreactors.block.ReactorAuxBlock("pressurizer", 5.0f, com.newreactors.gui.GuiHandler.PRESSURIZER, com.newreactors.block.PressurizerTile::new, false);
        PRESSURIZER.setRegistryName(NewReactors.MODID, "pressurizer");
        GameRegistry.register(PRESSURIZER);
        GameRegistry.register(new NRItemBlock(PRESSURIZER).setRegistryName(NewReactors.MODID, "pressurizer"));

        GameRegistry.registerTileEntity(com.newreactors.block.CoreCatcherTile.class, NewReactors.MODID + ":core_catcher");
        GameRegistry.registerTileEntity(com.newreactors.block.PressurizerTile.class, NewReactors.MODID + ":pressurizer");
        GameRegistry.registerTileEntity(com.newreactors.block.CondenserTile.class, NewReactors.MODID + ":condenser");
        CONDENSER = new com.newreactors.block.CondenserBlock("condenser");
        CONDENSER.setRegistryName(NewReactors.MODID, "condenser");
        GameRegistry.register(CONDENSER);
        GameRegistry.register(new NRItemBlock(CONDENSER).setRegistryName(NewReactors.MODID, "condenser"));

        COOLING_TOWER = new NRBlock(Material.ROCK, "cooling_tower", 4.0f, 1);
        COOLING_TOWER.setRegistryName(NewReactors.MODID, "cooling_tower");
        GameRegistry.register(COOLING_TOWER);
        GameRegistry.register(new NRItemBlock(COOLING_TOWER).setRegistryName(NewReactors.MODID, "cooling_tower"));

        GameRegistry.registerTileEntity(com.newreactors.block.BoilerTile.class, NewReactors.MODID + ":fuel_boiler");
        FUEL_BOILER = simple(new com.newreactors.block.BoilerBlock("fuel_boiler"), "fuel_boiler");

        GameRegistry.registerTileEntity(com.newreactors.block.TurbineTile.class, NewReactors.MODID + ":turbine");
        TURBINE_MK1 = new com.newreactors.block.TurbineBlock("turbine_mk1", com.newreactors.sim.reactor.TurbineTier.MK1);
        TURBINE_MK1.setRegistryName(NewReactors.MODID, "turbine_mk1");
        GameRegistry.register(TURBINE_MK1);
        GameRegistry.register(new NRItemBlock(TURBINE_MK1).setRegistryName(NewReactors.MODID, "turbine_mk1"));
        TURBINE_MK2 = turbine("turbine_mk2", com.newreactors.sim.reactor.TurbineTier.MK2);
        TURBINE_MK3 = turbine("turbine_mk3", com.newreactors.sim.reactor.TurbineTier.MK3);

        GameRegistry.registerTileEntity(com.newreactors.block.PowerTile.class, NewReactors.MODID + ":power");
        ALTERNATOR_COPPER = power("alternator_copper", com.newreactors.block.PowerBlock.Role.ALTERNATOR, com.newreactors.sim.power.PowerChain.Coil.COPPER);
        ALTERNATOR_ELECTRUM = power("alternator_electrum", com.newreactors.block.PowerBlock.Role.ALTERNATOR, com.newreactors.sim.power.PowerChain.Coil.ELECTRUM);
        ALTERNATOR_SUPERCONDUCTOR = power("alternator_superconductor", com.newreactors.block.PowerBlock.Role.ALTERNATOR, com.newreactors.sim.power.PowerChain.Coil.SUPERCONDUCTOR);
        SUBSTATION = power("substation", com.newreactors.block.PowerBlock.Role.SUBSTATION, com.newreactors.sim.power.PowerChain.Coil.COPPER);
    }

    private static com.newreactors.block.PowerBlock power(String name, com.newreactors.block.PowerBlock.Role role, com.newreactors.sim.power.PowerChain.Coil coil) {
        com.newreactors.block.PowerBlock b = new com.newreactors.block.PowerBlock(name, role, coil);
        b.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(b);
        GameRegistry.register(new NRItemBlock(b).setRegistryName(NewReactors.MODID, name));
        return b;
    }

    private static <B extends net.minecraft.block.Block> B simple(B b, String name) {
        b.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(b);
        GameRegistry.register(new NRItemBlock(b).setRegistryName(NewReactors.MODID, name));
        return b;
    }

    private static com.newreactors.block.ReactorPortBlock port(String name, com.newreactors.block.ReactorPortBlock.Kind kind) {
        com.newreactors.block.ReactorPortBlock b = new com.newreactors.block.ReactorPortBlock(name, kind);
        b.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(b);
        GameRegistry.register(new NRItemBlock(b).setRegistryName(NewReactors.MODID, name));
        return b;
    }

    private static ReactorControllerBlock controller(String name, com.newreactors.sim.reactor.ReactorTier tier) {
        ReactorControllerBlock b = new ReactorControllerBlock(name, tier);
        b.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(b);
        GameRegistry.register(new NRItemBlock(b).setRegistryName(NewReactors.MODID, name));
        return b;
    }

    private static com.newreactors.block.TurbineBlock turbine(String name, com.newreactors.sim.reactor.TurbineTier tier) {
        com.newreactors.block.TurbineBlock b = new com.newreactors.block.TurbineBlock(name, tier);
        b.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(b);
        GameRegistry.register(new NRItemBlock(b).setRegistryName(NewReactors.MODID, name));
        return b;
    }
}
