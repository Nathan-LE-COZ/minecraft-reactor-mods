package com.newreactors.init;

import com.newreactors.block.MachineBlock;
import com.newreactors.block.MachineTile;
import com.newreactors.core.NRItemBlock;
import com.newreactors.core.NewReactors;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.Tier;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Enregistre les 12 machines (4 types × MK1/MK2/MK3) et leur TileEntity. Nom : <type>_<palier>. */
public final class ModMachines {

    private ModMachines() {}

    public static void register() {
        GameRegistry.registerTileEntity(MachineTile.class, NewReactors.MODID + ":machine");
        for (MachineType type : MachineType.values()) {
            for (Tier tier : Tier.values()) {
                String name = type.id + "_" + tier.id;
                MachineBlock block = new MachineBlock(type, tier, name);
                block.setRegistryName(NewReactors.MODID, name);
                GameRegistry.register(block);
                GameRegistry.register(new NRItemBlock(block).setRegistryName(NewReactors.MODID, name));
            }
        }
    }
}
