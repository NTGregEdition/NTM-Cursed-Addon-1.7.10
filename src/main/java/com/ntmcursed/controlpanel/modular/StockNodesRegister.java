package com.ntmcursed.controlpanel.modular;

import com.ntmcursed.controlpanel.modular.categories.*;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.Collections;

public class StockNodesRegister {
	public static final float[] colorInput = new float[] { 0, 1, 0 };
	public static final float[] colorMath = new float[] { 1, 1, 0 };
	public static final float[] colorBoolean = new float[] { 1, 0, 1 };
	public static final float[] colorLogic = new float[] { .4F, .4F, 1 };
	public static final float[] colorOutput = new float[] { 1, 0, 0 };
	public static final float[] colorComposite = new float[] { 1F, 0.399F, 0.842F };

	public static void register() {
		NTMControlPanelRegistry.nbtNodeLoaders.add(new StockNodeLoader());
	}

	@SideOnly(Side.CLIENT)
	public static void registerClient() {
		NTMControlPanelRegistry.initClient();
		NTMControlPanelRegistry.addMenuCategories.add("Input");
		NTMControlPanelRegistry.addMenuCategories.add("Output");
		NTMControlPanelRegistry.addMenuCategories.add("Math");
		NTMControlPanelRegistry.addMenuCategories.add("Boolean");
		NTMControlPanelRegistry.addMenuCategories.add("Logic");
		NTMControlPanelRegistry.addMenuCategories.add("Pack");
		NTMControlPanelRegistry.addMenuControl.put("Input", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockInput())));
		NTMControlPanelRegistry.addMenuControl.put("Output", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockOutput())));
		NTMControlPanelRegistry.addMenuControl.put("Math", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockMath())));
		NTMControlPanelRegistry.addMenuControl.put("Boolean", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockBoolean())));
		NTMControlPanelRegistry.addMenuControl.put("Logic", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockLogic())));
		NTMControlPanelRegistry.addMenuControl.put("Pack", new ArrayList<INodeMenuCreator>(Collections.<INodeMenuCreator>singletonList(new NCStockComposite())));
	}
}
