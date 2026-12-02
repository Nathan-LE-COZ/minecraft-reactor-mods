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
    public static ReactorControllerBlock CONTROLLER_MK1;
    public static com.newreactors.block.TurbineBlock TURBINE_MK1;
    public static com.newreactors.block.PowerBlock ALTERNATOR_COPPER, ALTERNATOR_ELECTRUM, ALTERNATOR_SUPERCONDUCTOR, SUBSTATION;

    private ModReactors() {}

    public static void register() {
        GameRegistry.registerTileEntity(ReactorTile.class, NewReactors.MODID + ":reactor");

        CASING = new NRBlock(Material.IRON, "reactor_casing", 5.0f, 2);
        CASING.setRegistryName(NewReactors.MODID, "reactor_casing");
        GameRegistry.register(CASING);
        GameRegistry.register(new NRItemBlock(CASING).setRegistryName(NewReactors.MODID, "reactor_casing"));

        CONTROLLER_MK1 = new ReactorControllerBlock("reactor_controller_mk1");
        CONTROLLER_MK1.setRegistryName(NewReactors.MODID, "reactor_controller_mk1");
        GameRegistry.register(CONTROLLER_MK1);
        GameRegistry.register(new NRItemBlock(CONTROLLER_MK1).setRegistryName(NewReactors.MODID, "reactor_controller_mk1"));

        GameRegistry.registerTileEntity(com.newreactors.block.TurbineTile.class, NewReactors.MODID + ":turbine");
        TURBINE_MK1 = new com.newreactors.block.TurbineBlock("turbine_mk1");
        TURBINE_MK1.setRegistryName(NewReactors.MODID, "turbine_mk1");
        GameRegistry.register(TURBINE_MK1);
        GameRegistry.register(new NRItemBlock(TURBINE_MK1).setRegistryName(NewReactors.MODID, "turbine_mk1"));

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
}
