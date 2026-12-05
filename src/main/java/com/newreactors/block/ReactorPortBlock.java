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
 * Accès : entrée / sortie des assemblages sans filtre (hoppers, câble d'objets).
 * Combustible (entrée) : assemblages neufs seulement. Combustible usé (sortie) : pousse usés et corium aux voisins.
 * Les deux ports combustible ont leur GUI (slots du contrôleur, état).
 * Nébrium (MK3) : entrée Nébrium enrichi (boost de production), sortie de l'appauvri poussée aux voisins ; GUI d'état.
 * Électrique : sortie RF des turbines alimentées par ce réacteur (rôle d'alternateur) vers ligne HT / sous-station.
 */
public class ReactorPortBlock extends FormedBlock implements ITileEntityProvider {

    public enum Kind { WATER, STEAM, ACCESS, POWER, FUEL_IN, FUEL_OUT, NEBRIUM, NEBRIUM_OUT }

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
        if (held != null) {
            // port d'entrée Nébrium : seau d'enrichi ; port de sortie : seau vide = appauvri
            return (kind == Kind.NEBRIUM || kind == Kind.NEBRIUM_OUT)
                    && com.newreactors.core.BucketHelper.interact(w, pos, p, hand, held, side);
        }
        if (!w.isRemote) {
            TileEntity te = w.getTileEntity(pos);
            ReactorTile r = te instanceof ReactorPortTile ? ((ReactorPortTile) te).reactor() : null;
            if (r == null) {
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.port_unlinked"));
            } else {
                BlockPos c = r.getPos();
                if (kind != Kind.FUEL_IN && kind != Kind.FUEL_OUT && kind != Kind.NEBRIUM
                        && kind != Kind.NEBRIUM_OUT) {
                    p.addChatMessage(new TextComponentTranslation("msg.newreactors.port_linked", c.getX(), c.getY(), c.getZ()));
                }
                if (kind == Kind.POWER) {
                    p.addChatMessage(new TextComponentTranslation("msg.newreactors.power_port", r.getLastPortRf()));
                }
                if (kind == Kind.NEBRIUM || kind == Kind.NEBRIUM_OUT) {
                    p.openGui(com.newreactors.core.NewReactors.instance, com.newreactors.gui.GuiHandler.NEBRIUM, w, c.getX(), c.getY(), c.getZ());
                } else if (kind == Kind.FUEL_IN || kind == Kind.FUEL_OUT) {
                    p.openGui(com.newreactors.core.NewReactors.instance, com.newreactors.gui.GuiHandler.FUEL_PORT, w, pos.getX(), pos.getY(), pos.getZ());
                } else {
                    p.openGui(com.newreactors.core.NewReactors.instance, com.newreactors.gui.GuiHandler.REACTOR, w, c.getX(), c.getY(), c.getZ());
                }
            }
        }
        return true;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new ReactorPortTile(); }
}
