package com.ntmcursed.controlpanel.modular.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.nodes.NodeBuffer;
import com.ntmcursed.controlpanel.nodes.NodeConditional;
import com.ntmcursed.controlpanel.nodes.NodeFunction;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCStockLogic implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		if ("Function".equals(s2)) {
			return new NodeFunction(x, y);
		} else if ("Buffer".equals(s2)) {
			return new NodeBuffer(x, y);
		} else if ("Conditional".equals(s2)) {
			return new NodeConditional(x, y);
		}
		return null;
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Function");
		list.addItems("Buffer");
		list.addItems("Conditional");
	}
}
