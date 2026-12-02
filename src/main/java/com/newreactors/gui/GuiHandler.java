package com.newreactors.gui;

import com.newreactors.block.ReactorTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int REACTOR = 0;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == REACTOR) {
            return new ContainerReactor(player.inventory, (ReactorTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z)));
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == REACTOR) {
            ReactorTile tile = (ReactorTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return new GuiReactor(new ContainerReactor(player.inventory, tile));
        }
        return null;
    }
}
