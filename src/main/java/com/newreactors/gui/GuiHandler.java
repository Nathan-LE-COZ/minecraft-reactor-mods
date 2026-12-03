package com.newreactors.gui;

import com.newreactors.block.ReactorTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int REACTOR = 0;
    public static final int MACHINE = 1;
    public static final int BATTERY = 2;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == REACTOR) {
            return new ContainerReactor(player.inventory, (ReactorTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z)));
        }
        if (id == MACHINE) {
            return new ContainerMachine(player.inventory, (com.newreactors.block.MachineTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z)));
        }
        if (id == BATTERY) {
            return new ContainerBattery((com.newreactors.block.BatteryTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z)));
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == REACTOR) {
            ReactorTile tile = (ReactorTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return new GuiReactor(new ContainerReactor(player.inventory, tile));
        }
        if (id == MACHINE) {
            com.newreactors.block.MachineTile tile = (com.newreactors.block.MachineTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return new GuiMachine(new ContainerMachine(player.inventory, tile), tile.getMachineType());
        }
        if (id == BATTERY) {
            com.newreactors.block.BatteryTile tile = (com.newreactors.block.BatteryTile) world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return new GuiBattery(new ContainerBattery(tile));
        }
        return null;
    }
}
