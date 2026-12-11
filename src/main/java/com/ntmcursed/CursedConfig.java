package com.ntmcursed;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Options of the addon, named and defaulted like the addon's own config file. */
public final class CursedConfig {

	/** Gives the DFC back to NTM's own behaviour: the simulation, GUIs and renderers are not replaced and the addon's blocks are not registered. */
	public static boolean disableAddonDFC = false;
	/** Gives the PWR back to NTM's own behaviour when true. */
	public static boolean disableAddonPWR = false;
	/** Gives the ZIRNOX back to NTM's own behaviour when true. */
	public static boolean disableAddonZIRNOX = false;
	/** Enables custom splash texts mixin hook. */
	public static boolean enableWackySplashes = true;
	/** How far DFC components can reach. */
	public static int dfcComponentRange = 50;
	/** Whether meteors create custom craters. */
	public static boolean enableMeteorCraters = true;
	/** How long the placer of a meteor protection beacon has to be alive, in seconds. */
	public static int meteorDiverterMinAliveTime = 1800;
	/** How far a meteor protection beacon protects, in chunks. */
	public static int meteorDiverterProtectionRadius = 3;
	/** Disables the screen blur and bloom of DFC events. */
	public static boolean disableLCAShaders = false;
	/** Uses Leafia custom torex nuclear cloud rendering. */
	public static boolean useLeafiaTorex = true;
	/** Replaces item radiations with LCE rad classification when true. */
	public static boolean enableRadClassification = false;
	/** Enables firestorm ignition mechanics. */
	public static boolean enableFirestorm = false;
	/** Enables acid rain rendering. */
	public static boolean enableAcidRainRender = true;
	/** Enables experimental sellacity biome generation. */
	public static boolean enableSellacity = false;
	/** Whether barrels expose side ports. */
	public static boolean enableBarrelSidePorts = true;
	/** Whether modular turbine RPS is governed. */
	public static boolean enableGovernedRPS = true;
	/** Minimum governed RPS for modular turbines. */
	public static double governedRPS = 60.0;
	/** Optimal turbine length per side before turbulence increases. */
	public static int maxOptimalTurbineLength = 5;
	/** Multiplier for modular turbine steam surge turbulence. */
	public static double surgeTurbulenceMultiplier = 1.0;
	/** IC10 stack size cap. */
	public static int ic10maxstack = 512;
	/** IC10 register cap. */
	public static int ic10maxregisters = 64;
	/** Forces digamma biome effects everywhere. */
	public static boolean schizoMode = false;
	/** Uses alternative novelty units in GUIs. */
	public static boolean bullshitUnits = false;
	/** Enables experimental structural integrity collapse. */
	public static boolean structuralIntegrity = false;

	private CursedConfig() { }

	public static void load(File file) {
		Configuration config = new Configuration(file);
		try {
			config.load();
			enableWackySplashes = config.getBoolean("enableWackySplashes", "mixins", true, "Enable custom splash messages");
			disableAddonDFC = config.getBoolean("disableAddonDFC", "overwrites and replacements (gameplay)", false, "Enable this if you would like the DFC to have the NTMain behavior");
			disableAddonPWR = config.getBoolean("disableAddonPWR", "overwrites and replacements (gameplay)", false, "Enable this if you would like the PWR to have the NTMain behavior");
			disableAddonZIRNOX = config.getBoolean("disableAddonZIRNOX", "overwrites and replacements (gameplay)", false, "Enable this if you would like the ZIRNOX to have the NTMain behavior");
			dfcComponentRange = config.getInt("dfcComponentRange", "general", 50, Integer.MIN_VALUE, Integer.MAX_VALUE, "How far DFC components can reach");
			enableBarrelSidePorts = config.getBoolean("enableBarrelSidePorts", "general", true, "Whether the barrels should have side ports or not");
			enableRadClassification = config.getBoolean("enableRadClassification", "general", false, "Replaces item radiations with LCE radiations");
			enableFirestorm = config.getBoolean("enableFirestorm", "general", false, "Whether firestorms can ignite susceptible machines");
			meteorDiverterMinAliveTime = config.getInt("meteorDiverterMinAliveTime", "general", 1800, Integer.MIN_VALUE, Integer.MAX_VALUE, "How long the placer of Meteor Protection Beacon has to be alive (in seconds)");
			meteorDiverterProtectionRadius = config.getInt("meteorDiverterProtectionRadius", "general", 3, 0, Integer.MAX_VALUE, "How far the Meteor Protection Beacon should protect (in chunks)");
			enableMeteorCraters = config.getBoolean("enableMeteorCraters", "general", true, "Whether meteors should create custom craters or not");
			enableGovernedRPS = config.getBoolean("enableGovernedRPS", "general", true, "Whether the modular turbine RPS should be capped or not");
			governedRPS = config.get("general", "minimumGovernedRPS", 60.0, "Minimum governed RPS for modular turbines").getDouble(60.0);
			maxOptimalTurbineLength = config.getInt("maxOptimalTurbineLength", "general", 5, 1, Integer.MAX_VALUE, "How many blades there can be per side until turbulence skyrockets");
			surgeTurbulenceMultiplier = config.get("general", "surgeTurbulenceMultiplier", 1.0, "Multiplier of steam input surge turbulence for modular turbines").getDouble(1.0);
			enableSellacity = config.getBoolean("enableSellacity", "general", false, "Whether the sellacity biome should generate or not");
			schizoMode = config.getBoolean("enableSchizoMode", "general", false, "Every biome acts like the digamma crater biome");
			bullshitUnits = config.getBoolean("enableSludgeUnits", "general", false, "Use alternative novelty units in GUIs");
			structuralIntegrity = config.getBoolean("enableStructuralIntegrity", "general", false, "Whether unsupported blocks should collapse");
			ic10maxstack = config.getInt("ic10maxstack", "general", 512, 1, Integer.MAX_VALUE, "IC10 max stack size");
			ic10maxregisters = config.getInt("ic10maxregisters", "general", 64, 1, Integer.MAX_VALUE, "IC10 max register count");
			disableLCAShaders = config.getBoolean("disableLCAShaders", "client", false, "Disables shaders used by this addon. This may make it compatible with Vivecraft");
			useLeafiaTorex = config.getBoolean("useLeafiaTorex", "client", true, "Use custom Leafia Torex cloud rendering");
			enableAcidRainRender = config.getBoolean("enableAcidRainRender", "client", true, "Enable custom acid rain rendering");
		} finally {
			if(config.hasChanged()) config.save();
		}
	}
}
