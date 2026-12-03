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

/** Condenseur : collé à une turbine, refroidi par une tour aéroréfrigérante ou des sources d'eau. */
public class CondenserBlock extends Block implements ITileEntityProvider {

    public CondenserBlock(String name) {
        super(Material.IRON);
        setUnlocalizedName("newreactors." + name);
        setHardness(5.0f);
        setResistance(30.0f);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(NewReactors.TAB);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new CondenserTile();
    }

    /** Diagnostic : clic droit à main nue = état du condenseur dans le chat. */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand,
                                    ItemStack held, EnumFacing side, float hx, float hy, float hz) {
        if (held != null) return false;
        if (!w.isRemote) {
            TileEntity te = w.getTileEntity(pos);
            if (te instanceof CondenserTile) {
                CondenserTile c = (CondenserTile) te;
                boolean recent = c.getLastOfferTick() >= 0 && w.getTotalWorldTime() - c.getLastOfferTick() <= 40;
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.condenser_cooling",
                        c.getTowers(), c.getSources(), c.getCapacity(), c.getCoolingTank().getFluidAmount()));
                p.addChatMessage(new TextComponentTranslation("msg.newreactors.condenser_steam",
                        recent ? c.getLastOffered() : 0, recent ? c.getLastAccepted() : 0,
                        c.getWaterTank().getFluidAmount()));
            }
        }
        return true;
    }
}
