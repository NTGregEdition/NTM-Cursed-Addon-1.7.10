package com.ntmcursed;

import com.ntmcursed.controlpanel.ControlEvent;
import com.ntmcursed.controlpanel.ControlEventSystem;
import com.ntmcursed.controlpanel.ControlRegistry;
import com.ntmcursed.controlpanel.modular.StockNodesRegister;
import com.ntmcursed.database.ReactorTiers;
import com.ntmcursed.dfc.DesignatorHandler;
import com.ntmcursed.dfc.CursedFluids;
import com.ntmcursed.dfc.block.CursedBlocks;
import com.ntmcursed.dfc.debris.CursedEntities;
import com.ntmcursed.dfc.item.CursedItems;
import com.ntmcursed.dfc.CursedRecipes;
import com.ntmcursed.dfc.CoreStats;
import com.ntmcursed.eventbuses.LeafiaServerListener;
import com.ntmcursed.meteor.MeteorEvents;
import com.ntmcursed.hooks.EarlyMixinHooks;
import com.ntmcursed.net.CursedNet;
import com.ntmcursed.transformer.WorldServerLeafia;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.Mod.Instance;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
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
		com.ntmcursed.init.Wave1ARegistrar.preInit();
		com.ntmcursed.init.Wave1BRegistrar.preInit();
		com.ntmcursed.init.Wave1CRegistrar.preInit();
		com.ntmcursed.init.Wave1DRegistrar.preInit();
		com.ntmcursed.init.Wave1ERegistrar.preInit();
		com.ntmcursed.init.Wave2ARegistrar.preInit(event);
		com.ntmcursed.init.Wave2ZirnoxRegistrar.preInit();
		com.ntmcursed.init.Wave2PwrCoreRegistrar.preInit();
		com.ntmcursed.init.Wave2PwrUiRegistrar.preInit();
		com.ntmcursed.init.Wave3LftrRegistrar.preInit();
		com.ntmcursed.init.Wave2BombsRegistrar.preInit();
		com.ntmcursed.init.Wave3MixingVatRegistrar.preInit();
		com.ntmcursed.init.Wave3HeatexRegistrar.preInit();
		com.ntmcursed.init.Wave3AprRegistrar.preInit();
		com.ntmcursed.init.Wave3AmsRegistrar.preInit();
		com.ntmcursed.init.Wave3ModularTurbineRegistrar.preInit();
		com.ntmcursed.init.Wave3ElevatorRegistrar.preInit();
		com.ntmcursed.init.Wave4CombatRegistrar.preInit();
		com.ntmcursed.init.Wave4GearRegistrar.preInit();
		com.ntmcursed.init.Wave4WorldRegistrar.preInit();
		com.ntmcursed.init.Wave4CanneryMiscRegistrar.preInit();
		proxy.preInit(event);
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		CursedBlocks.registerTileEntities();
		CursedRecipes.register();
		CursedRecipes.registerMachineRecipeListener();
		com.ntmcursed.init.Wave1ARegistrar.init();
		com.ntmcursed.init.Wave1BRegistrar.init();
		com.ntmcursed.init.Wave1CRegistrar.init();
		com.ntmcursed.init.Wave1DRegistrar.init();
		com.ntmcursed.init.Wave1ERegistrar.init();
		com.ntmcursed.init.Wave2ARegistrar.init();
		com.ntmcursed.init.Wave2ZirnoxRegistrar.init();
		com.ntmcursed.init.Wave2PwrCoreRegistrar.init();
		com.ntmcursed.init.Wave2PwrUiRegistrar.init();
		com.ntmcursed.init.Wave3LftrRegistrar.init();
		com.ntmcursed.init.Wave2BombsRegistrar.init();
		com.ntmcursed.init.Wave3MixingVatRegistrar.init();
		com.ntmcursed.init.Wave3HeatexRegistrar.init();
		com.ntmcursed.init.Wave3AprRegistrar.init();
		com.ntmcursed.init.Wave3AmsRegistrar.init();
		com.ntmcursed.init.Wave3ModularTurbineRegistrar.init();
		com.ntmcursed.init.Wave3ElevatorRegistrar.init();
		com.ntmcursed.init.Wave4CombatRegistrar.init();
		com.ntmcursed.init.Wave4GearRegistrar.init();
		com.ntmcursed.init.Wave4WorldRegistrar.init();
		com.ntmcursed.init.Wave4CanneryMiscRegistrar.init();
		com.ntmcursed.init.recipes.Wave4RecipesRegistrar.init();
		com.ntmcursed.init.recipes.Wave5RecipesRegistrar.init();
		com.ntmcursed.init.Wave2RecipesRegistrar.registerRecipes();
		ControlEvent.init();
		com.ntmcursed.controlpanel.instruments.AddonControlType.init();
		com.ntmcursed.controlpanel.instruments.AddonInstrumentRegister.register();
		ControlRegistry.init();
		StockNodesRegister.register();
		com.ntmcursed.controlpanel.addon.AddonNodesRegister.register();
		com.ntmcursed.controlpanel.ic10.IC10.init();
		cpw.mods.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(this, new com.ntmcursed.net.CursedGuiHandler());
		cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new com.ntmcursed.passive.CursedTickHandler());
		cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(ControlEventSystem.INSTANCE);
		MinecraftForge.EVENT_BUS.register(ControlEventSystem.INSTANCE);
		MinecraftForge.EVENT_BUS.register(new DesignatorHandler());
		MinecraftForge.EVENT_BUS.register(new MeteorEvents());
		LeafiaServerListener.register();
		EarlyMixinHooks.registerEntityRemovedHandler(WorldServerLeafia::onEntityRemoved);
		EarlyMixinHooks.registerItemDroppedHandler(WorldServerLeafia::onItemDroppedByPlayer);
		EarlyMixinHooks.registerBlockBreakProgressHandler(WorldServerLeafia::player_onBreakBlockProgress);
		proxy.init(event);
	}

	@EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		CoreStats.init();
		CursedItems.registerHazards();
		CursedRecipes.registerLate();
		ReactorTiers.register();
		com.ntmcursed.init.Wave1ARegistrar.postInit();
		com.ntmcursed.init.Wave1BRegistrar.postInit();
		com.ntmcursed.init.Wave1CRegistrar.postInit();
		com.ntmcursed.init.Wave1DRegistrar.postInit();
		com.ntmcursed.init.Wave1ERegistrar.postInit();
		com.ntmcursed.init.Wave2ARegistrar.postInit();
		com.ntmcursed.init.Wave2ZirnoxRegistrar.postInit();
		com.ntmcursed.init.Wave2PwrCoreRegistrar.postInit();
		com.ntmcursed.init.Wave2PwrUiRegistrar.postInit();
		com.ntmcursed.init.Wave3LftrRegistrar.postInit();
		com.ntmcursed.init.Wave2BombsRegistrar.postInit();
		com.ntmcursed.init.Wave3MixingVatRegistrar.postInit();
		com.ntmcursed.init.Wave3HeatexRegistrar.postInit();
		com.ntmcursed.init.Wave3AprRegistrar.postInit();
		com.ntmcursed.init.Wave3AmsRegistrar.postInit();
		com.ntmcursed.init.Wave3ModularTurbineRegistrar.postInit();
		com.ntmcursed.init.Wave3ElevatorRegistrar.postInit();
		com.ntmcursed.init.Wave4CombatRegistrar.postInit();
		com.ntmcursed.init.Wave4GearRegistrar.postInit();
		com.ntmcursed.init.Wave4WorldRegistrar.postInit();
		com.ntmcursed.init.Wave4CanneryMiscRegistrar.postInit();
		com.ntmcursed.init.recipes.Wave4RecipesRegistrar.postInit();
		com.ntmcursed.init.recipes.Wave5RecipesRegistrar.postInit();
		com.ntmcursed.init.Wave2RecipesRegistrar.registerRecipes();
		proxy.postInit(event);
	}

	@EventHandler
	public void serverStarting(FMLServerStartingEvent event) {
		event.registerServerCommand(new CommandLeaf());
	}

	@EventHandler
	public void serverStopped(FMLServerStoppedEvent event) {
		proxy.onServerStopped(event);
	}
}
