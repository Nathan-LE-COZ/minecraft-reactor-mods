package com.newreactors.block;

import com.newreactors.core.NewReactors;
import com.newreactors.sim.chem.MachineType;
import com.newreactors.sim.chem.Tier;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Bloc de machine : un bloc par couple (type, palier). Le TileEntity lit type/palier depuis ce bloc. */
public class MachineBlock extends Block implements ITileEntityProvider {

    private final MachineType type;
    private final Tier tier;

    public MachineBlock(MachineType type, Tier tier, String name) {
        super(Material.IRON);
        this.type = type;
        this.tier = tier;
        setUnlocalizedName("newreactors." + name);
        setHardness(3.5f);
        setResistance(17.0f);
        setHarvestLevel("pickaxe", 1);
        setCreativeTab(NewReactors.TAB);
    }

    public MachineType getMachineType() { return type; }
    public Tier getTier() { return tier; }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, ItemStack heldItem, EnumFacing side, float hx, float hy, float hz) {
        if (player.isSneaking()) return false; // permet de poser un bloc contre la machine
        if (com.newreactors.core.BucketHelper.interact(world, pos, player, hand, heldItem, side)) return true;
        if (!world.isRemote) {
            player.openGui(NewReactors.instance, com.newreactors.gui.GuiHandler.MACHINE, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }

    /** Lâche l'inventaire avant de retirer le TileEntity. */
    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof MachineTile) ((MachineTile) te).dropContents(world, pos);
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new MachineTile();
    }
}
