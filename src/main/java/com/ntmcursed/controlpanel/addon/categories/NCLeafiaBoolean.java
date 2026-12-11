package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.bool.NodePulse;
import com.ntmcursed.controlpanel.addon.nodes.bool.NodeSRLatch;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCLeafiaBoolean implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		switch (s2) {
			case "Pulse":
				return new NodePulse(x, y);
			case "SR Latch":
				return new NodeSRLatch(x, y);
			default:
				return null;
		}
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Pulse");
		list.addItems("SR Latch");
	}
}
