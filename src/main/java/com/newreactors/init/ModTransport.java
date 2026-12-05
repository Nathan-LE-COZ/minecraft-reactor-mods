package com.newreactors.init;

import com.newreactors.block.BatteryBlock;
import com.newreactors.block.BatteryTile;
import com.newreactors.block.ConduitBlock;
import com.newreactors.block.ConduitTile;
import com.newreactors.core.NRItemBlock;
import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Raccordements : tuyau (acier, Nébrium), réservoirs, arbre de transmission, ligne HT, câble BT, câble d'objets et extracteur ; batteries. */
public final class ModTransport {

    public static ConduitBlock NEBRIUM_PIPE;
    public static com.newreactors.block.FluidTankBlock FLUID_TANK, NEBRIUM_TANK;
    public static ConduitBlock FLUID_PIPE, DRIVE_SHAFT, HV_CABLE, LV_CABLE, ITEM_CABLE;
    public static com.newreactors.block.ItemExtractorBlock ITEM_EXTRACTOR;
    public static BatteryBlock BATTERY, CREATIVE_BATTERY;

    private ModTransport() {}

    public static void register() {
        GameRegistry.registerTileEntity(ConduitTile.class, NewReactors.MODID + ":conduit");
        GameRegistry.registerTileEntity(BatteryTile.class, NewReactors.MODID + ":battery");
        FLUID_PIPE = register(new ConduitBlock("fluid_pipe", ConduitBlock.Kind.PIPE, 2.0f), "fluid_pipe");
        DRIVE_SHAFT = register(new ConduitBlock("drive_shaft", ConduitBlock.Kind.SHAFT, 2.0f), "drive_shaft");
        HV_CABLE = register(new ConduitBlock("hv_cable", ConduitBlock.Kind.HV, 2.0f), "hv_cable");
        LV_CABLE = register(new ConduitBlock("lv_cable", ConduitBlock.Kind.LV, 1.0f), "lv_cable");
        GameRegistry.registerTileEntity(com.newreactors.block.ItemExtractorTile.class, NewReactors.MODID + ":item_extractor");
        ITEM_CABLE = register(new ConduitBlock("item_cable", ConduitBlock.Kind.ITEM, 1.5f), "item_cable");
        ITEM_EXTRACTOR = register(new com.newreactors.block.ItemExtractorBlock("item_extractor"), "item_extractor");
        NEBRIUM_PIPE = register(new ConduitBlock("nebrium_pipe", ConduitBlock.Kind.NEBRIUM_PIPE, 4.0f), "nebrium_pipe");
        GameRegistry.registerTileEntity(com.newreactors.block.FluidTankTile.class, NewReactors.MODID + ":fluid_tank");
        FLUID_TANK = registerTank(new com.newreactors.block.FluidTankBlock("fluid_tank",
                com.newreactors.sim.fluid.FluidTransport.Carrier.STEEL), "fluid_tank");
        NEBRIUM_TANK = registerTank(new com.newreactors.block.FluidTankBlock("nebrium_tank",
                com.newreactors.sim.fluid.FluidTransport.Carrier.NEBRIUM), "nebrium_tank");
        BATTERY = register(new BatteryBlock("battery", false), "battery");
        CREATIVE_BATTERY = register(new BatteryBlock("creative_battery", true), "creative_battery");
    }

    /** Réservoir : objet qui garde son contenu (NBT) et l'affiche en infobulle. */
    private static com.newreactors.block.FluidTankBlock registerTank(com.newreactors.block.FluidTankBlock block, String name) {
        block.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(block);
        GameRegistry.register(new NRItemBlock(block).setRegistryName(NewReactors.MODID, name));
        return block;
    }

    private static <B extends Block> B register(B block, String name) {
        block.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(block);
        GameRegistry.register(new NRItemBlock(block).setRegistryName(NewReactors.MODID, name));
        return block;
    }
}
