package com.ntmcursed;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/** Options of the addon, named and defaulted like the addon's own config file. */
public final class CursedConfig {

	/** Gives the DFC back to NTM's own behaviour: the simulation, GUIs and renderers are not replaced and the addon's blocks are not registered. */
	public static boolean disableAddonDFC = false;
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

	private CursedConfig() { }

	public static void load(File file) {
		Configuration config = new Configuration(file);
		try {
			config.load();
			disableAddonDFC = config.getBoolean("disableAddonDFC", "overwrites and replacements (gameplay)", false, "Enable this if you would like the DFC to have the NTMain behavior");
			dfcComponentRange = config.getInt("dfcComponentRange", "general", 50, Integer.MIN_VALUE, Integer.MAX_VALUE, "How far DFC components can reach");
			meteorDiverterMinAliveTime = config.getInt("meteorDiverterMinAliveTime", "general", 1800, Integer.MIN_VALUE, Integer.MAX_VALUE, "How long the placer of Meteor Protection Beacon has to be alive (in seconds)");
			meteorDiverterProtectionRadius = config.getInt("meteorDiverterProtectionRadius", "general", 3, 0, Integer.MAX_VALUE, "How far the Meteor Protection Beacon should protect (in chunks)");
			enableMeteorCraters = config.getBoolean("enableMeteorCraters", "general", true, "Whether meteors should create custom craters or not");
			disableLCAShaders = config.getBoolean("disableLCAShaders", "client", false, "Disables shaders used by this addon. This may make it compatible with Vivecraft");
		} finally {
			if(config.hasChanged()) config.save();
		}
	}
}
