package com.ntmcursed.controlpanel.addon;

import com.ntmcursed.controlpanel.addon.categories.*;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.modular.NTMControlPanelRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;

public class AddonNodesRegister {

	public static final float[] colorString = new float[] { 0.2F, 0.8F, 1.0F };
	public static final float[] colorUtility = new float[] { 1.0F, 0.614F, 0.189F };

	public static void register() {
		NTMControlPanelRegistry.nbtNodeLoaders.add(new AddonNodeLoader());
	}

	@SideOnly(Side.CLIENT)
	public static void registerClient() {
		addCategory("Text");
		addCategory("Utility");
		addCreator("Input", new NCLeafiaInput());
		addCreator("Output", new NCLeafiaOutput());
		addCreator("Boolean", new NCLeafiaBoolean());
		addCreator("Pack", new NCLeafiaPack());
		addCreator("Text", new NCLeafiaText());
		addCreator("Utility", new NCLeafiaUtility());
	}

	@SideOnly(Side.CLIENT)
	private static void addCategory(String category) {
		if (!NTMControlPanelRegistry.addMenuCategories.contains(category)) {
			NTMControlPanelRegistry.addMenuCategories.add(category);
		}
	}

	@SideOnly(Side.CLIENT)
	private static void addCreator(String category, INodeMenuCreator creator) {
		List<INodeMenuCreator> list = NTMControlPanelRegistry.addMenuControl.get(category);
		if (list == null) {
			list = new ArrayList<INodeMenuCreator>();
			NTMControlPanelRegistry.addMenuControl.put(category, list);
		}
		list.add(creator);
	}
}
