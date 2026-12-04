package com.newreactors.block;

import com.newreactors.core.NRBlock;
import com.newreactors.core.NewReactors;
import com.newreactors.gui.GuiHandler;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/**
 * Équipement du réacteur sans GUI propre (séparateur de vapeur, pressuriseur, core catcher) :
 * un clic main vide ouvre le pupitre du contrôleur voisin, où se trouvent ses commandes
 * (bouton pressuriseur, corium retenu dans les emplacements de combustible).
 */
public class ReactorAuxBlock extends NRBlock {

    public ReactorAuxBlock(String name, float hardness) {
        super(Material.IRON, name, hardness, 2);
    }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null || p.isSneaking()) return false;
        if (w.isRemote) return true;
        BlockPos controller = null;
        for (EnumFacing f : EnumFacing.values()) {
            TileEntity te = w.getTileEntity(pos.offset(f));
            if (te instanceof ReactorTile) { controller = te.getPos(); break; }
        }
        if (controller == null) {
            p.addChatMessage(new TextComponentTranslation("msg.newreactors.aux_unlinked"));
        } else {
            p.openGui(NewReactors.instance, GuiHandler.REACTOR, w, controller.getX(), controller.getY(), controller.getZ());
        }
        return true;
    }
}
