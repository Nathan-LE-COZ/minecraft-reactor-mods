package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** Turbine MK1 : reçoit la vapeur propre du réacteur adjacent, pousse le RF vers les voisins. */
public class TurbineBlock extends Block implements ITileEntityProvider {

    private final com.newreactors.sim.reactor.TurbineTier tier;

    public TurbineBlock(String name, com.newreactors.sim.reactor.TurbineTier tier) {
        super(Material.IRON);
        this.tier = tier;
        setUnlocalizedName("newreactors." + name);
        setHardness(5.0f);
        setResistance(30.0f);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(NewReactors.TAB);
    }

    public com.newreactors.sim.reactor.TurbineTier getTier() { return tier; }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TurbineTile();
    }

    /** Diagnostic : clic droit à main nue = état de la turbine dans le chat. */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null) return false;
        if (!w.isRemote) {
            TileEntity te = w.getTileEntity(pos);
            if (te instanceof TurbineTile) {
                TurbineTile t = (TurbineTile) te;
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.turbine_status",
                        t.getSteamTank().getFluidAmount(), t.getSteamTank().getCapacity(),
                        t.getLastRf(), t.getLastCondensed()));
            }
        }
        return true;
    }
}
