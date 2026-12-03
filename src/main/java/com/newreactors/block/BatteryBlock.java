package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Batterie (survie, vide à la pose) ou batterie créative (source infinie, sans recette). */
public class BatteryBlock extends Block implements ITileEntityProvider {

    private final boolean creative;

    public BatteryBlock(String name, boolean creative) {
        super(Material.IRON);
        this.creative = creative;
        setUnlocalizedName("newreactors." + name);
        setHardness(3.0f);
        setResistance(9.0f);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(NewReactors.TAB);
    }

    public boolean isCreative() { return creative; }

    /** Clic droit : ouvre l'interface (accroupi : pose un bloc contre la batterie). */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (p.isSneaking()) return false;
        if (!w.isRemote && w.getTileEntity(pos) instanceof BatteryTile) {
            p.openGui(NewReactors.instance, com.newreactors.gui.GuiHandler.BATTERY, w, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new BatteryTile(); }
}
