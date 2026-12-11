package com.ntmcursed.controlpanel.addon.categories;

import com.ntmcursed.controlpanel.ItemList;
import com.ntmcursed.controlpanel.SubElementNodeEditor;
import com.ntmcursed.controlpanel.addon.nodes.pack.NodeIC10;
import com.ntmcursed.controlpanel.modular.INodeMenuCreator;
import com.ntmcursed.controlpanel.nodes.Node;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class NCLeafiaPack implements INodeMenuCreator {
	@Override
	public Node selectItem(String s2, float x, float y, SubElementNodeEditor editor) {
		if ("IC10".equals(s2)) {
			return new NodeIC10(x, y, editor.currentSystem.parent);
		}
		return null;
	}

	@Override
	public void addItems(ItemList list, float x, float y, SubElementNodeEditor editor) {
		list.addItems("IC10");
	}
}
