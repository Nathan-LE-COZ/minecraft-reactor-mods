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
    }
}
