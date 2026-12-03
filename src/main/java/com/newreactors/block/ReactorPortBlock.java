package com.newreactors.block;

import net.minecraft.block.ITileEntityProvider;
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
 * Port de coque du réacteur (à la Big Reactors). Compte comme coque ; relié au contrôleur quand la structure
 * est valide. Eau : entrée eau déminéralisée + acide borique (MK3). Vapeur : sortie vapeur poussée aux voisins.
 * Accès : entrée / sortie des assemblages (hoppers, tuyaux d'objets).
 * Électrique : sortie RF des turbines alimentées par ce réacteur (rôle d'alternateur) vers ligne HT / sous-station.
 */
public class ReactorPortBlock extends FormedBlock implements ITileEntityProvider {

    public enum Kind { WATER, STEAM, ACCESS, POWER }

    private final Kind kind;

    public ReactorPortBlock(String name, Kind kind) {
        super(Material.IRON, name, 5.0f, 2);
        this.kind = kind;
    }

    public Kind getKind() { return kind; }

    /** Clic droit à main nue : le port est-il relié à un contrôleur ? */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null) return false;
        if (!w.isRemote) {
            TileEntity te = w.getTileEntity(pos);
            ReactorTile r = te instanceof ReactorPortTile ? ((ReactorPortTile) te).reactor() : null;
            if (r == null) {
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.port_unlinked"));
            } else {
                BlockPos c = r.getPos();
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.port_linked", c.getX(), c.getY(), c.getZ()));
                if (kind == Kind.POWER) {
                    p.addChatMessage(new TextComponentTranslation("msg.newreactors.power_port", r.getLastPortRf()));
                }
                p.openGui(com.newreactors.core.NewReactors.instance, com.newreactors.gui.GuiHandler.REACTOR, w, c.getX(), c.getY(), c.getZ());
            }
        }
        return true;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new ReactorPortTile(); }
}
