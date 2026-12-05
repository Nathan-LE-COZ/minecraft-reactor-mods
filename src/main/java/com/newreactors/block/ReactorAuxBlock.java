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
 * Équipement du réacteur (séparateur de vapeur, pressuriseur, core catcher) : clic main vide = sa GUI.
 * Séparateur et pressuriseur : GUI d'information lue sur le contrôleur voisin.
 * Core catcher : GUI propre (corium stocké), ouverte sur sa position.
 */
public class ReactorAuxBlock extends NRBlock {

    private final int guiId;
    private final java.util.function.Supplier<TileEntity> tile;
    /** Vrai si la GUI s'ouvre sur ce bloc (il porte son propre TileEntity), faux = sur le contrôleur voisin. */
    private final boolean ownGui;

    /**
     * @param guiId GuiHandler.PRESSURIZER, SEPARATOR ou CORE_CATCHER
     * @param tile  TileEntity du bloc (pressuriseur : énergie, core catcher : corium), null = aucun
     */
    public ReactorAuxBlock(String name, float hardness, int guiId, java.util.function.Supplier<TileEntity> tile, boolean ownGui) {
        super(Material.IRON, name, hardness, 2);
        this.guiId = guiId;
        this.tile = tile;
        this.ownGui = ownGui;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return tile != null; }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) { return tile == null ? null : tile.get(); }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null || p.isSneaking()) return false;
        if (w.isRemote) return true;
        if (ownGui) {
            p.openGui(NewReactors.instance, guiId, w, pos.getX(), pos.getY(), pos.getZ());
            return true;
        }
        BlockPos controller = null;
        for (EnumFacing f : EnumFacing.values()) {
            TileEntity te = w.getTileEntity(pos.offset(f));
            if (te instanceof ReactorTile) { controller = te.getPos(); break; }
        }
        if (controller == null) {
            p.addChatMessage(new TextComponentTranslation("msg.newreactors.aux_unlinked"));
        } else {
            p.openGui(NewReactors.instance, guiId, w, controller.getX(), controller.getY(), controller.getZ());
        }
        return true;
    }

    /** Core catcher : le corium stocké est lâché à la casse. */
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof CoreCatcherTile) ((CoreCatcherTile) te).dropContents();
        super.breakBlock(world, pos, state);
    }
}
