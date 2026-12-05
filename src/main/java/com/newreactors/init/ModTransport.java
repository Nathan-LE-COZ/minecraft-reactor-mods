package com.newreactors.init;

import com.newreactors.block.BatteryBlock;
import com.newreactors.block.BatteryTile;
import com.newreactors.block.ConduitBlock;
import com.newreactors.block.ConduitTile;
import com.newreactors.core.NRItemBlock;
import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Raccordements : tuyau, arbre de transmission, ligne HT, câble BT, câble d'objets et extracteur ; batteries. */
public final class ModTransport {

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
        BATTERY = register(new BatteryBlock("battery", false), "battery");
        CREATIVE_BATTERY = register(new BatteryBlock("creative_battery", true), "creative_battery");
    }

    private static <B extends Block> B register(B block, String name) {
        block.setRegistryName(NewReactors.MODID, name);
        GameRegistry.register(block);
        GameRegistry.register(new NRItemBlock(block).setRegistryName(NewReactors.MODID, name));
        return block;
    }
}
