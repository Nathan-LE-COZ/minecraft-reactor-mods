package com.newreactors.block;

import com.newreactors.sim.power.EnergyRoute.Node;
import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.energy.CapabilityEnergy;

/** Rôle énergie d'un TileEntity (cf. {@link com.newreactors.sim.power.EnergyRoute}). */
public final class EnergyNodes {

    private EnergyNodes() {}

    /** null si le bloc ne participe pas à l'énergie. */
    public static Node classify(TileEntity te) {
        if (te == null) return null;
        if (te instanceof TurbineTile) return Node.TURBINE;
        if (te instanceof BatteryTile) return Node.BATTERY;
        if (te instanceof ReactorPortTile) {
            // port électrique de la cuve : joue le rôle d'alternateur ; les autres ports ne sont pas des nœuds énergie
            return ((ReactorPortTile) te).getKind() == ReactorPortBlock.Kind.POWER ? Node.ALTERNATOR : null;
        }
        if (te instanceof ConduitTile) {
            ConduitBlock.Kind k = ((ConduitTile) te).getKind();
            return k == null ? null : k.node;
        }
        if (te instanceof PowerTile) {
            Block b = te.getWorld() == null ? null : te.getWorld().getBlockState(te.getPos()).getBlock();
            if (!(b instanceof PowerBlock)) return null;
            return ((PowerBlock) b).getRole() == PowerBlock.Role.ALTERNATOR ? Node.ALTERNATOR : Node.SUBSTATION;
        }
        // blocs d'autres mods : beaucoup (Thermal Dynamics, EnderIO…) n'exposent Forge Energy que par face
        if (te.hasCapability(CapabilityEnergy.ENERGY, null)) return Node.CONSUMER;
        for (net.minecraft.util.EnumFacing f : net.minecraft.util.EnumFacing.values()) {
            if (te.hasCapability(CapabilityEnergy.ENERGY, f)) return Node.CONSUMER;
        }
        return null;
    }
}
