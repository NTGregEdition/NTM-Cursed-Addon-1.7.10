package com.ntmcursed.controlpanel.instruments;

import com.hbm.render.loader.HFRWavefrontObject;
import com.ntmcursed.CursedAddon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;

@SideOnly(Side.CLIENT)
public final class AddonInstrumentModels {

	private static final String MODEL_BASE = "models/control_panel/instruments/";

	public static IModelCustom nixie;
	public static IModelCustom large_switch;
	public static IModelCustom large_button;
	public static IModelCustom text_indicator;
	public static IModelCustom meter_v;
	public static IModelCustom lever;

	private static boolean initialized = false;

	private AddonInstrumentModels() {
	}

	private static IModelCustom loadVbo(String file) {
		return new HFRWavefrontObject(new ResourceLocation(CursedAddon.MODID, MODEL_BASE + file)).asVBO();
	}

	public static void init() {
		if (initialized) return;
		initialized = true;
		nixie = loadVbo("nixie.obj");
		large_switch = loadVbo("starboundswitchlol.obj");
		large_button = loadVbo("starboundbuttonlol.obj");
		text_indicator = loadVbo("textindicator.obj");
		meter_v = loadVbo("meter_vertical.obj");
		lever = loadVbo("lever.obj");
	}
}
