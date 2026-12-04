package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import com.newreactors.sim.power.PowerChain;

/** Alternateur (avec bobine) ou sous-station. Le rôle détermine le rendement et les voisins acceptés. */
public class PowerBlock extends Block implements ITileEntityProvider {

    public enum Role { ALTERNATOR, SUBSTATION }

    private final Role role;
    private final PowerChain.Coil coil;

    public PowerBlock(String name, Role role, PowerChain.Coil coil) {
        super(Material.IRON);
        this.role = role;
        this.coil = coil;
        setUnlocalizedName("newreactors." + name);
        setHardness(4.0f);
        setResistance(20.0f);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(NewReactors.TAB);
    }

    public Role getRole() { return role; }
    public PowerChain.Coil getCoil() { return coil; }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null || p.isSneaking()) return false;
        if (!w.isRemote && w.getTileEntity(pos) instanceof PowerTile) {
            p.openGui(NewReactors.instance, com.newreactors.gui.GuiHandler.POWER, w, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new PowerTile();
    }
}
