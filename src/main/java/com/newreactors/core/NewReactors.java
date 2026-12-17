package com.newreactors.core;

import com.newreactors.init.ModBlocks;
import com.newreactors.init.ModFluids;
import com.newreactors.init.ModItems;
import com.newreactors.init.ModMachines;
import com.newreactors.init.ModReactors;
import com.newreactors.init.ModWorldGen;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = NewReactors.MODID, name = NewReactors.NAME, version = NewReactors.VERSION, acceptedMinecraftVersions = "[1.10.2]",
     dependencies = "after:IC2;after:EnderIO;after:draconicevolution;after:thermalfoundation;after:thermalexpansion;after:immersiveengineering;after:bigreactors;after:JEI;after:Mekanism")
public class NewReactors {

    public static final String MODID = "newreactors";
    public static final String NAME = "New Reactors";
    public static final String VERSION = "0.1.0";

    public static Logger logger;

    @Instance(MODID)
    public static NewReactors instance;

    @SidedProxy(clientSide = "com.newreactors.client.ClientProxy", serverSide = "com.newreactors.core.CommonProxy")
    public static CommonProxy proxy;

    public static final CreativeTabs TAB = new CreativeTabs(MODID) {
        @Override
        public Item getTabIconItem() {
            return ModItems.YELLOWCAKE != null ? ModItems.YELLOWCAKE : Item.getItemFromBlock(ModBlocks.URANIUM_ORE);
        }

        /** Tri par catégorie et chaîne de production (sim/material/TabOrder), indépendant des ID du registre. */
        @Override
        @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
        public void displayAllRelevantItems(java.util.List<net.minecraft.item.ItemStack> list) {
            super.displayAllRelevantItems(list);
            list.sort((x, y) -> com.newreactors.sim.material.TabOrder.compare(
                    path(x), x.getMetadata(), path(y), y.getMetadata()));
        }

        private String path(net.minecraft.item.ItemStack s) {
            return s == null || s.getItem() == null || s.getItem().getRegistryName() == null ? ""
                    : s.getItem().getRegistryName().getResourcePath();
        }
    };

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = LogManager.getLogger(MODID);
        NRConfig.load(event.getModConfigurationDirectory());
        com.newreactors.init.ModSounds.register();
        ModFluids.register();
        com.newreactors.init.ModFluidBlocks.register();
        ModBlocks.register();
        ModItems.register();
        ModMachines.register();
        ModReactors.register();
        com.newreactors.init.ModTransport.register();
        GameRegistry.registerWorldGenerator(new ModWorldGen(), 0);
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new com.newreactors.gui.GuiHandler());
        // 1.10.2 : les modèles d'items doivent être déclarés en preInit, avant le baking
        proxy.registerItemModels();
        proxy.registerRenderers();
    }

    @EventHandler
    public void postInit(net.minecraftforge.fml.common.event.FMLPostInitializationEvent event) {
        ModCompat.postInit();
        AuditDump.run();
    }

    @EventHandler
    public void serverStopping(net.minecraftforge.fml.common.event.FMLServerStoppingEvent event) {
        com.newreactors.rad.ContaminationZones.clear();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        com.newreactors.recipe.ModRecipes.register();
        ModCompat.registerAliases();
        ModCompat.sendImc();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.newreactors.rad.RadiationHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.newreactors.rad.ContaminationZones());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ManualHandler());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new NRBucket.PickUp());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new ReactorBlast());
        // compte réel du registre (ModItems/ModBlocks.count() ne voient que les objets générés)
        int items = 0, blocks = 0;
        for (net.minecraft.util.ResourceLocation k : net.minecraft.item.Item.REGISTRY.getKeys()) if (MODID.equals(k.getResourceDomain())) items++;
        for (net.minecraft.util.ResourceLocation k : net.minecraft.block.Block.REGISTRY.getKeys()) if (MODID.equals(k.getResourceDomain())) blocks++;
        logger.info("New Reactors : {} items, {} blocs, {} fluides chargés", items, blocks, ModFluids.count());
    }
}
