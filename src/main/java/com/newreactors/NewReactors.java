package com.newreactors;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.Mod.Instance;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = NewReactors.MODID, name = NewReactors.NAME, version = NewReactors.VERSION, acceptedMinecraftVersions = "[1.10.2]")
public class NewReactors {

    public static final String MODID = "newreactors";
    public static final String NAME = "New Reactors";
    public static final String VERSION = "0.1.0";

    public static Logger logger;

    @Instance(MODID)
    public static NewReactors instance;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = LogManager.getLogger(MODID);
        logger.info("New Reactors : preInit");
    }
}
