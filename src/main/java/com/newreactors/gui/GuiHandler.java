package com.newreactors.gui;

import com.newreactors.block.ReactorTile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {
    public static final int REACTOR = 0;
    public static final int MACHINE = 1;
    public static final int BATTERY = 2;
    public static final int TURBINE = 3;
    public static final int CONDENSER = 4;
    public static final int POWER = 5;
    /** Équipement du réacteur : GUI ouverte sur la position du contrôleur. */
    public static final int PRESSURIZER = 6;
    public static final int SEPARATOR = 7;
    /** Core catcher : GUI à slots ouverte sur sa propre position. */
    public static final int CORE_CATCHER = 8;
    /** Ports combustible (entrée / sortie) : GUI ouverte sur la position du port. */
    public static final int FUEL_PORT = 9;
    /** Extracteur d'objets (filtre). */
    public static final int EXTRACTOR = 10;
    /** Port Nébrium : GUI d'information ouverte sur la position du contrôleur. */
    public static final int NEBRIUM = 11;
    /** Chaudière de démarrage : slot combustible + jauges. */
    public static final int BOILER = 12;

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
        if (id == FUEL_PORT) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.ReactorPortTile
                    ? new ContainerFuelPort(player.inventory, (com.newreactors.block.ReactorPortTile) te) : null;
        }
        if (id == EXTRACTOR) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.ItemExtractorTile
                    ? new ContainerExtractor(player.inventory, (com.newreactors.block.ItemExtractorTile) te) : null;
        }
        if (id == BOILER) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.BoilerTile
                    ? new ContainerBoiler(player.inventory, (com.newreactors.block.BoilerTile) te) : null;
        }
        if (id == CORE_CATCHER) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.CoreCatcherTile
                    ? new ContainerCoreCatcher(player.inventory, (com.newreactors.block.CoreCatcherTile) te) : null;
        }
        GuiInfo.Kind k = infoKind(id);
        if (k != null) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof InfoTile ? new ContainerInfo(te, k) : null;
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
        if (id == BOILER) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.BoilerTile
                    ? new GuiBoiler(new ContainerBoiler(player.inventory, (com.newreactors.block.BoilerTile) te)) : null;
        }
        if (id == FUEL_PORT) {
            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(p);
            return te instanceof com.newreactors.block.ReactorPortTile
                    ? new GuiFuelPort(new ContainerFuelPort(player.inventory, (com.newreactors.block.ReactorPortTile) te),
                            world.getBlockState(p).getBlock().getUnlocalizedName() + ".name") : null;
        }
        if (id == EXTRACTOR) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.ItemExtractorTile
                    ? new GuiExtractor(new ContainerExtractor(player.inventory, (com.newreactors.block.ItemExtractorTile) te)) : null;
        }
        if (id == CORE_CATCHER) {
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(new net.minecraft.util.math.BlockPos(x, y, z));
            return te instanceof com.newreactors.block.CoreCatcherTile
                    ? new GuiCoreCatcher(new ContainerCoreCatcher(player.inventory, (com.newreactors.block.CoreCatcherTile) te)) : null;
        }
        GuiInfo.Kind k = infoKind(id);
        if (k != null) {
            net.minecraft.util.math.BlockPos p = new net.minecraft.util.math.BlockPos(x, y, z);
            net.minecraft.tileentity.TileEntity te = world.getTileEntity(p);
            if (!(te instanceof InfoTile)) return null;
            String title = k.titleKey != null ? k.titleKey : world.getBlockState(p).getBlock().getUnlocalizedName() + ".name";
            return new GuiInfo(new ContainerInfo(te, k), k, title);
        }
        return null;
    }

    private static GuiInfo.Kind infoKind(int id) {
        switch (id) {
            case TURBINE: return GuiInfo.Kind.TURBINE;
            case CONDENSER: return GuiInfo.Kind.CONDENSER;
            case POWER: return GuiInfo.Kind.POWER;
            case PRESSURIZER: return GuiInfo.Kind.PRESSURIZER;
            case SEPARATOR: return GuiInfo.Kind.SEPARATOR;
            case NEBRIUM: return GuiInfo.Kind.NEBRIUM;
            default: return null;
        }
    }
}
