package com.eastflyworld.mwctabconf;

import net.minecraft.init.Blocks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.logging.log4j.Logger;

@Mod(modid = MWCTabConf.MODID, name = MWCTabConf.NAME, version = MWCTabConf.VERSION)
public class MWCTabConf
{
    public static final String MODID = "mwctabconf";
    public static final String NAME = "Modern Warfare Cubed Inventory Tab Config Options";
    public static final String VERSION = "0.0.1";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        TabConfig.get().init(event.getModConfigurationDirectory());
        if (FMLCommonHandler.instance().getSide() == Side.CLIENT) {
            MinecraftForge.EVENT_BUS.register(TabHandler.INSTANCE);
        }
    }

    @EventHandler
    public void init(FMLInitializationEvent event)
    {

    }
}
