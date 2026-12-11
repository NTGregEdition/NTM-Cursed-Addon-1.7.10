package com.ntmcursed.controlpanel.modular.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.nodes.NodeCancelEvent;
import com.ntmcursed.controlpanel.nodes.NodeEventBroadcast;
import com.ntmcursed.controlpanel.nodes.NodeRedstoneOutput;
import com.ntmcursed.controlpanel.nodes.NodeSetVar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCStockOutput implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		if ("Broadcast".equals(s2)) {
			return new NodeEventBroadcast(x, y, editor.sendEvents);
		} else if ("Cancel".equals(s2)) {
			return new NodeCancelEvent(x, y);
		} else if ("Set Variable".equals(s2)) {
			return new NodeSetVar(x, y, editor.currentSystem.parent);
		} else if ("Redstone Output".equals(s2)) {
			return new NodeRedstoneOutput(x, y);
		}
		return null;
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		if (editor.sendEvents != null) {
			if (!editor.sendEvents.isEmpty()) {
				list.addItems("Broadcast");
			}
		} else {
			list.addItems("Cancel");
		}
		list.addItems("Set Variable");
		list.addItems("Redstone Output");
	}
}
