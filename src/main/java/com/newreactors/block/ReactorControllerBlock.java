package com.newreactors.block;

import com.newreactors.core.NewReactors;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import com.newreactors.gui.GuiHandler;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Contrôleur du réacteur MK1 : valide le multiblock et fournit la sortie électrique. */
public class ReactorControllerBlock extends Block implements ITileEntityProvider {

    private final com.newreactors.sim.reactor.ReactorTier tier;

    public ReactorControllerBlock(String name, com.newreactors.sim.reactor.ReactorTier tier) {
        super(Material.IRON);
        this.tier = tier;
        setUnlocalizedName("newreactors." + name);
        setHardness(5.0f);
        setResistance(30.0f);
        setHarvestLevel("pickaxe", 2);
        setCreativeTab(NewReactors.TAB);
    }

    public com.newreactors.sim.reactor.ReactorTier getTier() { return tier; }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, net.minecraft.item.ItemStack heldItem, EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking()) return false; // permet de poser un bloc contre la machine
        // Seau à la main : toutes les faces acceptent (la config des faces ne vaut que pour les tuyaux)
        if (heldItem != null && heldItem.getItem().getRegistryName() != null
                && "newreactors:boric_acid_bucket".equals(heldItem.getItem().getRegistryName().toString())
                && tier != com.newreactors.sim.reactor.ReactorTier.MK3) {
            if (!world.isRemote) player.addChatMessage(new net.minecraft.util.text.TextComponentTranslation("msg.newreactors.boron_mk3_only"));
            return true;
        }
        if (com.newreactors.core.BucketHelper.interact(world, pos, player, hand, heldItem, null)) return true;
        if (!world.isRemote) {
            player.openGui(NewReactors.instance, GuiHandler.REACTOR, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    /** Lâche l'inventaire avant de retirer le TileEntity. */
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof ReactorTile) {
            ((ReactorTile) te).dropContents(world, pos);
            ((ReactorTile) te).unformAll(world);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new ReactorTile();
    }
}
