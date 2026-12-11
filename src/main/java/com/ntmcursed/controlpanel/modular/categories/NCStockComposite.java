package com.ntmcursed.controlpanel.modular.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import com.ntmcursed.controlpanel.nodes.NodeCompositeRead;
import com.ntmcursed.controlpanel.nodes.NodeCompositeWrite;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCStockComposite implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		if ("Pack Read".equals(s2)) {
			return new NodeCompositeRead(x, y);
		} else if ("Pack Write".equals(s2)) {
			return new NodeCompositeWrite(x, y);
		}
		return null;
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("Pack Read");
		list.addItems("Pack Write");
	}
}
