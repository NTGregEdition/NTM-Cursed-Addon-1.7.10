package com.ntmcursed;

import com.ntmcursed.dfc.DesignatorHandler;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.debris.CursedEntities;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.dfc.CursedRecipes;
import com.ntmcursed.dfc.CoreStats;
import com.ntmcursed.meteor.MeteorEvents;
import com.ntmcursed.net.CursedNet;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod(modid = CursedAddon.MODID, name = "NTM Cursed Addon", version = CursedAddon.VERSION, dependencies = "required-after:hbm")
public class CursedAddon {

	public static final String MODID = "ntmcursed";
	public static final String VERSION = "0.1.0";

	@Instance(MODID)
	public static CursedAddon instance;

	@SidedProxy(clientSide = "com.ntmcursed.ClientProxy", serverSide = "com.ntmcursed.CommonProxy")
	public static CommonProxy proxy;

	@EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		CursedConfig.load(event.getSuggestedConfigurationFile());
		CursedFluids.register();
		CursedBlocks.register();
		CursedItems.register();
		CursedEntities.register();
		CursedNet.register();
		proxy.preInit(event);
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		CursedBlocks.registerTileEntities();
		CursedRecipes.register();
		MinecraftForge.EVENT_BUS.register(new DesignatorHandler());
		MinecraftForge.EVENT_BUS.register(new MeteorEvents());
		proxy.init(event);
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		CoreStats.init();
		CursedItems.registerHazards();
		CursedRecipes.registerLate();
		proxy.postInit(event);
	}
}
