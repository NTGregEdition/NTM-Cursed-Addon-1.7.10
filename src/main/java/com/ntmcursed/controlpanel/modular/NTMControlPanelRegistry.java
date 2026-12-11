package com.ntmcursed.controlpanel.modular;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NTMControlPanelRegistry {
	@SideOnly(Side.CLIENT)
	public static List<String> addMenuCategories;
	@SideOnly(Side.CLIENT)
	public static Map<String, List<INodeMenuCreator>> addMenuControl;

	public static List<INodeLoader> nbtNodeLoaders = new ArrayList<INodeLoader>();

	@SideOnly(Side.CLIENT)
	public static void initClient() {
		if (addMenuCategories == null) {
			addMenuCategories = new ArrayList<String>();
		} else {
			addMenuCategories.clear();
		}
		if (addMenuControl == null) {
			addMenuControl = new HashMap<String, List<INodeMenuCreator>>();
		} else {
			addMenuControl.clear();
		}
	}
}
